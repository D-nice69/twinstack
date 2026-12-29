using BillCycle.Application.Data;
using BillCycle.Domain;

using Microsoft.EntityFrameworkCore;

namespace BillCycle.Application;

public sealed class SqliteBillStore : IAsyncDisposable
{
    private readonly BillCycleDbContext _db;

    private SqliteBillStore(BillCycleDbContext db) => _db = db;

    public static async Task<SqliteBillStore> OpenAsync(string path, CancellationToken ct = default)
    {
        var directory = Path.GetDirectoryName(path);
        if (!string.IsNullOrEmpty(directory))
        {
            Directory.CreateDirectory(directory);
        }

        var options = new DbContextOptionsBuilder<BillCycleDbContext>()
            .UseSqlite($"Data Source={path}")
            .Options;
        var db = new BillCycleDbContext(options);
        await db.Database.MigrateAsync(ct);
        return new SqliteBillStore(db);
    }

    public async Task<List<Bill>> ListAsync(CancellationToken ct = default)
    {
        await _db.Bills.Include(b => b.Periods).LoadAsync(ct);
        var bills = _db.Bills.Local.ToList();
        var payments = await _db.Payments.ToListAsync(ct);
        foreach (var bill in bills)
        {
            var periodIds = bill.Periods.Select(p => p.Id).ToHashSet();
            bill.RestorePayments(payments.Where(p => periodIds.Contains(p.PeriodId)));
        }

        return bills;
    }

    public async Task SaveAsync(Bill bill, CancellationToken ct = default)
    {
        if (_db.Entry(bill).State == EntityState.Detached)
        {
            _db.Bills.Add(bill);
        }

        // A period created in memory can be tracked as Modified. If the row is not in the database yet, insert it.
        foreach (var period in bill.Periods)
        {
            var exists = await _db.Periods.AsNoTracking().AnyAsync(p => p.Id == period.Id, ct);
            if (exists)
            {
                continue;
            }

            var entry = _db.ChangeTracker.Entries<BillPeriod>().FirstOrDefault(e => e.Entity.Id == period.Id);
            if (entry is null)
            {
                _db.Periods.Add(period);
            }
            else
            {
                entry.State = EntityState.Added;
            }
        }

        foreach (var payment in bill.Payments)
        {
            var exists = await _db.Payments.AsNoTracking().AnyAsync(p => p.Id == payment.Id, ct);
            if (exists)
            {
                continue;
            }

            var entry = _db.ChangeTracker.Entries<Payment>().FirstOrDefault(e => e.Entity.Id == payment.Id);
            if (entry is null)
            {
                _db.Payments.Add(payment);
            }
            else
            {
                entry.State = EntityState.Added;
            }
        }

        await _db.SaveChangesAsync(ct);
    }

    public async Task InsertDuplicatePeriodForTestAsync(CancellationToken ct = default)
    {
        var bill = Bill.Create("Internet VNPT", BillCategory.TienIch, 250_000m, BillingCycle.Monthly, 15, null, new DateOnly(2026, 12, 19));
        await SaveAsync(bill, ct);
        var due = bill.Periods[0].DueDate;
        await _db.Database.ExecuteSqlInterpolatedAsync(
            $"INSERT INTO BillPeriods (Id, BillId, DueDate, Status, Version) VALUES ({Guid.NewGuid()}, {bill.Id}, {due}, {"Unpaid"}, {1})",
            ct);
    }

    public ValueTask DisposeAsync() => _db.DisposeAsync();
}
