using BillCycle.Domain;

namespace BillCycle.Domain.Tests;

public class BillValidationTests
{
    private static readonly DateOnly Today = new(2026, 12, 19);

    // BR-05-01
    [Theory]
    [InlineData(0)]
    [InlineData(-1)]
    [InlineData(250000.5)]
    public void Create_InvalidAmount_Throws(decimal amount)
    {
        var ex = Assert.Throws<DomainException>(() => Create(amount: amount));
        Assert.Equal("error.bill.amount.invalid", ex.Code);
    }

    // BR-05-02
    [Theory]
    [InlineData(0)]
    [InlineData(29)]
    [InlineData(31)]
    public void Create_MonthlyDueDayOutOfRange_Throws(int dueDay)
    {
        var ex = Assert.Throws<DomainException>(() => Create(dueDay: dueDay));
        Assert.Equal("error.bill.due_day.monthly", ex.Code);
    }

    // BR-05-04
    [Fact]
    public void Add_DuplicateNameIgnoringCase_Throws()
    {
        var book = new BillBook();
        book.Add(Create(name: "Internet VNPT"));
        var ex = Assert.Throws<DomainException>(() => book.Add(Create(name: "internet vnpt")));
        Assert.Equal("error.bill.name.duplicate", ex.Code);
    }

    // FR-03-01
    [Fact]
    public void DueWithin_SevenDays_On19Dec_ReturnsOnlyNetflix()
    {
        var book = new BillBook();
        book.Add(Create(name: "Tiền nhà", amount: 8_000_000m, category: BillCategory.NhaO, dueDay: 5));
        book.Add(Create(name: "Internet VNPT", amount: 250_000m, dueDay: 15));
        book.Add(Create(name: "Netflix", amount: 260_000m, category: BillCategory.GiaiTri, dueDay: 20));

        var due = book.DueWithin(Today, 7);

        Assert.Single(due);
        Assert.Equal("Netflix", due[0].Name);
    }

    private static Bill Create(
        string name = "Internet VNPT",
        BillCategory category = BillCategory.TienIch,
        decimal amount = 250_000m,
        int dueDay = 15) =>
        new(name, category, amount, BillingCycle.Monthly, dueDay, null, Today);
}
