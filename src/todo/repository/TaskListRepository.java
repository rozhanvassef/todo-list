package todo.repository;

import todo.model.DataAccessException;
import todo.model.ListName;
import todo.model.TaskList;

import java.util.List;
import java.util.Optional;

/**
 * Access to stored lists. Ownership rules are checked by the services, not here.
 * Every method throws {@link DataAccessException} if the storage cannot complete the work.
 */
public interface TaskListRepository {
    /** Returns a positive id that was not returned before. */
    long nextId();

    /**
     * Stores the list, or replaces the stored list with the same id. Other lists do not change.
     *
     * @param list the list to store, not null
     */
    void save(TaskList list);

    /**
     * Finds a list by id.
     *
     * @return the list, or an empty Optional if the search finished and no such list exists
     * @throws DataAccessException if the search could not be finished
     */
    Optional<TaskList> findById(long id);

    /**
     * Finds all lists of a user in ascending id order.
     *
     * @return the lists, or an empty List if the search finished and the user has no list; never null
     * @throws DataAccessException if the search could not be finished
     */
    List<TaskList> findByOwner(long ownerId);

    /**
     * Finds the list of a user with exactly this name.
     *
     * @return the list, or an empty Optional if the search finished and no such list exists
     * @throws DataAccessException if the search could not be finished
     */
    Optional<TaskList> findByOwnerAndName(long ownerId, ListName name);

    /** Removes the list with this id. Does nothing if it does not exist. Other lists do not change. */
    void deleteById(long id);
}
