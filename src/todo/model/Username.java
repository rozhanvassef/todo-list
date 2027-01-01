package todo.model;

/** Value object: a non-empty username without leading or trailing spaces. */
public record Username(String value) {
    public Username {
        value = value == null ? "" : value.strip();
        if (value.isEmpty()) {
            throw new DomainException("نام کاربری الزامی است.");
        }
    }
}
