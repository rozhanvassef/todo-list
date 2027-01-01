package todo.service;

import todo.model.NotFoundException;
import todo.model.Task;
import todo.model.TaskList;
import todo.repository.TaskListRepository;
import todo.repository.TaskRepository;

/** The shared rule of stories 4 to 12: users reach only their own lists and tasks. */
public class OwnershipGuard {
    private final TaskListRepository lists;
    private final TaskRepository tasks;
    private final CurrentUser currentUser;

    public OwnershipGuard(TaskListRepository lists, TaskRepository tasks, CurrentUser currentUser) {
        this.lists = lists;
        this.tasks = tasks;
        this.currentUser = currentUser;
    }

    public TaskList requireOwnList(long listId) {
        long userId = currentUser.requireUserId();
        return lists.findById(listId)
                .filter(list -> list.isOwnedBy(userId))
                .orElseThrow(NotFoundException::new);
    }

    public Task requireOwnTask(long taskId) {
        currentUser.requireUserId();
        Task task = tasks.findById(taskId).orElseThrow(NotFoundException::new);
        requireOwnList(task.getListId());
        return task;
    }
}
