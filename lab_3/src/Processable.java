public interface Processable extends Validatable, Auditable {

    boolean execute();

    double getFeeRate();

    // Додано, щоб TransactionProcessor міг працювати лише через інтерфейс
    // (без instanceof та downcasting).
    double getRawAmount();

    TransactionStatus getStatus();

    default double calculateFinalCharge(double amount) {
        return amount * (1.0 + getFeeRate());
    }
}
