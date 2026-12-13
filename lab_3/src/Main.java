public class Main {

    public static void main(String[] args) {
        Processable[] batch = {
                new CardTransaction("TX-001", 1000.0, "************1234", "123"),   // успіх
                new CardTransaction("TX-002", 60000.0, "************5678", "456"),  // відмова: > 50000
                new CryptoTransaction("TX-003", 500.0,
                        "1A1zP1eP5QGefi2DMPTfTL5SLmv7DivfNa", 3),                   // успіх
                new CryptoTransaction("TX-004", 700.0,
                        "1BvBMSEYstWetqTFn5Au4m4GFg7xJaNVN2", 1),                   // відмова: < 2 підтверджень
                new CardTransaction("TX-005", 200.0, "************9999", "12a")     // відмова: невалідний CVV
        };

        TransactionProcessor processor = new TransactionProcessor();
        processor.processBatch(batch);

        System.out.println("\n--- Statuses ---");
        for (Processable t : batch) {
            System.out.println(t);
        }

        System.out.println("\n--- equals / hashCode ---");
        CardTransaction item1 = new CardTransaction("SAME-ID", 100.0, "************1111", "111");
        CardTransaction item2 = new CardTransaction("SAME-ID", 999.0, "************2222", "222");
        System.out.println("item1.equals(item2): " + item1.equals(item2));
        System.out.println("hashCode equal: " + (item1.hashCode() == item2.hashCode()));
    }
}