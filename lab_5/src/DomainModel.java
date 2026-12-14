import java.util.List;

public class DomainModel {

    public enum Status {
        NEW,
        PAID,
        SHIPPED,
        CANCELLED
    }

    public enum Category {
        ELECTRONICS,
        BOOKS,
        HOME,
        CLOTHING
    }

    public record OrderItem(
            String name,
            Category category,
            double unitPrice,
            int quantity
    ) {}

    public record Order(
            Long id,
            String customerEmail,
            Status status,
            List<OrderItem> items
    ) {}

}