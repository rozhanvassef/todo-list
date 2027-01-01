package todo.model;

import java.util.Objects;

/** Entity: an account, identified by its id. */
public final class User {
    private final long id;
    private final Username username;
    private final PasswordHash passwordHash;

    public User(long id, Username username, PasswordHash passwordHash) {
        this.id = id;
        this.username = Objects.requireNonNull(username);
        this.passwordHash = Objects.requireNonNull(passwordHash);
    }

    public long getId() {
        return id;
    }

    public Username getUsername() {
        return username;
    }

    public PasswordHash getPasswordHash() {
        return passwordHash;
    }
}
