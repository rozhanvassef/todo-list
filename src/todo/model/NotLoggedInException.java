package todo.model;

/** The operation needs a logged-in user. */
public class NotLoggedInException extends DomainException {
    public NotLoggedInException() {
        super("ابتدا وارد حساب شوید.");
    }
}
