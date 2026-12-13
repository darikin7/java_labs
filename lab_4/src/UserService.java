import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

/**
 * Сервіс, що демонструє роботу з основними контейнерами Java Collections Framework.
 * Усі методи НЕ змінюють вхідну колекцію: вони працюють зі своїми копіями.
 */
public class UserService {

    private UserService() {
    }

    // ------------------------------------------------------------------
    // Метод 1. ArrayList
    // ------------------------------------------------------------------
    public static void manageWithArrayList(List<User> users) {
        printHeader("manageWithArrayList (java.util.ArrayList)");

        // 1) Створення з резервуванням місткості
        ArrayList<User> list = new ArrayList<>(users.size());
        list.ensureCapacity(users.size() + 10);   // уникаємо зайвих перевиділень масиву
        list.addAll(users);
        print("Початковий стан", list);

        // 2) Вставка в середину та порівняння часу з вставкою в кінець
        User inserted = new User("Nazar", "Stepanovych", "Inserted",
                "nazar.inserted@example.com", "hash-inserted");
        int middle = list.size() / 2;
        list.add(middle, inserted);               // O(n): зсув елементів вправо
        print("Після вставки в середину (index = " + middle + ")", list);
        benchmarkInsert();

        // 3) Сортування: природний порядок та компаратор
        Collections.sort(list);
        print("Collections.sort(list) - природний порядок (прізвище, ім'я, ...)", list);

        list.sort(Comparator.comparing(UserService::emailDomain)
                .thenComparing(Comparator.<User>naturalOrder()));
        print("list.sort(Comparator) - за доменом пошти, далі природний порядок", list);

        // 4) subList - це ВІКНО (view) над базовим списком, а не копія
        List<User> view = list.subList(1, 4);
        for (User u : view) {
            u.setPassHash("CHANGED-" + u.getPassHash());
        }
        System.out.println("Змінено passHash у підсписку [1, 4). Базовий список бачить зміни:");
        for (int i = 1; i < 4; i++) {
            System.out.println("  list[" + i + "] " + list.get(i).getEmail()
                    + " -> passHash = " + list.get(i).getPassHash());
        }
        User replacement = new User("Replaced", "Via", "SubList",
                "replaced.sublist@example.com", "hash-replaced");
        view.set(0, replacement);                 // структурно змінюємо вікно -> змінюється і list
        System.out.println("view.set(0, replacement) -> list.get(1) = " + list.get(1));
        // після структурних змін базового списку view використовувати не можна

        // 5) removeIf за предикатом
        boolean removed = list.removeIf(u -> emailDomain(u).equals("temp.org"));
        System.out.println("removeIf(домен == temp.org): видалено = " + removed);
        print("Фінальний стан ArrayList", list);
    }

    /** Порівнює вставку в середину та в кінець ArrayList на синтетичних даних. */
    private static void benchmarkInsert() {
        final int size = 20_000;
        final int inserts = 5_000;
        User extra = new User("Bench", "Mark", "Extra", "extra@bench.com", "hash");

        ArrayList<User> middleList = filledList(size, inserts);
        ArrayList<User> endList = filledList(size, inserts);

        long start = System.nanoTime();
        for (int i = 0; i < inserts; i++) {
            middleList.add(middleList.size() / 2, extra);
        }
        long middleNs = System.nanoTime() - start;

        start = System.nanoTime();
        for (int i = 0; i < inserts; i++) {
            endList.add(extra);
        }
        long endNs = System.nanoTime() - start;

        System.out.printf("Бенчмарк (%d вставок у список з ~%d елементів):%n", inserts, size);
        System.out.printf("  в середину: %.3f мс (O(n) на одну вставку - зсув елементів)%n", middleNs / 1e6);
        System.out.printf("  в кінець:   %.3f мс (амортизовано O(1))%n", endNs / 1e6);
        System.out.println("  (результат орієнтовний: на нього впливають JIT-розігрів і GC)");
    }

    private static ArrayList<User> filledList(int size, int reserve) {
        ArrayList<User> result = new ArrayList<>(size + reserve);
        for (int i = 0; i < size; i++) {
            result.add(new User("F" + i, "S" + i, "L" + i, "user" + i + "@bench.com", "h" + i));
        }
        return result;
    }

