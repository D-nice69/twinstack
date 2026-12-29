using BillCycle.Application;
using BillCycle.Domain;

namespace BillCycle.Application.Tests;

public class SqliteBillStoreTests
{
    // Phase 2: restart keeps data and whole VND amounts
    [Fact]
    public async Task SaveAndReload_KeepsBillPeriodsAndAmount()
    {
        var path = Path.Combine(Path.GetTempPath(), $"billcycle-{Guid.NewGuid():N}.db");
        try
        {
            await using (var store = await SqliteBillStore.OpenAsync(path))
            {
                var bill = Bill.Create(
                    "Internet VNPT",
                    BillCategory.TienIch,
                    250_000m,
                    BillingCycle.Monthly,
                    15,
                    null,
                    new DateOnly(2026, 12, 19),
                    new DateOnly(2026, 11, 15));
                await store.SaveAsync(bill);
            }

            await using (var store = await SqliteBillStore.OpenAsync(path))
            {
                var bills = await store.ListAsync();
                var bill = Assert.Single(bills);
                Assert.Equal("Internet VNPT", bill.Name);
                Assert.Equal(250_000m, bill.Amount);
                Assert.Equal(3, bill.Periods.Count);
                Assert.Equal(new DateOnly(2026, 11, 15), bill.NextDueDate);
            }
        }
        finally
        {
            File.Delete(path);
        }
    }

    // Same process: create, then pay the instance returned by the next list
    [Fact]
    public async Task Pay_AfterCreateInSameStore_Saves()
    {
        var path = Path.Combine(Path.GetTempPath(), $"billcycle-{Guid.NewGuid():N}.db");
        var today = new DateOnly(2026, 12, 29);
        try
        {
            await using var store = await SqliteBillStore.OpenAsync(path);
            var created = Bill.Create("Internet VNPT", BillCategory.TienIch, 250_000m, BillingCycle.Monthly, 15, null, today);
            await store.SaveAsync(created);
            var bill = Assert.Single(await store.ListAsync());
            Assert.Equal(created.Id, bill.Id);
            Assert.True(ReferenceEquals(created, bill), $"created tracked periods {created.Periods.Count}, listed {bill.Periods.Count}");
            var period = bill.Periods.Where(p => p.Status == PeriodStatus.Unpaid).OrderBy(p => p.DueDate).First();
            Assert.Equal(1, period.Version);
            bill.Pay(period.Id, 250_000m, today, today, "console");
            Assert.Equal(2, period.Version);
            await store.SaveAsync(bill);
        }
        finally
        {
            File.Delete(path);
        }
    }

    // Console lists bills twice in one process before paying
    [Fact]
    public async Task Pay_AfterListingTwice_Saves()
    {
        var path = Path.Combine(Path.GetTempPath(), $"billcycle-{Guid.NewGuid():N}.db");
        var today = new DateOnly(2026, 12, 19);
        try
        {
            await using var store = await SqliteBillStore.OpenAsync(path);
            await store.SaveAsync(Bill.Create("Internet VNPT", BillCategory.TienIch, 250_000m, BillingCycle.Monthly, 15, null, today, new DateOnly(2026, 12, 15)));
            await store.ListAsync();
            var bill = Assert.Single(await store.ListAsync());
            var period = bill.Periods.Single(p => p.DueDate == new DateOnly(2026, 12, 15));
            bill.Pay(period.Id, 250_000m, today, today, "owner");
            await store.SaveAsync(bill);
        }
        finally
        {
            File.Delete(path);
        }
    }

    // Phase 3: paying a bill loaded from SQLite
    [Fact]
    public async Task Pay_AfterReload_SavesWithoutConcurrencyError()
    {
        var path = Path.Combine(Path.GetTempPath(), $"billcycle-{Guid.NewGuid():N}.db");
        var today = new DateOnly(2026, 12, 19);
        try
        {
            await using (var store = await SqliteBillStore.OpenAsync(path))
            {
                await store.SaveAsync(Bill.Create("Internet VNPT", BillCategory.TienIch, 250_000m, BillingCycle.Monthly, 15, null, today, new DateOnly(2026, 12, 15)));
            }

            await using (var store = await SqliteBillStore.OpenAsync(path))
            {
                var bill = Assert.Single(await store.ListAsync());
                var period = bill.Periods.Single(p => p.DueDate == new DateOnly(2026, 12, 15));
                Assert.Equal(1, period.Version);
                bill.Pay(period.Id, 250_000m, today, today, "owner");
                await store.SaveAsync(bill);
            }
        }
        finally
        {
            File.Delete(path);
        }
    }

    // Phase 3: pay survives reload
    [Fact]
    public async Task Pay_ThenReload_KeepsPaymentAndMovesNextDue()
    {
        var path = Path.Combine(Path.GetTempPath(), $"billcycle-{Guid.NewGuid():N}.db");
        var today = new DateOnly(2026, 12, 19);
        try
        {
            Guid billId;
            await using (var store = await SqliteBillStore.OpenAsync(path))
            {
                var bill = Bill.Create("Internet VNPT", BillCategory.TienIch, 250_000m, BillingCycle.Monthly, 15, null, today, new DateOnly(2026, 12, 15));
                var period = bill.Periods.Single(p => p.DueDate == new DateOnly(2026, 12, 15));
                bill.Pay(period.Id, 250_000m, today, today, "owner");
                await store.SaveAsync(bill);
                billId = bill.Id;
            }

            await using (var store = await SqliteBillStore.OpenAsync(path))
            {
                var bill = (await store.ListAsync()).Single(b => b.Id == billId);
                Assert.Equal(new DateOnly(2027, 1, 15), bill.NextDueDate);
                Assert.Single(bill.Payments, p => p.IsActive);
            }
        }
        finally
        {
            File.Delete(path);
        }
    }

    // Phase 2 unique (BillId, DueDate)
    [Fact]
    public async Task Save_DuplicatePeriodDate_IsRejectedByDatabase()
    {
        var path = Path.Combine(Path.GetTempPath(), $"billcycle-{Guid.NewGuid():N}.db");
        try
        {
            await using var store = await SqliteBillStore.OpenAsync(path);
            await Assert.ThrowsAsync<Microsoft.Data.Sqlite.SqliteException>(() => store.InsertDuplicatePeriodForTestAsync());
        }
        finally
        {
            File.Delete(path);
        }
    }
}
