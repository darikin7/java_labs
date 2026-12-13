public interface Validatable {

    boolean isValid();

    static boolean isPositiveAmount(double amount) {
        return amount > 0.0;
    }
}