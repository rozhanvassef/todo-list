package todo.model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/** Entity: a task that belongs to exactly one list. A new task is always pending. */
public final class Task {
    private final long id;
    private final long listId;
    private TaskTitle title;
    private Priority priority;
    private Deadline deadline; // null means "no deadline"
    private TaskStatus status = TaskStatus.PENDING;

    public Task(long id, long listId, TaskTitle title, Priority priority, Deadline deadline) {
        this.id = id;
        this.listId = listId;
        this.title = Objects.requireNonNull(title);
        this.priority = Objects.requireNonNull(priority);
        this.deadline = deadline;
    }

    /** Fails if the task is done, because only pending tasks can be edited. */
    public void requireEditable() {
        if (status == TaskStatus.DONE) {
            throw new DomainException("کار انجام‌شده قابل ویرایش نیست.");
        }
    }

    /** Replaces all editable values together. A null deadline removes the deadline. */
    public void edit(TaskTitle newTitle, Priority newPriority, Deadline newDeadline) {
        requireEditable();
        Objects.requireNonNull(newTitle);
        Objects.requireNonNull(newPriority);
        this.title = newTitle;
        this.priority = newPriority;
        this.deadline = newDeadline;
    }

    /** Moves the task to another status and rejects its current status. */
    public void changeStatus(TaskStatus newStatus) {
        if (Objects.requireNonNull(newStatus) == status) {
            throw new DomainException("کار هم‌اکنون در همین وضعیت است.");
        }
        this.status = newStatus;
    }

    public boolean isPending() {
        return status == TaskStatus.PENDING;
    }

    public boolean isOverdue(LocalDate today) {
        return isPending() && deadline != null && deadline.isBefore(today);
    }

    /** Returns an independent task with the same id and values. */
    public Task copy() {
        Task copy = new Task(id, listId, title, priority, deadline);
        copy.status = status;
        return copy;
    }

    public long getId() {
        return id;
    }

    public long getListId() {
        return listId;
    }

    public TaskTitle getTitle() {
        return title;
    }

    public Priority getPriority() {
        return priority;
    }

    public Optional<Deadline> getDeadline() {
        return Optional.ofNullable(deadline);
    }

    public TaskStatus getStatus() {
        return status;
    }
}
