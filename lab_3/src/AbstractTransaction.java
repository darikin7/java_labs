import java.util.Objects;

public abstract class AbstractTransaction implements Processable {

    private final String transactionId;
    private final double rawAmount;
    private final long timestamp;
    private TransactionStatus status;

    protected AbstractTransaction(String transactionId, double rawAmount) {
        if (transactionId == null || transactionId.isBlank()) {
            throw new IllegalArgumentException("transactionId must not be null or blank");
        }
        if (!Validatable.isPositiveAmount(rawAmount)) {
            throw new IllegalArgumentException("rawAmount must be > 0");
        }
        this.transactionId = transactionId;
        this.rawAmount = rawAmount;
        this.timestamp = System.currentTimeMillis();
        this.status = TransactionStatus.PENDING;
    }

    // Template Method
    @Override
    public final boolean execute() {
        if (!isValid()) {
            status = TransactionStatus.REJECTED;
            return false;
        }
        if (performSettlement()) {
            status = TransactionStatus.PROCESSED;
            printAuditStdout();
            return true;
        }
        status = TransactionStatus.REJECTED;
        return false;
    }

    protected abstract boolean performSettlement();

    public String getTransactionId() {
        return transactionId;
    }

    @Override
    public double getRawAmount() {
        return rawAmount;
    }

    public long getTimestamp() {
        return timestamp;
    }

    @Override
    public TransactionStatus getStatus() {
        return status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AbstractTransaction that = (AbstractTransaction) o;
        return transactionId.equals(that.transactionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(transactionId);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName()
                + "{transactionId='" + transactionId + '\''
                + ", rawAmount=" + rawAmount
                + ", status=" + status + '}';
    }
}