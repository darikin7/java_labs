import java.util.List;
public class Main {
    public static void main(String[] a) {
        var s = new OrderAnalyticsService();
        var i1 = new DomainModel.OrderItem("Laptop", DomainModel.Category.ELECTRONICS, 1000, 1);
        var i2 = new DomainModel.OrderItem("Book", DomainModel.Category.BOOKS, 20, 3);
        var i3 = new DomainModel.OrderItem("Phone", DomainModel.Category.ELECTRONICS, 500, 2);
        var o = List.of(
                new DomainModel.Order(1L, "a@x.com", DomainModel.Status.PAID, List.of(i1, i2)),
                new DomainModel.Order(2L, "b@x.com", DomainModel.Status.SHIPPED, List.of(i3, i2)),
                new DomainModel.Order(3L, "a@x.com", DomainModel.Status.CANCELLED, List.of(i3)));
        System.out.println(s.getTopNProductNamesByCategory(o, DomainModel.Category.ELECTRONICS, 5));
        System.out.println(s.getPurchasedCategoriesByCustomer(o, "a@x.com"));
        System.out.println(s.getOrderRevenueStatistics(o));
        System.out.println(s.countOrdersByStatus(o));
        System.out.println(s.calculateRevenueByCategory(o));
        System.out.println(s.findMostExpensiveOrderItem(o));
        s.compareSequentialAndParallelExecution(2_000_000);
    }
}