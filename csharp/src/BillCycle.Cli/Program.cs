using System.Globalization;

using BillCycle.Application;
using BillCycle.Domain;

var vi = CultureInfo.GetCultureInfo("vi-VN");
var today = VietnamClock.Today(TimeProvider.System);
var dbPath = Path.GetFullPath(Path.Combine(AppContext.BaseDirectory, "..", "..", "..", "..", "..", "data", "bills.db"));
await using var store = await SqliteBillStore.OpenAsync(dbPath);

while (true)
{
    Console.WriteLine();
    Console.WriteLine(Messages.Get("menu.title"));
    Console.WriteLine(Messages.Get("menu.add"));
    Console.WriteLine(Messages.Get("menu.list"));
    Console.WriteLine(Messages.Get("menu.due"));
    Console.WriteLine(Messages.Get("menu.pay"));
    Console.WriteLine(Messages.Get("menu.void"));
    Console.WriteLine(Messages.Get("menu.pause"));
    Console.WriteLine(Messages.Get("menu.resume"));
    Console.WriteLine(Messages.Get("menu.cancel"));
    Console.WriteLine(Messages.Get("menu.report"));
    Console.WriteLine(Messages.Get("menu.exit"));
    Console.Write(Messages.Get("menu.prompt"));

    var line = Console.ReadLine();
    if (line is null || line.Trim() == "0")
    {
        return;
    }

    if (!int.TryParse(line.Trim(), out var choice))
    {
        Console.WriteLine(Messages.Get("menu.need_number"));
        continue;
    }

    try
    {
        switch (choice)
        {
            case 1:
                await AddBillAsync(store, today, vi);
                break;
            case 2:
                PrintBills(await store.ListAsync(), vi);
                break;
            case 3:
                PrintDue(await store.ListAsync(), today, vi);
                break;
            case 4:
                await PayAsync(store, today, vi);
                break;
            case 5:
                await VoidAsync(store);
                break;
            case 6:
                await ChangeStatusAsync(store, today, "pause");
                break;
            case 7:
                await ChangeStatusAsync(store, today, "resume");
                break;
            case 8:
                await ChangeStatusAsync(store, today, "cancel");
                break;
            case 9:
                PrintReport(await store.ListAsync(), today, vi);
                break;
            default:
                Console.WriteLine(Messages.Get("menu.unknown"));
                break;
        }
    }
    catch (DomainException ex)
    {
        Console.WriteLine(Messages.Get(ex.Code, [.. ex.Args]));
    }
}

static async Task AddBillAsync(SqliteBillStore store, DateOnly today, CultureInfo vi)
{
    Console.Write(Messages.Get("form.name"));
    var name = Console.ReadLine() ?? "";

    Console.Write(Messages.Get("form.category"));
    if (!int.TryParse(Console.ReadLine(), out var categoryChoice) || categoryChoice is < 1 or > 4)
    {
        throw new DomainException("error.input.invalid");
    }

    Console.Write(Messages.Get("form.amount"));
    var amountText = Console.ReadLine();
    if (!decimal.TryParse(amountText, NumberStyles.Number, vi, out var amount)
        && !decimal.TryParse(amountText, NumberStyles.Number, CultureInfo.InvariantCulture, out amount))
    {
        throw new DomainException("error.bill.amount.invalid");
    }

    Console.Write(Messages.Get("form.cycle"));
    if (!int.TryParse(Console.ReadLine(), out var cycleChoice) || cycleChoice is < 1 or > 3)
    {
        throw new DomainException("error.input.invalid");
    }

    Console.Write(Messages.Get("form.due_day"));
    if (!int.TryParse(Console.ReadLine(), out var dueDay))
    {
        throw new DomainException("error.input.invalid");
    }

    int? dueMonth = null;
    var cycle = (BillingCycle)(cycleChoice - 1);
    if (cycle == BillingCycle.Yearly)
    {
        Console.Write(Messages.Get("form.due_month"));
        if (!int.TryParse(Console.ReadLine(), out var month))
        {
            throw new DomainException("error.input.invalid");
        }

        dueMonth = month;
    }

    var existing = await store.ListAsync();
    if (existing.Any(b => b.Status != BillStatus.Cancelled && string.Equals(b.Name, name.Trim(), StringComparison.OrdinalIgnoreCase)))
    {
        throw new DomainException("error.bill.name.duplicate");
    }

    var bill = Bill.Create(name, (BillCategory)(categoryChoice - 1), amount, cycle, dueDay, dueMonth, today);
    await store.SaveAsync(bill);
    Console.WriteLine(Messages.Get("bill.added", bill.Name, bill.NextDueDate?.ToString("dd/MM/yyyy", vi) ?? "-"));
}

static void PrintBills(List<Bill> bills, CultureInfo vi)
{
    if (bills.Count == 0)
    {
        Console.WriteLine(Messages.Get("list.empty"));
        return;
    }

    foreach (var bill in bills.OrderBy(b => b.Name))
    {
        var due = bill.NextDueDate?.ToString("dd/MM/yyyy", vi) ?? "-";
        Console.WriteLine($"{bill.Name} | {FormatMoney(bill.Amount, vi)} | {bill.Cycle} | {due} | {bill.Status}");
    }
}