    // ------------------------------------------------------------------
    // Метод 2. LinkedList (як List<User> і як Deque<User>)
    // ------------------------------------------------------------------
    public static void manageWithLinkedList(List<User> users) {
        printHeader("manageWithLinkedList (java.util.LinkedList)");

        LinkedList<User> linked = new LinkedList<>(users);
        List<User> asList = linked;               // той самий об'єкт, погляд як на List
        Deque<User> deque = linked;               // той самий об'єкт, погляд як на Deque
        System.out.println("Той самий об'єкт під двома інтерфейсами: asList == deque -> "
                + (asList == deque) + ", size = " + asList.size());
        print("Початковий стан", linked);

        // Методи черги / двонаправленої черги
        User first = new User("First", "In", "Deque", "first@deque.com", "hash-first");
        User last = new User("Last", "In", "Deque", "last@deque.com", "hash-last");
        deque.addFirst(first);
        deque.addLast(last);
        print("Після addFirst() та addLast()", linked);

        System.out.println("peekFirst() = " + deque.peekFirst() + "  (елемент залишається в списку)");
        User polled = deque.pollLast();
        System.out.println("pollLast()  = " + polled + "  (елемент вилучено зі списку)");
        print("Після peekFirst() та pollLast()", linked);

        // Ітерація у зворотному напрямку + заміна через ListIterator.set()
        System.out.println("Зворотна ітерація (hasPrevious/previous):");
        ListIterator<User> it = asList.listIterator(asList.size());
        boolean replaced = false;
        while (it.hasPrevious()) {
            int index = it.previousIndex();
            User current = it.previous();
            System.out.println("  [" + index + "] " + current);
            if (!replaced && current.getLastName().equals("Kovalenko")) {
                User newUser = new User("Replaced", "ByIterator", "Kovalenko",
                        "replaced.kovalenko@example.com", "hash-replaced");
                it.set(newUser);                  // замінює елемент, повернений останнім previous()
                System.out.println("      ^ замінено через listIterator.set(newUser) на " + newUser);
                replaced = true;
            }
        }
        print("Фінальний стан LinkedList", linked);
    }

    // ------------------------------------------------------------------
    // Метод 3. HashSet
    // ------------------------------------------------------------------
    public static void manageWithHashSet(List<User> usersWithDuplicates) {
        printHeader("manageWithHashSet (java.util.HashSet)");

        // 1) Видалення дублікатів за email
        Set<User> set = new HashSet<>();
        for (User u : usersWithDuplicates) {
            if (!set.add(u)) {
                System.out.println("  дублікат відхилено (add() == false): " + u);
            }
        }
        System.out.println("Було: " + usersWithDuplicates.size() + ", стало унікальних: " + set.size());
        print("Вміст HashSet (порядок не гарантований!)", set);

        // 2) Пошук contains() за O(1) - порівняння лише за email
        if (!usersWithDuplicates.isEmpty()) {
            String targetEmail = usersWithDuplicates.get(0).getEmail().toUpperCase(Locale.ROOT);
            User probe = new User("Any", "Any", "Any", targetEmail, "any-hash");
            System.out.println("contains(new User(..., \"" + targetEmail + "\", ...)) = " + set.contains(probe)
                    + "   <- інші поля та регістр email не мають значення");
        }
        User missing = new User("No", "Such", "User", "no.such@email.com", "x");
        System.out.println("contains(new User(..., \"no.such@email.com\", ...)) = " + set.contains(missing));

        // 3) Антипатерн: passHash у hashCode() + модифікація після додавання у HashSet
        demonstrateMutableHashCodeAntipattern();
    }

    /**
     * Демонстрація: якщо мутабельне поле входить у hashCode(), то зміна цього поля
     * після додавання об'єкта в HashSet "губить" об'єкт у таблиці.
     */
    private static void demonstrateMutableHashCodeAntipattern() {
        System.out.println();
        System.out.println("--- Антипатерн: passHash входить у hashCode() ---");
        Set<UnsafeUser> bad = new HashSet<>();
        UnsafeUser victim = new UnsafeUser("victim@example.com", "old-hash");
        bad.add(victim);
        System.out.println("Після add():              contains(victim) = " + bad.contains(victim));

        victim.passHash = "new-hash";             // hashCode змінився, а об'єкт лежить у "старому" кошику
        System.out.println("Після зміни passHash:     contains(victim) = " + bad.contains(victim));
        System.out.println("                          remove(victim)   = " + bad.remove(victim));
        System.out.println("                          size()           = " + bad.size()
                + ", але ітератор його бачить: " + (bad.iterator().next() == victim));
        System.out.println("                          add(victim) ще раз = " + bad.add(victim)
                + ", size() = " + bad.size() + "  (той самий об'єкт тепер двічі!)");
        System.out.println("Висновок: об'єкт неможливо знайти чи видалити за ключем (\"втрата\" елемента,");
        System.out.println("витік пам'яті), порушується гарантія унікальності Set. Тому в hashCode()");
        System.out.println("можна використовувати лише незмінні поля (у User - email).");
    }

    /** Навчальний клас-антипатерн: hashCode залежить від мутабельного passHash. */
    private static final class UnsafeUser {
        private final String email;
        private String passHash;

        private UnsafeUser(String email, String passHash) {
            this.email = email;
            this.passHash = passHash;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            UnsafeUser other = (UnsafeUser) o;
            return email.equalsIgnoreCase(other.email) && Objects.equals(passHash, other.passHash);
        }

        @Override
        public int hashCode() {
            return Objects.hash(email.toLowerCase(Locale.ROOT), passHash);   // <-- помилка
        }
    }

