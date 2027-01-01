package todo.model;

/** The id does not exist or belongs to another user; the two cases are not distinguished on purpose. */
public class NotFoundException extends DomainException {
    public NotFoundException() {
        super("مورد یافت نشد.");
    }
}
