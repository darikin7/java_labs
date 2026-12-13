public interface Auditable {

    String generateAuditLog();

    default void printAuditStdout() {
        System.out.println(generateAuditLog());
    }
}