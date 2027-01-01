package todo.cli;

import todo.cli.MenuItem.Audience;
import todo.model.Deadline;
import todo.model.Priority;
import todo.model.Task;
import todo.model.TaskStatus;
import todo.service.TaskService;

import java.time.LocalDate;
import java.util.List;

/** Input and output of stories 7 to 11. */
public class TaskMenu implements MenuSection {
    private final TaskService tasks;
    private final Terminal terminal;

    public TaskMenu(TaskService tasks, Terminal terminal) {
        this.tasks = tasks;
        this.terminal = terminal;
    }

    @Override
    public List<MenuItem> items() {
        return List.of(
                new MenuItem(7, "افزودن کار", Audience.MEMBER, this::addTask),
                new MenuItem(8, "مشاهدهٔ کارهای یک فهرست", Audience.MEMBER, this::showTasks),
                new MenuItem(9, "ویرایش کار", Audience.MEMBER, this::editTask),
                new MenuItem(10, "تغییر وضعیت کار", Audience.MEMBER, this::changeStatus),
                new MenuItem(11, "حذف کار", Audience.MEMBER, this::deleteTask));
    }

    private void addTask() {
        long listId = terminal.askId("شناسهٔ فهرست: ");
        String title = terminal.askText("عنوان: ");
        Priority priority = Terminal.parsePriority(terminal.askText("اولویت (1=کم، 2=متوسط، 3=زیاد): "));
        String deadlineText = terminal.askText("مهلت (YYYY-MM-DD، خالی = بدون مهلت): ").strip();
        LocalDate deadline = deadlineText.isEmpty() ? null : Terminal.parseDate(deadlineText);
        Task task = tasks.addTask(listId, title, priority, deadline);
        terminal.print("کار با شناسهٔ " + task.getId() + " افزوده شد.");
    }

    private void showTasks() {
        List<Task> found = tasks.getTasks(terminal.askId("شناسهٔ فهرست: "));
        if (found.isEmpty()) {
            terminal.print("این فهرست کاری ندارد.");
        }
        found.forEach(task -> terminal.print(TaskFormatter.format(task)));
    }

    private void editTask() {
        long taskId = terminal.askId("شناسهٔ کار: ");
        Task task = tasks.getEditableTask(taskId);
        terminal.print(TaskFormatter.format(task));
        String title = askNewTitle(task);
        Priority priority = askNewPriority(task);
        LocalDate deadline = askNewDeadline(task);
        tasks.editTask(taskId, title, priority, deadline);
        terminal.print("کار ویرایش شد.");
    }

    private String askNewTitle(Task task) {
        String text = terminal.askText("عنوان جدید (خالی = بدون تغییر): ");
        return text.isEmpty() ? task.getTitle().value() : text;
    }

    private Priority askNewPriority(Task task) {
        String text = terminal.askText("اولویت جدید (1=کم، 2=متوسط، 3=زیاد، خالی = بدون تغییر): ");
        return text.isEmpty() ? task.getPriority() : Terminal.parsePriority(text);
    }

    private LocalDate askNewDeadline(Task task) {
        String text = terminal.askText("مهلت جدید (YYYY-MM-DD، خالی = بدون تغییر، - = حذف مهلت): ").strip();
        if (text.isEmpty()) {
            return task.getDeadline().map(Deadline::date).orElse(null);
        }
        return text.equals("-") ? null : Terminal.parseDate(text);
    }

    private void changeStatus() {
        long taskId = terminal.askId("شناسهٔ کار: ");
        String choice = terminal.askText("وضعیت جدید (1=انجام‌شده، 2=انجام‌نشده): ");
        TaskStatus status = switch (Terminal.toLatinDigits(choice)) {
            case "1" -> TaskStatus.DONE;
            case "2" -> TaskStatus.PENDING;
            default -> throw new InvalidInputException("وضعیت باید 1 یا 2 باشد.");
        };
        tasks.changeStatus(taskId, status);
        terminal.print("وضعیت کار تغییر کرد.");
    }

    private void deleteTask() {
        long taskId = terminal.askId("شناسهٔ کار: ");
        Task task = tasks.getTask(taskId);
        String answer = terminal.askText("کار «" + task.getTitle().value() + "» حذف شود؟ (بله/خیر): ");
        if (!answer.strip().equals("بله")) {
            terminal.print("حذف لغو شد.");
            return;
        }
        tasks.deleteTask(taskId);
        terminal.print("کار حذف شد.");
    }
}
