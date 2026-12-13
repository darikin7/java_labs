public class TransactionProcessor {

    private double totalCharged;

    public void processBatch(Processable[] transactions) {
        totalCharged = 0.0;
        for (Processable t : transactions) {
            t.execute(); // динамічна диспетчеризація, без приведення типів
            if (t.getStatus() == TransactionStatus.PROCESSED) {
                totalCharged += t.calculateFinalCharge(t.getRawAmount());
            }
        }
        System.out.printf("Total charged: %.2f%n", totalCharged);
    }

    public double getTotalCharged() {
        return totalCharged;
    }
}