    // ------------------------------------------------------------------
    // Метод 4. LinkedHashSet
    // ------------------------------------------------------------------
    public static void manageWithLinkedHashSet(List<User> userAccessLog) {
        printHeader("manageWithLinkedHashSet (java.util.LinkedHashSet)");

        // 1) Реєстр унікальних користувачів зі збереженням порядку надходження
        LinkedHashSet<User> registry = new LinkedHashSet<>(userAccessLog);
        print("Реєстр унікальних користувачів (insertion-order)", registry);

        // 2) Теоретико-множинні операції над двома наборами
        int n = userAccessLog.size();
        LinkedHashSet<User> setA = new LinkedHashSet<>(userAccessLog.subList(0, Math.min(7, n)));
        LinkedHashSet<User> setB = new LinkedHashSet<>(userAccessLog.subList(n / 2, n));
        print("Множина A (перші записи журналу)", setA);
        print("Множина B (друга половина журналу)", setB);

        LinkedHashSet<User> union = new LinkedHashSet<>(setA);
        union.addAll(setB);
        print("Об'єднання A U B: setA.addAll(setB)", union);

        LinkedHashSet<User> intersection = new LinkedHashSet<>(setA);
        intersection.retainAll(setB);
        print("Перетин A n B: setA.retainAll(setB)", intersection);

        LinkedHashSet<User> difference = new LinkedHashSet<>(setA);
        difference.removeAll(setB);
        print("Різниця A \\ B: setA.removeAll(setB)", difference);
    }

    // ------------------------------------------------------------------
    // Метод 5. TreeSet
    // ------------------------------------------------------------------
    public static void manageWithTreeSet(List<User> users) {
        printHeader("manageWithTreeSet (java.util.TreeSet / NavigableSet)");

        // 1) Природний порядок (Comparable). TreeSet дедуплікує за compareTo(), а не за equals()!
        TreeSet<User> raw = new TreeSet<>(users);
        System.out.println("TreeSet з усіх " + users.size() + " елементів: size = " + raw.size()
                + " (дублікати за email з різними ПІБ НЕ відсіялись: compareTo != equals)");

        List<User> unique = new ArrayList<>(new LinkedHashSet<>(users));   // дедуплікація за email
        TreeSet<User> natural = new TreeSet<>(unique);
        print("TreeSet (Comparable) після дедуплікації за email", natural);

        // 2) Альтернативні компаратори
        Comparator<User> byNameLength = Comparator.comparingInt(UserService::fullNameLength);

        TreeSet<User> lossy = new TreeSet<>(byNameLength);
        lossy.addAll(unique);
        System.out.println("Компаратор лише за довжиною повного імені: size = " + lossy.size()
                + " з " + unique.size() + " (елементи з однаковою довжиною ВТРАЧЕНІ - compare == 0)");

        TreeSet<User> byLength = new TreeSet<>(
                byNameLength.thenComparing(User::getEmail, String.CASE_INSENSITIVE_ORDER));
        byLength.addAll(unique);
        print("TreeSet за довжиною повного імені + email як tie-breaker", byLength);

        TreeSet<User> emailDesc = new TreeSet<>(
                Comparator.comparing(User::getEmail, String.CASE_INSENSITIVE_ORDER).reversed());
        emailDesc.addAll(unique);
        print("TreeSet за email у спадному порядку", emailDesc);

        // 3) Навігаційні запити
        User pivot = elementAt(natural, natural.size() / 2);
        System.out.println("Опорний елемент (pivot): " + pivot);
        System.out.println("higher(pivot) = " + natural.higher(pivot));
        System.out.println("lower(pivot)  = " + natural.lower(pivot));

        User from = elementAt(natural, 2);
        User to = elementAt(natural, 6);
        System.out.println("subSet(from, to): from = " + from + ", to = " + to + " (to не включається)");
        print("Результат subSet(from, to)", natural.subSet(from, to));

        // 4) pollFirst() / pollLast() - вилучають елементи, тому працюємо з копією
        TreeSet<User> copy = new TreeSet<>(natural);
        System.out.println("pollFirst() = " + copy.pollFirst());
        System.out.println("pollLast()  = " + copy.pollLast());
        print("Залишок після pollFirst() та pollLast()", copy);
    }

    // ------------------------------------------------------------------
    // Допоміжні методи
    // ------------------------------------------------------------------
    static String emailDomain(User user) {
        String email = user.getEmail();
        return email.substring(email.indexOf('@') + 1).toLowerCase(Locale.ROOT);
    }

    private static int fullNameLength(User user) {
        return (user.getLastName() + user.getFirstName() + user.getSecondName()).length();
    }

    private static User elementAt(TreeSet<User> set, int index) {
        Iterator<User> it = set.iterator();
        User result = null;
        for (int i = 0; i <= Math.min(index, set.size() - 1) && it.hasNext(); i++) {
            result = it.next();
        }
        return result;
    }

    private static void printHeader(String title) {
        System.out.println();
        System.out.println("=".repeat(80));
        System.out.println(">>> " + title);
        System.out.println("=".repeat(80));
    }

    private static void print(String label, Collection<?> items) {
        System.out.println();
        System.out.println(label + " [" + items.size() + "]:");
        int i = 0;
        for (Object item : items) {
            System.out.println("  " + (i++) + ". " + item);
        }
    }
}