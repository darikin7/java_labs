import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class OrderAnalyticsService {
    // Завдання 1
    public List<String> getTopNProductNamesByCategory(
            List<DomainModel.Order> orders,
            DomainModel.Category category,
            int n) {
        return orders.stream()
                .filter(o -> o.status() == DomainModel.Status.PAID
                        || o.status() == DomainModel.Status.SHIPPED)
                .flatMap(o -> o.items().stream())
                .filter(item -> item.category() == category)
                .map(DomainModel.OrderItem::name)
                .distinct()
                .sorted()
                .limit(n)
                .toList();
    }

    // Завдання 2
    public Set<DomainModel.Category> getPurchasedCategoriesByCustomer(
            List<DomainModel.Order> orders,
            String customerEmail) {
        return orders.stream()
                .filter(o -> Objects.equals(o.customerEmail(), customerEmail))
                .flatMap(o -> o.items().stream())
                .map(DomainModel.OrderItem::category)
                .collect(Collectors.toSet());
    }

    // Завдання 3
    public DoubleSummaryStatistics getOrderRevenueStatistics(
            List<DomainModel.Order> orders) {
        return orders.stream()
                .filter(o -> o.status() != DomainModel.Status.CANCELLED)
                .mapToDouble(OrderAnalyticsService::orderTotal)
                .summaryStatistics();
    }

    // Завдання 4
    public Map<DomainModel.Status, Long> countOrdersByStatus(
            List<DomainModel.Order> orders) {
        return orders.stream()
                .collect(Collectors.groupingBy(
                        DomainModel.Order::status,
                        () -> new EnumMap<>(DomainModel.Status.class),
                        Collectors.counting()));
    }

    // Завдання 5
    public Map<DomainModel.Category, Double> calculateRevenueByCategory(
            List<DomainModel.Order> orders) {
        return orders.stream()
                .filter(o -> o.status() == DomainModel.Status.SHIPPED)
                .flatMap(o -> o.items().stream())
                .collect(Collectors.groupingBy(
                        DomainModel.OrderItem::category,
                        () -> new EnumMap<>(DomainModel.Category.class),
                        Collectors.summingDouble(OrderAnalyticsService::itemTotal)));
    }

    // Завдання 6
    public Optional<DomainModel.OrderItem> findMostExpensiveOrderItem(
            List<DomainModel.Order> orders) {
        return orders.stream()
                .flatMap(o -> o.items().stream())
                .max(Comparator.comparingDouble(DomainModel.OrderItem::unitPrice));
    }

    // Завдання 7
    public void compareSequentialAndParallelExecution(int dataSize) {
        // Синтетичні замовлення, детермінована генерація без зовнішнього стану
        List<DomainModel.Order> orders = IntStream.range(0, dataSize)
                .mapToObj(OrderAnalyticsService::syntheticOrder)
                .toList();

        // Прогрів JIT, щоб перший замір не спотворював результат
        sequentialSum(orders);
        parallelSum(orders);

        long seqStart = System.nanoTime();
        double seqResult = sequentialSum(orders);
        long seqTime = System.nanoTime() - seqStart;

        long parStart = System.nanoTime();
        double parResult = parallelSum(orders);
        long parTime = System.nanoTime() - parStart;

        System.out.printf("Розмір даних: %d замовлень%n", dataSize);
        System.out.printf("stream():         %,d нс (%.3f мс), сума = %.2f%n",
                seqTime, seqTime / 1_000_000.0, seqResult);
        System.out.printf("parallelStream(): %,d нс (%.3f мс), сума = %.2f%n",
                parTime, parTime / 1_000_000.0, parResult);
        System.out.printf("Прискорення: %.2fx%n", (double) seqTime / parTime);
    }


    private static double itemTotal(DomainModel.OrderItem item) {
        return item.unitPrice() * item.quantity();
    }

    private static double orderTotal(DomainModel.Order order) {
        return order.items().stream()
                .mapToDouble(OrderAnalyticsService::itemTotal)
                .sum();
    }

    private static double sequentialSum(List<DomainModel.Order> orders) {
        return orders.stream()
                .mapToDouble(OrderAnalyticsService::orderTotal)
                .sum();
    }

    private static double parallelSum(List<DomainModel.Order> orders) {
        return orders.parallelStream()
                .mapToDouble(OrderAnalyticsService::orderTotal)
                .sum();
    }

    private static DomainModel.Order syntheticOrder(int i) {
        DomainModel.Category[] categories = DomainModel.Category.values();
        DomainModel.Status[] statuses = DomainModel.Status.values();
        List<DomainModel.OrderItem> items = IntStream.range(0, 5)
                .mapToObj(k -> new DomainModel.OrderItem(
                        "Item-" + ((i + k) % 100),
                        categories[(i + k) % categories.length],
                        10.0 + ((i * 31 + k * 17) % 500),
                        1 + ((i + k) % 5)))
                .toList();
        return new DomainModel.Order(
                (long) i,
                "user" + (i % 50) + "@example.com",
                statuses[i % statuses.length],
                items);
    }
}