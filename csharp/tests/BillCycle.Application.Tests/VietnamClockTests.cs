using BillCycle.Application;

using Microsoft.Extensions.Time.Testing;

namespace BillCycle.Application.Tests;

public class VietnamClockTests
{
    // 00:30 Vietnam on 20/12 is still 19/12 in UTC
    [Fact]
    public void Today_At0030Vietnam_IsStillThatVietnamDate()
    {
        var clock = new FakeTimeProvider(new DateTimeOffset(2026, 12, 19, 17, 30, 0, TimeSpan.Zero));
        Assert.Equal(new DateOnly(2026, 12, 20), VietnamClock.Today(clock));
    }
}
