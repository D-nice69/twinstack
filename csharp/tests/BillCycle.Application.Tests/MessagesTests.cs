using BillCycle.Application;

namespace BillCycle.Application.Tests;

public class MessagesTests
{
    // Phase 1b
    [Fact]
    public void Get_AmountInvalid_ReturnsVietnameseSentence()
    {
        Assert.Equal("Số tiền phải là số nguyên VND lớn hơn 0.", Messages.Get("error.bill.amount.invalid"));
    }
}
