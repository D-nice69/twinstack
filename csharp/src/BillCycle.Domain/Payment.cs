namespace BillCycle.Domain;

public sealed class Payment
{
    public Guid Id { get; private set; }
    public Guid PeriodId { get; private set; }
    public decimal Amount { get; private set; }
    public DateOnly PaidOn { get; private set; }
    public string CreatedBy { get; private set; } = "";
    public DateTimeOffset CreatedAt { get; private set; }
    public DateTimeOffset? VoidedAt { get; private set; }
    public string? VoidedBy { get; private set; }
    public string? VoidReason { get; private set; }

    private Payment()
    {
    }

    internal Payment(Guid periodId, decimal amount, DateOnly paidOn, string createdBy, DateTimeOffset createdAt)
    {
        Id = Guid.NewGuid();
        PeriodId = periodId;
        Amount = amount;
        PaidOn = paidOn;
        CreatedBy = createdBy;
        CreatedAt = createdAt;
    }

    public bool IsActive => VoidedAt is null;

    internal void Void(string voidedBy, string? reason, DateTimeOffset at)
    {
        VoidedAt = at;
        VoidedBy = voidedBy;
        VoidReason = string.IsNullOrWhiteSpace(reason) ? null : reason.Trim();
    }
}
