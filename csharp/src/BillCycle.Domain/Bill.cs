namespace BillCycle.Domain;

public sealed class Bill
{
    private readonly List<BillPeriod> _periods = [];
    private readonly List<Payment> _payments = [];

    public Guid Id { get; private set; }
    public string Name { get; private set; } = "";
    public BillCategory Category { get; private set; }
    public decimal Amount { get; private set; }
    public BillingCycle Cycle { get; private set; }
    public int DueDay { get; private set; }
    public int? DueMonth { get; private set; }
    public DateOnly FirstDueDate { get; private set; }
    public DateOnly? PausedOn { get; private set; }
    public BillStatus Status { get; private set; }
    public DateTimeOffset? StatusChangedAt { get; private set; }
    public string? StatusChangedBy { get; private set; }
    public string? Note { get; private set; }

    public IReadOnlyList<BillPeriod> Periods => _periods;
    public IReadOnlyList<Payment> Payments => _payments;

    public DateOnly? NextDueDate => _periods
        .Where(p => p.Status == PeriodStatus.Unpaid)
        .OrderBy(p => p.DueDate)
        .Select(p => (DateOnly?)p.DueDate)
        .FirstOrDefault();

    private Bill()
    {
    }

    public Bill(
        string name,
        BillCategory category,
        decimal amount,
        BillingCycle cycle,
        int dueDay,
        int? dueMonth,
        DateOnly today,
        string? note = null)
        : this(name, category, amount, cycle, dueDay, dueMonth, today, null, note)
    {
    }

    private Bill(
        string name,
        BillCategory category,
        decimal amount,
        BillingCycle cycle,
        int dueDay,
        int? dueMonth,
        DateOnly today,
        DateOnly? firstDueDate,
        string? note)
    {
        Id = Guid.NewGuid();
        Name = NormalizeName(name);
        Category = category;
        Amount = RequireAmount(amount);
        Cycle = cycle;
        DueDay = dueDay;
        DueMonth = dueMonth;
        ValidateDue(cycle, dueDay, dueMonth);
        FirstDueDate = firstDueDate ?? DueDateCalculator.NextDueDate(cycle, dueDay, dueMonth, today);
        ValidateFirstDue(FirstDueDate, today);
        Note = string.IsNullOrWhiteSpace(note) ? null : note.Trim();
        Status = BillStatus.Active;
        EnsurePeriods(today);
    }

    public static Bill Create(
        string name,
        BillCategory category,
        decimal amount,
        BillingCycle cycle,
        int dueDay,
        int? dueMonth,
        DateOnly today,
        DateOnly? firstDueDate = null,
        string? note = null) =>
        new(name, category, amount, cycle, dueDay, dueMonth, today, firstDueDate, note);

    public void RestorePayments(IEnumerable<Payment> payments)
    {
        _payments.Clear();
        _payments.AddRange(payments);
    }

    public void EnsurePeriods(DateOnly today)
    {
        if (Status != BillStatus.Active)
        {
            return;
        }

        var horizon = today.AddDays(30);
        var cursor = FirstDueDate;
        while (true)
        {
            if (_periods.All(p => p.DueDate != cursor))
            {
                _periods.Add(new BillPeriod(Id, cursor, Amount));
            }

            var hasUpcoming = _periods.Any(p => p.Status == PeriodStatus.Unpaid && p.DueDate >= today);
            var next = DueDateCalculator.FollowingDueDate(Cycle, DueDay, DueMonth, cursor);
            if (cursor >= horizon && hasUpcoming)
            {
                break;
            }

            if (next > horizon && hasUpcoming && next > today)
            {
                break;
            }

            if (next <= cursor)
            {
                break;
            }

            cursor = next;
        }
    }

    public void ChangeAmount(decimal amount, DateOnly today)
    {
        Amount = RequireAmount(amount);
        foreach (var period in _periods.Where(p => p.Status == PeriodStatus.Unpaid && p.DueDate >= today))
        {
            period.SetExpected(Amount);
        }
    }

