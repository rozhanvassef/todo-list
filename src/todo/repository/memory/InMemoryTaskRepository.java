package todo.repository.memory;

import todo.model.Task;
import todo.repository.TaskRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** Keeps tasks in memory. It stores and returns copies, so only save changes the stored data. */
public class InMemoryTaskRepository implements TaskRepository {
    private final Map<Long, Task> tasks = new TreeMap<>();
    private long lastId = 0;

    @Override
    public long nextId() {
        return ++lastId;
    }

    @Override
    public void save(Task task) {
        tasks.put(task.getId(), task.copy());
    }

    @Override
    public Optional<Task> findById(long id) {
        return Optional.ofNullable(tasks.get(id)).map(Task::copy);
    }

    @Override
    public List<Task> findByList(long listId) {
        return tasks.values().stream()
                .filter(task -> task.getListId() == listId)
                .map(Task::copy)
                .toList();
    }

    @Override
    public void deleteById(long id) {
        tasks.remove(id);
    }
}
