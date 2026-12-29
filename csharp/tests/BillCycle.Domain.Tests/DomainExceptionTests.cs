using BillCycle.Domain;

namespace BillCycle.Domain.Tests;

public class DomainExceptionTests
{
    private static readonly DateOnly Today = new(2026, 12, 19);

    // Phase 1b: errors are keys, not sentences
    [Theory]
    [InlineData(0)]
    [InlineData(250000.5)]
    public void Create_InvalidAmount_ThrowsAmountKey(decimal amount)
    {
        var ex = Assert.Throws<DomainException>(() => Create(amount));
        Assert.Equal("error.bill.amount.invalid", ex.Code);
    }

    [Fact]
    public void Add_DuplicateName_ThrowsDuplicateKey()
    {
        var book = new BillBook();
        book.Add(Create());
        var ex = Assert.Throws<DomainException>(() => book.Add(Create(name: "internet vnpt")));
        Assert.Equal("error.bill.name.duplicate", ex.Code);
    }

    private static Bill Create(decimal amount = 250_000m, string name = "Internet VNPT") =>
        new(name, BillCategory.TienIch, amount, BillingCycle.Monthly, 15, null, Today);
}
