namespace BillCycle.Domain;

public sealed class BillPeriod
{
    public Guid Id { get; private set; }
    public Guid BillId { get; private set; }
    public DateOnly DueDate { get; private set; }
    public decimal? ExpectedAmount { get; private set; }
    public decimal? ActualAmount { get; private set; }
    public PeriodStatus Status { get; private set; }
    public int Version { get; private set; }

    private BillPeriod()
    {
    }

    internal BillPeriod(Guid billId, DateOnly dueDate, decimal? expectedAmount)
    {
        Id = Guid.NewGuid();
        BillId = billId;
        DueDate = dueDate;
        ExpectedAmount = expectedAmount;
        Status = PeriodStatus.Unpaid;
        Version = 1;
    }

    internal void MarkPaid()
    {
        Status = PeriodStatus.Paid;
        Touch();
    }

    internal void MarkUnpaid()
    {
        Status = PeriodStatus.Unpaid;
        Touch();
    }

    internal void MarkSkipped()
    {
        Status = PeriodStatus.Skipped;
        Touch();
    }

    internal void SetExpected(decimal? amount)
    {
        ExpectedAmount = amount;
        Touch();
    }

    internal void SetActual(decimal? amount)
    {
        ActualAmount = amount;
        Touch();
    }

    private void Touch() => Version++;
}
