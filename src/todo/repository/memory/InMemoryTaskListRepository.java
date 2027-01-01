package todo.repository.memory;

import todo.model.ListName;
import todo.model.TaskList;
import todo.repository.TaskListRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** Keeps lists in memory until the program ends. */
public class InMemoryTaskListRepository implements TaskListRepository {
    private final Map<Long, TaskList> lists = new TreeMap<>();
    private long lastId = 0;

    @Override
    public long nextId() {
        return ++lastId;
    }

    @Override
    public void save(TaskList list) {
        lists.put(list.getId(), list);
    }

    @Override
    public Optional<TaskList> findById(long id) {
        return Optional.ofNullable(lists.get(id));
    }

    @Override
    public List<TaskList> findByOwner(long ownerId) {
        return lists.values().stream()
                .filter(list -> list.isOwnedBy(ownerId))
                .toList();
    }

    @Override
    public Optional<TaskList> findByOwnerAndName(long ownerId, ListName name) {
        return findByOwner(ownerId).stream()
                .filter(list -> list.getName().equals(name))
                .findFirst();
    }

    @Override
    public void deleteById(long id) {
        lists.remove(id);
    }
}
