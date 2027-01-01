package todo.service;

import todo.model.Deadline;
import todo.model.Priority;
import todo.model.Task;
import todo.model.TaskList;
import todo.model.TaskStatus;
import todo.model.TaskTitle;
import todo.repository.TaskRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/** Stories 7 to 11: add, show, edit, change the status of and delete tasks. */
public class TaskService {
    private final TaskRepository tasks;
    private final OwnershipGuard guard;
    private final Clock clock;

    public TaskService(TaskRepository tasks, OwnershipGuard guard, Clock clock) {
        this.tasks = tasks;
        this.guard = guard;
        this.clock = clock;
    }

    /** Adds a pending task. A null deadline means "no deadline". */
    public Task addTask(long listId, String titleText, Priority priority, LocalDate deadlineDate) {
        TaskList list = guard.requireOwnList(listId);
        TaskTitle title = new TaskTitle(titleText);
        Deadline deadline = deadlineDate == null ? null : Deadline.upcoming(deadlineDate, today());
        Task task = new Task(tasks.nextId(), list.getId(), title, priority, deadline);
        tasks.save(task);
        return task;
    }

    public List<Task> getTasks(long listId) {
        return tasks.findByList(guard.requireOwnList(listId).getId());
    }

    public Task getTask(long taskId) {
        return guard.requireOwnTask(taskId);
    }

    public Task getEditableTask(long taskId) {
        Task task = guard.requireOwnTask(taskId);
        task.requireEditable();
        return task;
    }

    /** Replaces all editable values, or changes nothing if one of them is invalid. */
    public void editTask(long taskId, String titleText, Priority priority, LocalDate deadlineDate) {
        Task task = getEditableTask(taskId);
        TaskTitle title = new TaskTitle(titleText);
        Deadline deadline = resolveDeadline(task, deadlineDate);
        task.edit(title, priority, deadline);
        tasks.save(task);
    }

    public void changeStatus(long taskId, TaskStatus status) {
        Task task = guard.requireOwnTask(taskId);
        task.changeStatus(status);
        tasks.save(task);
    }

    public void deleteTask(long taskId) {
        tasks.deleteById(guard.requireOwnTask(taskId).getId());
    }

    /** Only a new date must be today or later; the current deadline may already be in the past. */
    private Deadline resolveDeadline(Task task, LocalDate date) {
        if (date == null) {
            return null;
        }
        return task.getDeadline()
                .filter(current -> current.date().equals(date))
                .orElseGet(() -> Deadline.upcoming(date, today()));
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }
}
