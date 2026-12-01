package university.model;

/** Нарушение правила предметной области: операция не выполняется. */
public class DomainException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DomainException(String message) {
        super(message);
    }
}
