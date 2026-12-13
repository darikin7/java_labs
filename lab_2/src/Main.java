public class Main {

    // Статичний масив фіксованого розміру
    private static ProductItem[] items = new ProductItem[4];

    public static void main(String[] args) {

        // 1. Інстанціювання: обидва конструктори
        items[0] = new ProductItem("Ноутбук", "Електроніка", 25000.0, 10); // повний
        items[1] = new ProductItem("Смартфон", "Електроніка", 15000.0, 20); // повний
        items[2] = new ProductItem("Миша", 450.0);                          // перевантажений
        items[3] = new ProductItem("Клавіатура", 1200.0);                   // перевантажений

        System.out.println("=== Створені товари ===");
        for (ProductItem item : items) {
            System.out.println(item.getId() + " | " + item.getName() + " | "
                    + item.getCategory() + " | " + item.getBasePrice() + " | "
                    + item.getStockQuantity());
        }

        // 2. Поведінка посилань: два посилання на один об'єкт у Heap
        System.out.println("\n=== Посилання ===");
        ProductItem itemRef1 = items[0];
        ProductItem itemRef2 = itemRef1;          // копіюється посилання, не об'єкт

        itemRef2.setName("Ігровий ноутбук");      // змінюємо через itemRef2
        System.out.println(itemRef1.getName());   // Ігровий ноутбук
        System.out.println(itemRef1 == itemRef2); // true, це один і той самий об'єкт
        System.out.println(items[0].getName());   // теж Ігровий ноутбук

        // 3. Бізнес-методи
        System.out.println("\n=== restock / dispatch ===");
        itemRef1.restock(5);
        System.out.println("Після restock(5): " + itemRef1.getStockQuantity());   // 15

        System.out.println("dispatch(4): " + itemRef1.dispatch(4));               // true
        System.out.println("Залишок: " + itemRef1.getStockQuantity());            // 11

        // 4. Граничні умови
        System.out.println("\n=== Граничні випадки ===");
        System.out.println("dispatch(100): " + itemRef1.dispatch(100));           // false
        System.out.println("dispatch(0): " + itemRef1.dispatch(0));               // false
        System.out.println("dispatch(-3): " + itemRef1.dispatch(-3));             // false
        System.out.println("Залишок без змін: " + itemRef1.getStockQuantity());   // 11

        System.out.println("setBasePrice(-5): " + itemRef1.setBasePrice(-5));     // false
        System.out.println("setName(\"\"): " + itemRef1.setName(""));             // false

        // 5. Вартість і податок
        System.out.println("\n=== Вартість ===");
        System.out.println("Без податку: " + itemRef1.calculateTotalValuation(false));
        System.out.println("З податком: " + itemRef1.calculateTotalValuation(true));
        System.out.println("Свій податок 7%: " + ProductItem.applyCustomTax(1000.0, 0.07));

        // 6. Лічильник об'єктів
        System.out.println("\nВсього створено об'єктів: " + ProductItem.getTotalActiveItems()); // 4
    }
}
