import java.util.Comparator;
import java.util.Locale;
import java.util.Objects;

/**
 * Модель облікового запису користувача.
 * <p>
 * Ідентичність (equals/hashCode) визначається ВИКЛЮЧНО полем email без урахування регістру.
 * Природне впорядкування (Comparable): lastName -> firstName -> secondName -> email.
 */
public class User implements Comparable<User> {

    private final String firstName;
    private final String secondName;
    private final String lastName;
    private final String email;      // бізнес-ключ унікальності
    private String passHash;         // мутабельне поле, в equals/hashCode НЕ входить

    /** Єдиний компаратор природного порядку (використовується в compareTo). */
    private static final Comparator<User> NATURAL_ORDER = Comparator
            .comparing(User::getLastName)
            .thenComparing(User::getFirstName)
            .thenComparing(User::getSecondName)
            .thenComparing(User::getEmail, String.CASE_INSENSITIVE_ORDER);

    public User(String firstName, String secondName, String lastName, String email, String passHash) {
        this.firstName = requireNonBlank(firstName, "firstName");
        this.secondName = requireNonBlank(secondName, "secondName");
        this.lastName = requireNonBlank(lastName, "lastName");
        this.email = requireNonBlank(email, "email");
        this.passHash = requireNonBlank(passHash, "passHash");
    }

    private static String requireNonBlank(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getSecondName() {
        return secondName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getPassHash() {
        return passHash;
    }

    public void setPassHash(String passHash) {
        this.passHash = requireNonBlank(passHash, "passHash");
    }

    /** Два користувачі однакові, якщо збігається email (без урахування регістру). */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        User other = (User) o;
        return email.equalsIgnoreCase(other.email);
    }

    /** hashCode узгоджений з equals: рахується від email у нижньому регістрі. */
    @Override
    public int hashCode() {
        return email.toLowerCase(Locale.ROOT).hashCode();
    }

    /**
     * Природний порядок: прізвище, ім'я, друге ім'я, email.
     * Увага: цей порядок НЕ узгоджений з equals (два об'єкти з однаковим email,
     * але різними іменами, мають compareTo != 0, хоча equals == true).
     */
    @Override
    public int compareTo(User other) {
        return NATURAL_ORDER.compare(this, other);
    }

    /** passHash навмисно не виводиться з міркувань безпеки. */
    @Override
    public String toString() {
        return "User{lastName='" + lastName + "', firstName='" + firstName + "', email='" + email + "'}";
    }
}