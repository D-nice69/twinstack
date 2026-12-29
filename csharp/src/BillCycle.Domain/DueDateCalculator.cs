namespace BillCycle.Domain;

public static class DueDateCalculator
{
    public static DateOnly NextDueDate(BillingCycle cycle, int dueDay, int? dueMonth, DateOnly today)
    {
        return cycle switch
        {
            BillingCycle.Weekly => NextWeekly(dueDay, today),
            BillingCycle.Monthly => NextMonthly(dueDay, today),
            BillingCycle.Yearly => NextYearly(dueDay, dueMonth, today),
            _ => throw new ArgumentOutOfRangeException(nameof(cycle))
        };
    }

    public static DateOnly FollowingDueDate(BillingCycle cycle, int dueDay, int? dueMonth, DateOnly currentDue)
    {
        return cycle switch
        {
            BillingCycle.Weekly => currentDue.AddDays(7),
            BillingCycle.Monthly => currentDue.AddMonths(1),
            BillingCycle.Yearly => new DateOnly(currentDue.Year + 1, RequireMonth(dueMonth), dueDay),
            _ => throw new ArgumentOutOfRangeException(nameof(cycle))
        };
    }

    private static DateOnly NextMonthly(int dueDay, DateOnly today)
    {
        var candidate = new DateOnly(today.Year, today.Month, dueDay);
        if (candidate < today)
        {
            var next = today.AddMonths(1);
            candidate = new DateOnly(next.Year, next.Month, dueDay);
        }

        return candidate;
    }

    private static DateOnly NextWeekly(int dueDay, DateOnly today)
    {
        var target = dueDay == 7 ? DayOfWeek.Sunday : (DayOfWeek)dueDay;
        var date = today;
        for (var i = 0; i < 7; i++)
        {
            if (date.DayOfWeek == target)
            {
                return date;
            }

            date = date.AddDays(1);
        }

        return today;
    }

    private static DateOnly NextYearly(int dueDay, int? dueMonth, DateOnly today)
    {
        var month = RequireMonth(dueMonth);
        var candidate = new DateOnly(today.Year, month, dueDay);
        if (candidate < today)
        {
            candidate = new DateOnly(today.Year + 1, month, dueDay);
        }

        return candidate;
    }

    private static int RequireMonth(int? dueMonth)
    {
        if (dueMonth is null or < 1 or > 12)
        {
            throw new DomainException("error.bill.due_month.required");
        }

        return dueMonth.Value;
    }
}
