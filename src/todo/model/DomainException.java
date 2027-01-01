package todo.model;

/** A business rule was broken. The message is ready to be shown to the user. */
public class DomainException extends RuntimeException {
    public DomainException(String message) {
        super(message);
    }
}
