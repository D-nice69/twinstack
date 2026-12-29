using BillCycle.Domain;

namespace BillCycle.Domain.Tests;

public class PeriodLedgerTests
{
    private static readonly DateOnly Today = new(2026, 12, 19);

    // AC-08-01
    [Fact]
    public void Create_FirstDueInNovember_GeneratesTwoOverduePeriodsAndJanuary()
    {
        var bill = Internet(firstDue: new DateOnly(2026, 11, 15));

        Assert.Equal(
            [new DateOnly(2026, 11, 15), new DateOnly(2026, 12, 15), new DateOnly(2027, 1, 15)],
            bill.Periods.Select(p => p.DueDate));
        Assert.All(bill.Periods, p => Assert.Equal(PeriodStatus.Unpaid, p.Status));
        Assert.Equal(new DateOnly(2026, 11, 15), bill.NextDueDate);
    }

    // BR-F08-02
    [Fact]
    public void EnsurePeriods_CalledTwice_DoesNotDuplicate()
    {
        var bill = Internet(firstDue: new DateOnly(2026, 11, 15));
        var count = bill.Periods.Count;

        bill.EnsurePeriods(Today);

        Assert.Equal(count, bill.Periods.Count);
    }

    // AC-08-06
    [Fact]
    public void ChangeSchedule_WhenDecemberAlreadyPaid_NextPeriodIsInJanuary()
    {
        var bill = Internet(firstDue: new DateOnly(2026, 12, 15));
        var december = bill.Periods.Single(p => p.DueDate == new DateOnly(2026, 12, 15));
        bill.Pay(december.Id, 250_000m, Today, Today, "owner");

        bill.ChangeSchedule(BillingCycle.Monthly, dueDay: 20, dueMonth: null, Today);

        Assert.Equal(new DateOnly(2027, 1, 20), bill.NextDueDate);
        Assert.DoesNotContain(bill.Periods, p => p.DueDate == new DateOnly(2026, 12, 20));
    }

    // BR-05-04
    [Fact]
    public void Add_NameOfCancelledBill_IsAllowed()
    {
        var book = new BillBook();
        var bill = Internet(name: "Netflix");
        book.Add(bill);
        bill.Cancel(Today, "owner");

        book.Add(Internet(name: "Netflix"));

        Assert.Equal(2, book.All.Count);
    }

    private static Bill Internet(string name = "Internet VNPT", DateOnly? firstDue = null) =>
        Bill.Create(name, BillCategory.TienIch, 250_000m, BillingCycle.Monthly, 15, null, Today, firstDue);
}
