public class CardTransaction extends AbstractTransaction {

    private final String maskedPan;
    private final String cvv;

    public CardTransaction(String transactionId, double rawAmount, String maskedPan, String cvv) {
        super(transactionId, rawAmount);
        this.maskedPan = maskedPan;
        this.cvv = cvv;
    }

    @Override
    public boolean isValid() {
        return maskedPan != null && maskedPan.length() == 16
                && cvv != null && cvv.matches("\\d{3}");
    }

    @Override
    public double getFeeRate() {
        return 0.025;
    }

    @Override
    protected boolean performSettlement() {
        return getRawAmount() <= 50000.0;
    }

    @Override
    public String generateAuditLog() {
        return "[CARD AUDIT] pan=" + maskedPan
                + ", amount=" + getRawAmount()
                + ", status=" + getStatus();
    }
}