static void PrintDue(List<Bill> bills, DateOnly today, CultureInfo vi)
{
    var until = today.AddDays(7);
    var rows = bills
        .Where(b => b.Status == BillStatus.Active)
        .SelectMany(b => b.Periods.Where(p => p.Status == PeriodStatus.Unpaid && p.DueDate <= until).Select(p => (b, p)))
        .OrderBy(x => x.p.DueDate)
        .ToList();

    if (rows.Count == 0)
    {
        Console.WriteLine(Messages.Get("due.empty"));
        return;
    }

    foreach (var (bill, period) in rows)
    {
        var label = period.DueDate < today ? Messages.Get("due.overdue") : Messages.Get("due.upcoming");
        Console.WriteLine($"{label} | {bill.Name} | {FormatMoney(period.ExpectedAmount ?? bill.Amount, vi)} | {period.DueDate:dd/MM/yyyy}");
    }
}

static async Task PayAsync(SqliteBillStore store, DateOnly today, CultureInfo vi)
{
    var bill = await FindAsync(store);
    var period = bill.Periods.Where(p => p.Status == PeriodStatus.Unpaid).OrderBy(p => p.DueDate).FirstOrDefault()
        ?? throw new DomainException("error.period.not_found");
    bill.Pay(period.Id, period.ExpectedAmount ?? bill.Amount, today, today, "console");
    await store.SaveAsync(bill);
    Console.WriteLine(Messages.Get("bill.paid", bill.Name));
    _ = vi;
}

static async Task VoidAsync(SqliteBillStore store)
{
    var bill = await FindAsync(store);
    var payment = bill.Payments.Where(p => p.IsActive).OrderByDescending(p => p.CreatedAt).FirstOrDefault()
        ?? throw new DomainException("error.payment.not_found");
    bill.VoidPayment(payment.Id, "console", null, DateTimeOffset.UtcNow);
    await store.SaveAsync(bill);
    Console.WriteLine(Messages.Get("bill.voided", bill.Name));
}

static async Task ChangeStatusAsync(SqliteBillStore store, DateOnly today, string action)
{
    var bill = await FindAsync(store);
    switch (action)
    {
        case "pause":
            bill.Pause(today, "console");
            Console.WriteLine(Messages.Get("bill.paused", bill.Name));
            break;
        case "resume":
            Console.Write(Messages.Get("form.resume_choice"));
            var choice = Console.ReadLine()?.Trim() == "1" ? ResumeChoice.Skip : ResumeChoice.Keep;
            bill.Resume(choice, today, "console");
            Console.WriteLine(Messages.Get("bill.resumed", bill.Name));
            break;
        default:
            bill.Cancel(today, "console");
            Console.WriteLine(Messages.Get("bill.cancelled", bill.Name));
            break;
    }

    await store.SaveAsync(bill);
}

static void PrintReport(List<Bill> bills, DateOnly today, CultureInfo vi)
{
    Console.Write(Messages.Get("form.month"));
    var text = Console.ReadLine();
    var month = today.Month;
    var year = today.Year;
    if (!string.IsNullOrWhiteSpace(text)
        && DateOnly.TryParseExact("01/" + text.Trim(), "dd/MM/yyyy", vi, DateTimeStyles.None, out var parsed))
    {
        month = parsed.Month;
        year = parsed.Year;
    }

    var from = new DateOnly(year, month, 1);
    var to = from.AddMonths(1).AddDays(-1);
    var paid = bills.SelectMany(b => b.Payments).Where(p => p.IsActive && p.PaidOn >= from && p.PaidOn <= to).Sum(p => p.Amount);
    Console.WriteLine(Messages.Get("report.paid", FormatMoney(paid, vi)));

    foreach (var bill in bills.Where(b => b.Status == BillStatus.Active))
    {
        foreach (var period in bill.Periods.Where(p => p.Status == PeriodStatus.Unpaid && p.DueDate <= to))
        {
            var key = period.DueDate < today ? "report.overdue" : "report.upcoming";
            Console.WriteLine(Messages.Get(key, bill.Name, FormatMoney(period.ExpectedAmount ?? bill.Amount, vi), period.DueDate.ToString("dd/MM/yyyy", vi)));
        }
    }
}

static async Task<Bill> FindAsync(SqliteBillStore store)
{
    Console.Write(Messages.Get("form.bill_name"));
    var name = (Console.ReadLine() ?? "").Trim();
    var bill = (await store.ListAsync()).SingleOrDefault(b => string.Equals(b.Name, name, StringComparison.OrdinalIgnoreCase));
    return bill ?? throw new DomainException("error.bill.not_found");
}

static string FormatMoney(decimal amount, CultureInfo vi) => $"{amount.ToString("N0", vi)} ₫";
