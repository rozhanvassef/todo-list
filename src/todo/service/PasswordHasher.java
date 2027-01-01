package todo.service;

import todo.model.PasswordHash;

/** Hashes and checks passwords. The services do not know the algorithm. */
public interface PasswordHasher {
    PasswordHash hash(String password);

    boolean matches(String password, PasswordHash stored);
}
