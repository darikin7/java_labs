public class ProductItem {
    // Поля екземпляра
    private final long id;
    private String name;
    private String category;
    private double basePrice;
    private int stockQuantity;

    // Статичні поля
    private static long idCounter;
    private static int totalActiveItems;
    public static final double DEFAULT_TAX_RATE = 0.20;

    // Повний конструктор
    public ProductItem(String name, String category, double basePrice, int stockQuantity) {
        // Захисні умови: спочатку перевіряємо, потім присвоюємо
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Назва не може бути null або порожньою");
        }
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Категорія не може бути null або порожньою");
        }
        if (basePrice < 0.0) {
            throw new IllegalArgumentException("Ціна не може бути від'ємною");
        }
        if (stockQuantity < 0) {
            throw new IllegalArgumentException("Кількість не може бути від'ємною");
        }

        this.id = ++idCounter;          // унікальний id
        this.name = name;
        this.category = category;
        this.basePrice = basePrice;
        this.stockQuantity = stockQuantity;

        totalActiveItems++;             // рахуємо створений об'єкт
    }

    // Перевантажений конструктор
    public ProductItem(String name, double basePrice) {
        this(name, "General", basePrice, 0);   // делегування повному конструктору
    }

    // Методи

    // Геттери
    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    // Сеттери (повертають boolean)
    public boolean setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;           // відхиляємо, стан не змінюється
        }
        this.name = name;
        return true;
    }

    public boolean setCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            return false;
        }
        this.category = category;
        return true;
    }

    public boolean setBasePrice(double basePrice) {
        if (basePrice < 0.0) {
            return false;
        }
        this.basePrice = basePrice;
        return true;
    }

    // Поповнення складу
    public void restock(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Кількість для поповнення має бути більшою за 0");
        }
        stockQuantity += amount;
    }

    // Списання зі складу
    public boolean dispatch(int amount) {
        if (amount <= 0 || amount > stockQuantity) {
            return false;           // стан не змінюється
        }
        stockQuantity -= amount;
        return true;
    }

    // Сумарна вартість залишку
    public double calculateTotalValuation(boolean includeTax) {
        double total = basePrice * stockQuantity;
        if (includeTax) {
            total += total * DEFAULT_TAX_RATE;   // те саме, що total * 1.20
        }
        return total;
    }

    // Статичні методи

    // Кількість створених об'єктів
    public static int getTotalActiveItems() {
        return totalActiveItems;
    }

    // Розрахунок вартості з довільною ставкою
    public static double applyCustomTax(double amount, double customTaxRate) {
        return amount + amount * customTaxRate;   // те саме, що amount * (1 + customTaxRate)
    }
}

