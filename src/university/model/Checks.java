package university.model;

/** Проверки входных данных. */
final class Checks {

    private Checks() {
    }

    static String text(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new DomainException(field + ": значение не может быть пустым");
        }
        return value.trim();
    }

    static String email(String value) {
        String email = text(value, "E-mail");
        if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new DomainException("Некорректный e-mail: " + email);
        }
        return email;
    }

    static int positive(int value, String field) {
        if (value <= 0) {
            throw new DomainException(field + " должно быть положительным числом");
        }
        return value;
    }
}
