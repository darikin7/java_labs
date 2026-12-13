public class CryptoTransaction extends AbstractTransaction {

    private final String walletAddress;
    private final int networkConfirmations;

    public CryptoTransaction(String transactionId, double rawAmount,
                             String walletAddress, int networkConfirmations) {
        super(transactionId, rawAmount);
        this.walletAddress = walletAddress;
        this.networkConfirmations = networkConfirmations;
    }

    @Override
    public boolean isValid() {
        return walletAddress != null && walletAddress.length() >= 26;
    }

    @Override
    public double getFeeRate() {
        return 0.005;
    }

    @Override
    protected boolean performSettlement() {
        return networkConfirmations >= 2;
    }

    @Override
    public String generateAuditLog() {
        return "[CRYPTO AUDIT] wallet=" + walletAddress
                + ", confirmations=" + networkConfirmations
                + ", status=" + getStatus();
    }
}