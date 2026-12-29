using BillCycle.Domain;

namespace BillCycle.Domain.Tests;

public class PeriodActionsTests
{
    private static readonly DateOnly Today = new(2026, 12, 19);

    // AC-08-02
    [Fact]
    public void Pay_SamePeriodTwice_ThrowsAndLeavesJanuaryUnpaid()
    {
        var bill = Internet(new DateOnly(2026, 12, 15));
        var december = Period(bill, 2026, 12, 15);
        bill.Pay(december.Id, 250_000m, Today, Today, "owner");

        var ex = Assert.Throws<DomainException>(() => bill.Pay(december.Id, 250_000m, Today, Today, "owner"));

        Assert.Equal("error.period.already_paid", ex.Code);
        Assert.Single(bill.Payments);
        Assert.Equal(PeriodStatus.Unpaid, Period(bill, 2027, 1, 15).Status);
    }

    // AC-08-03
    [Fact]
    public void VoidPayment_ReturnsPeriodToUnpaidAndKeepsPayment()
    {
        var bill = Internet(new DateOnly(2026, 12, 15));
        var december = Period(bill, 2026, 12, 15);
        var payment = bill.Pay(december.Id, 250_000m, Today, Today, "owner");

        bill.VoidPayment(payment.Id, "owner", "Ghi nhầm", DateTimeOffset.UtcNow);

        Assert.Equal(PeriodStatus.Unpaid, december.Status);
        Assert.NotNull(payment.VoidedAt);
        Assert.Equal(250_000m, bill.Payments.Where(p => p.IsActive).Sum(p => p.Amount) + 250_000m);
        Assert.DoesNotContain(bill.Payments, p => p.IsActive);
    }

    // AC-08-04
    [Fact]
    public void Resume_Skip_MarksPauseWindowSkipped()
    {
        var bill = Netflix();
        bill.Pause(Today, "owner");
        var resumed = new DateOnly(2027, 3, 25);

        bill.Resume(ResumeChoice.Skip, resumed, "owner");

        Assert.All(
            new[] { new DateOnly(2026, 12, 20), new DateOnly(2027, 1, 20), new DateOnly(2027, 2, 20), new DateOnly(2027, 3, 20) },
            due => Assert.Equal(PeriodStatus.Skipped, bill.Periods.Single(p => p.DueDate == due).Status));
        Assert.Equal(new DateOnly(2027, 4, 20), bill.NextDueDate);
    }

    // AC-08-05
    [Fact]
    public void Resume_Keep_LeavesFourOverduePeriods()
    {
        var bill = Netflix();
        bill.Pause(Today, "owner");
        bill.Resume(ResumeChoice.Keep, new DateOnly(2027, 3, 25), "owner");

        var overdue = bill.Periods.Where(p => p.Status == PeriodStatus.Unpaid && p.DueDate < new DateOnly(2027, 3, 25)).ToList();
        Assert.Equal(4, overdue.Count);
        Assert.Equal(1_040_000m, overdue.Sum(p => p.ExpectedAmount ?? 0));
    }

    private static Bill Internet(DateOnly firstDue) =>
        Bill.Create("Internet VNPT", BillCategory.TienIch, 250_000m, BillingCycle.Monthly, 15, null, Today, firstDue);

    private static Bill Netflix() =>
        Bill.Create("Netflix", BillCategory.GiaiTri, 260_000m, BillingCycle.Monthly, 20, null, Today);

    private static BillPeriod Period(Bill bill, int y, int m, int d) =>
        bill.Periods.Single(p => p.DueDate == new DateOnly(y, m, d));
}
