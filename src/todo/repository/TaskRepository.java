package todo.repository;

import todo.model.DataAccessException;
import todo.model.Task;

import java.util.List;
import java.util.Optional;

/**
 * Access to stored tasks. Changes to a returned task are stored only after {@link #save(Task)}.
 * Every method throws {@link DataAccessException} if the storage cannot complete the work.
 */
public interface TaskRepository {
    /** Returns a positive id that was not returned before. */
    long nextId();

    /**
     * Stores the task, or replaces the stored task with the same id. Other tasks do not change.
     *
     * @param task the task to store, not null
     */
    void save(Task task);

    /**
     * Finds a task by id.
     *
     * @return the task, or an empty Optional if the search finished and no such task exists
     * @throws DataAccessException if the search could not be finished
     */
    Optional<Task> findById(long id);

    /**
     * Finds all tasks of a list in ascending id order.
     *
     * @return the tasks, or an empty List if the search finished and the list has no task; never null
     * @throws DataAccessException if the search could not be finished
     */
    List<Task> findByList(long listId);

    /** Removes the task with this id. Does nothing if it does not exist. Other tasks do not change. */
    void deleteById(long id);
}