    public void ChangeAmount(decimal amount) => ChangeAmount(amount, DateOnly.MinValue);

    public void ChangeSchedule(BillingCycle cycle, int dueDay, int? dueMonth, DateOnly today)
    {
        ValidateDue(cycle, dueDay, dueMonth);
        Cycle = cycle;
        DueDay = dueDay;
        DueMonth = dueMonth;

        _periods.RemoveAll(p => p.Status == PeriodStatus.Unpaid && p.DueDate >= today);

        var latestKept = _periods.OrderByDescending(p => p.DueDate).FirstOrDefault();
        if (latestKept is null)
        {
            FirstDueDate = DueDateCalculator.NextDueDate(cycle, dueDay, dueMonth, today);
        }
        else
        {
            FirstDueDate = FirstDueAfter(latestKept.DueDate, cycle, dueDay, dueMonth);
        }

        EnsurePeriods(today);
    }

    public Payment Pay(Guid periodId, decimal amount, DateOnly paidOn, DateOnly today, string createdBy)
    {
        if (Status != BillStatus.Active)
        {
            throw new DomainException("error.bill.not_active");
        }

        if (paidOn > today)
        {
            throw new DomainException("error.payment.paid_on.future");
        }

        var period = RequirePeriod(periodId);
        if (period.Status != PeriodStatus.Unpaid)
        {
            throw new DomainException(
                "error.period.already_paid",
                Name,
                period.DueDate.ToString("dd/MM/yyyy", System.Globalization.CultureInfo.InvariantCulture));
        }

        var payment = new Payment(period.Id, RequireAmount(amount), paidOn, createdBy, DateTimeOffset.UtcNow);
        period.MarkPaid();
        _payments.Add(payment);
        EnsurePeriods(today);
        return payment;
    }

    public void VoidPayment(Guid paymentId, string voidedBy, string? reason, DateTimeOffset at)
    {
        var payment = _payments.SingleOrDefault(p => p.Id == paymentId)
            ?? throw new DomainException("error.payment.not_found");
        if (!payment.IsActive)
        {
            throw new DomainException("error.payment.already_voided");
        }

        payment.Void(voidedBy, reason, at);
        RequirePeriod(payment.PeriodId).MarkUnpaid();
    }

    public void Skip(Guid periodId)
    {
        var period = RequirePeriod(periodId);
        if (period.Status != PeriodStatus.Unpaid)
        {
            throw new DomainException("error.period.not_unpaid");
        }

        period.MarkSkipped();
    }

    public void Unskip(Guid periodId)
    {
        var period = RequirePeriod(periodId);
        if (period.Status != PeriodStatus.Skipped)
        {
            throw new DomainException("error.period.not_skipped");
        }

        period.MarkUnpaid();
    }

    public void Pause(DateOnly today, string actor)
    {
        if (Status != BillStatus.Active)
        {
            throw new DomainException("error.bill.not_active");
        }

        Status = BillStatus.Paused;
        PausedOn = today;
        StatusChangedAt = DateTimeOffset.UtcNow;
        StatusChangedBy = actor;
    }

    public IReadOnlyList<BillPeriod> PeriodsDuringPause(DateOnly resumedOn)
    {
        var pausedOn = PausedOn ?? DateOnly.MinValue;
        return _periods
            .Where(p => p.Status == PeriodStatus.Unpaid && p.DueDate >= pausedOn && p.DueDate < resumedOn)
            .OrderBy(p => p.DueDate)
            .ToList();
    }

    public void Resume(ResumeChoice choice, DateOnly today, string actor)
    {
        if (Status != BillStatus.Paused)
        {
            throw new DomainException("error.bill.not_paused");
        }

        Status = BillStatus.Active;
        StatusChangedAt = DateTimeOffset.UtcNow;
        StatusChangedBy = actor;
        EnsurePeriods(today);
        if (choice == ResumeChoice.Skip)
        {
            foreach (var period in PeriodsDuringPause(today).ToList())
            {
                period.MarkSkipped();
            }
        }

        PausedOn = null;
    }

