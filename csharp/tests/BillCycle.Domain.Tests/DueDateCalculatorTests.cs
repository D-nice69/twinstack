using BillCycle.Domain;

namespace BillCycle.Domain.Tests;

public class DueDateCalculatorTests
{
    private static readonly DateOnly Today = new(2026, 12, 19);

    // FR-02-01
    [Theory]
    [InlineData(15, 2027, 1, 15)]
    [InlineData(19, 2026, 12, 19)]
    [InlineData(20, 2026, 12, 20)]
    public void NextDueDate_Monthly_UsesNearestDayThatHasNotPassed(int dueDay, int year, int month, int day)
    {
        var next = DueDateCalculator.NextDueDate(BillingCycle.Monthly, dueDay, null, Today);
        Assert.Equal(new DateOnly(year, month, day), next);
    }

    // Phase 1 weekly
    [Fact]
    public void NextDueDate_WeeklyMonday_OnSaturday_ReturnsNextMonday()
    {
        var next = DueDateCalculator.NextDueDate(BillingCycle.Weekly, 1, null, Today);
        Assert.Equal(new DateOnly(2026, 12, 21), next);
    }

    // F-02 yearly
    [Fact]
    public void NextDueDate_YearlyMarch_AfterDecember_ReturnsNextYear()
    {
        var next = DueDateCalculator.NextDueDate(BillingCycle.Yearly, 10, 3, Today);
        Assert.Equal(new DateOnly(2027, 3, 10), next);
    }
}
