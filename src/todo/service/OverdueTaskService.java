package todo.service;

import todo.model.TaskList;
import todo.repository.TaskListRepository;
import todo.repository.TaskRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/** Story 12: show the overdue tasks of all lists together. */
public class OverdueTaskService {
    private static final Comparator<OverdueTask> OLDEST_FIRST = Comparator
            .comparing((OverdueTask row) -> row.task().getDeadline().orElseThrow().date())
            .thenComparing(row -> row.task().getId());

    private final TaskListRepository lists;
    private final TaskRepository tasks;
    private final CurrentUser currentUser;
    private final Clock clock;

    public OverdueTaskService(TaskListRepository lists, TaskRepository tasks,
                              CurrentUser currentUser, Clock clock) {
        this.lists = lists;
        this.tasks = tasks;
        this.currentUser = currentUser;
        this.clock = clock;
    }

    public List<OverdueTask> getOverdueTasks() {
        LocalDate today = LocalDate.now(clock);
        return lists.findByOwner(currentUser.requireUserId()).stream()
                .flatMap(list -> overdueTasksOf(list, today))
                .sorted(OLDEST_FIRST)
                .toList();
    }

    private Stream<OverdueTask> overdueTasksOf(TaskList list, LocalDate today) {
        return tasks.findByList(list.getId()).stream()
                .filter(task -> task.isOverdue(today))
                .map(task -> new OverdueTask(task, list.getName().value()));
    }
}
