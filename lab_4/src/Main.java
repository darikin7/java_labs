import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        // Захисні перевірки конструктора
        try {
            new User("", "Test", "Test", "test@example.com", "hash");
        } catch (IllegalArgumentException e) {
            System.out.println("Перевірка конструктора (blank firstName): " + e.getMessage());
        }
        try {
            new User("Test", "Test", "Test", null, "hash");
        } catch (NullPointerException e) {
            System.out.println("Перевірка конструктора (null email): " + e.getMessage());
        }

        List<User> users = createUsers();

        System.out.println();
        System.out.println("Вхідні дані (" + users.size() + " користувачів):");
        for (int i = 0; i < users.size(); i++) {
            System.out.println("  " + i + ". " + users.get(i));
        }

        UserService.manageWithArrayList(users);
        UserService.manageWithLinkedList(users);
        UserService.manageWithHashSet(users);
        UserService.manageWithLinkedHashSet(users);
        UserService.manageWithTreeSet(users);
    }

    /**
     * 12 користувачів:
     *  - 3 пари з однаковим email (різний регістр і різні інші поля): індекси 4/8, 3/9, 0/11;
     *  - однакові прізвища з різними іменами (Petrenko x3, Melnyk x2, Kovalenko x2).
     */
    private static List<User> createUsers() {
        List<User> list = new ArrayList<>();
        list.add(new User("Ivan", "Oleksandrovych", "Petrenko", "ivan.petrenko@gmail.com", "5f4dcc3b5aa765d6"));
        list.add(new User("Olena", "Ivanivna", "Petrenko", "olena.petrenko@ukr.net", "e10adc3949ba59abbe56e057f20f883e"));
        list.add(new User("Andrii", "Mykolaiovych", "Petrenko", "a.petrenko@example.com", "a1b2c3"));
        list.add(new User("Taras", "Hryhorovych", "Shevchenko", "taras@kobzar.org", "25d55ad283aa400af464c76d713c07ad"));
        list.add(new User("Maria", "Petrivna", "Kovalenko", "maria.kovalenko@gmail.com", "$2a$10$abcdefghijklmnopqrstuv"));
        list.add(new User("Oleh", "Viktorovych", "Bondarenko", "oleh.b@temp.org", "d8578edf8458ce06"));
        list.add(new User("Iryna", "Serhiivna", "Melnyk", "iryna.melnyk@ukr.net", "0192023a7bbd7325"));
        list.add(new User("Dmytro", "Andriiovych", "Tkachenko", "dmytro.t@example.com", "7c6a180b36896a0a8c02787eeafb0e4c"));
        // дублікати за email (інший регістр / інші поля)
        list.add(new User("Mariia", "P.", "Kovalenko", "MARIA.KOVALENKO@GMAIL.COM", "other-hash-9"));
        list.add(new User("T.", "H.", "Shevchenko", "Taras@Kobzar.org", "other-hash-10"));
        list.add(new User("Pavlo", "Ivanovych", "Melnyk", "pavlo.melnyk@temp.org", "ffeeddccbbaa"));
        list.add(new User("Ivan", "O.", "Petrenko-Kovalchuk", "IVAN.PETRENKO@gmail.com", "other-hash-12"));
        return list;
    }
}