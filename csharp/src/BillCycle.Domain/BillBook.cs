namespace BillCycle.Domain;

public class BillBook
{
    private readonly List<Bill> _bills = new();

    public IReadOnlyList<Bill> All => _bills;

    public void Add(Bill bill)
    {
        var exists = _bills.Any(b =>
            b.Status != BillStatus.Cancelled &&
            string.Equals(b.Name, bill.Name, StringComparison.OrdinalIgnoreCase));
        if (exists)
        {
            throw new DomainException("error.bill.name.duplicate");
        }

        _bills.Add(bill);
    }

    public List<Bill> DueWithin(DateOnly today, int days)
    {
        var until = today.AddDays(days);
        return _bills
            .Where(b => b.Status == BillStatus.Active && b.NextDueDate is DateOnly due && due <= until)
            .OrderBy(b => b.NextDueDate)
            .ThenBy(b => b.Name)
            .ToList();
    }
}