    public void Cancel(DateOnly today, string actor)
    {
        if (Status == BillStatus.Cancelled)
        {
            throw new DomainException("error.bill.already_cancelled");
        }

        Status = BillStatus.Cancelled;
        StatusChangedAt = DateTimeOffset.UtcNow;
        StatusChangedBy = actor;
        _ = today;
    }

    public void Cancel() => Cancel(DateOnly.FromDateTime(DateTime.UtcNow), "system");

    public void MarkPaid(DateOnly today)
    {
        var next = _periods.Where(p => p.Status == PeriodStatus.Unpaid).OrderBy(p => p.DueDate).FirstOrDefault()
            ?? throw new DomainException("error.bill.not_active");
        Pay(next.Id, Amount, today, today, "console");
    }

    public void Pause() => Pause(DateOnly.FromDateTime(DateTime.UtcNow), "console");

    public void Resume(DateOnly today) => Resume(ResumeChoice.Keep, today, "console");

    private BillPeriod RequirePeriod(Guid periodId) =>
        _periods.SingleOrDefault(p => p.Id == periodId) ?? throw new DomainException("error.period.not_found");

    private static DateOnly FirstDueAfter(DateOnly kept, BillingCycle cycle, int dueDay, int? dueMonth) => cycle switch
    {
        BillingCycle.Weekly => kept.AddDays(1) is var start
            ? DueDateCalculator.NextDueDate(cycle, dueDay, dueMonth, start.AddDays(6 - (((int)kept.DayOfWeek + 6) % 7)))
            : kept,
        BillingCycle.Monthly => MonthDay(kept.AddMonths(1), dueDay),
        BillingCycle.Yearly => new DateOnly(kept.Year + 1, dueMonth!.Value, dueDay),
        _ => throw new DomainException("error.input.invalid")
    };

    private static DateOnly MonthDay(DateOnly month, int dueDay) => new(month.Year, month.Month, dueDay);

    private void ValidateFirstDue(DateOnly firstDue, DateOnly today)
    {
        var matches = Cycle switch
        {
            BillingCycle.Weekly => DueDateCalculator.NextDueDate(Cycle, DueDay, DueMonth, firstDue) == firstDue,
            BillingCycle.Monthly => firstDue.Day == DueDay,
            BillingCycle.Yearly => firstDue.Day == DueDay && firstDue.Month == DueMonth,
            _ => false
        };
        if (!matches)
        {
            throw new DomainException("error.bill.first_due.mismatch");
        }

        var cursor = firstDue;
        var steps = 0;
        while (cursor < today)
        {
            cursor = DueDateCalculator.FollowingDueDate(Cycle, DueDay, DueMonth, cursor);
            steps++;
            if (steps > 12)
            {
                throw new DomainException("error.bill.first_due.too_old");
            }
        }
    }

    public static string NormalizeName(string name)
    {
        if (string.IsNullOrWhiteSpace(name))
        {
            throw new DomainException("error.bill.name.blank");
        }

        var trimmed = name.Trim();
        if (trimmed.Length > 80)
        {
            throw new DomainException("error.bill.name.too_long");
        }

        return trimmed;
    }

    public static decimal RequireAmount(decimal amount)
    {
        if (amount <= 0 || amount != decimal.Truncate(amount) || amount > 999_999_999m)
        {
            throw new DomainException("error.bill.amount.invalid");
        }

        return amount;
    }

    private static void ValidateDue(BillingCycle cycle, int dueDay, int? dueMonth)
    {
        if (cycle == BillingCycle.Weekly)
        {
            if (dueDay is < 1 or > 7)
            {
                throw new DomainException("error.bill.due_day.weekly");
            }

            return;
        }

        if (dueDay is < 1 or > 28)
        {
            throw new DomainException("error.bill.due_day.monthly");
        }

        if (cycle == BillingCycle.Yearly && dueMonth is null or < 1 or > 12)
        {
            throw new DomainException("error.bill.due_month.required");
        }
    }
}
