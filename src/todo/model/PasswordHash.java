package todo.model;

import java.util.Objects;

/** Value object: a salted password hash. The raw password is never stored. */
public record PasswordHash(String salt, String hash) {
    public PasswordHash {
        Objects.requireNonNull(salt);
        Objects.requireNonNull(hash);
    }
}
