package todo.repository;

import todo.model.DataAccessException;
import todo.model.User;
import todo.model.Username;

import java.util.Optional;

/**
 * Access to stored users.
 * Every method throws {@link DataAccessException} if the storage cannot complete the work.
 */
public interface UserRepository {
    /** Returns a positive id that was not returned before. */
    long nextId();

    /**
     * Stores the user, or replaces the stored user with the same id. Other users do not change.
     *
     * @param user the user to store, not null
     */
    void save(User user);

    /**
     * Finds the user with exactly this username.
     *
     * @return the user, or an empty Optional if the search finished and no such user exists
     * @throws DataAccessException if the search could not be finished
     */
    Optional<User> findByUsername(Username username);
}
