package todo.service;

import todo.model.DomainException;
import todo.model.ListName;
import todo.model.Task;
import todo.model.TaskList;
import todo.repository.TaskListRepository;
import todo.repository.TaskRepository;

import java.util.List;

/** Stories 4 to 6: create, show and delete lists. */
public class TaskListService {
    private final TaskListRepository lists;
    private final TaskRepository tasks;
    private final CurrentUser currentUser;
    private final OwnershipGuard guard;

    public TaskListService(TaskListRepository lists, TaskRepository tasks,
                           CurrentUser currentUser, OwnershipGuard guard) {
        this.lists = lists;
        this.tasks = tasks;
        this.currentUser = currentUser;
        this.guard = guard;
    }

    public TaskList createList(String nameText) {
        long userId = currentUser.requireUserId();
        ListName name = new ListName(nameText);
        if (lists.findByOwnerAndName(userId, name).isPresent()) {
            throw new DomainException("فهرستی با این نام دارید.");
        }
        TaskList list = new TaskList(lists.nextId(), userId, name);
        lists.save(list);
        return list;
    }

    public List<ListSummary> getLists() {
        return lists.findByOwner(currentUser.requireUserId()).stream()
                .map(list -> new ListSummary(list.getId(), list.getName().value(), countRemaining(list)))
                .toList();
    }

    public void deleteList(long listId) {
        TaskList list = guard.requireOwnList(listId);
        if (!tasks.findByList(list.getId()).isEmpty()) {
            throw new DomainException("فهرست خالی نیست و حذف نمی‌شود.");
        }
        lists.deleteById(list.getId());
    }

    private long countRemaining(TaskList list) {
        return tasks.findByList(list.getId()).stream().filter(Task::isPending).count();
    }
}
