package todo.cli;

import todo.model.Deadline;
import todo.model.DomainException;
import todo.model.Priority;
import todo.model.Task;
import todo.model.TaskList;
import todo.model.TaskStatus;
import todo.service.TodoService;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/** First version: one class handles every menu item with a switch. */
public class TodoCli {
    private final TodoService service;
    private final BufferedReader in;
    private final PrintStream out;

    public TodoCli(TodoService service, BufferedReader in, PrintStream out) {
        this.service = service;
        this.in = in;
        this.out = out;
    }

    public void start() {
        while (true) {
            printMenu();
            String choice = ask("شمارهٔ گزینه: ");
            if (choice == null || toLatinDigits(choice).equals("0")) {
                out.println("برنامه پایان یافت.");
                return;
            }
            try {
                run(toLatinDigits(choice));
            } catch (DomainException e) {
                out.println("خطا: " + e.getMessage());
            }
        }
    }

    private void run(String choice) {
        boolean loggedIn = service.isLoggedIn();
        boolean guestItem = choice.equals("1") || choice.equals("2");
        boolean knownItem = choice.matches("[1-9]|1[0-2]");
        if (!knownItem) {
            throw new DomainException("گزینه نامعتبر است.");
        }
        if (guestItem && loggedIn) {
            throw new DomainException("ابتدا از حساب خارج شوید.");
        }
        if (!guestItem && !loggedIn) {
            throw new DomainException("ابتدا وارد حساب شوید.");
        }
        switch (choice) {
            case "1" -> register();
            case "2" -> login();
            case "3" -> logout();
            case "4" -> createList();
            case "5" -> showLists();
            case "6" -> deleteList();
            case "7" -> addTask();
            case "8" -> showTasks();
            case "9" -> editTask();
            case "10" -> changeStatus();
            case "11" -> deleteTask();
            case "12" -> showOverdue();
            default -> throw new IllegalStateException(choice);
        }
    }

    private void printMenu() {
        out.println();
        if (service.isLoggedIn()) {
            out.println("=== مدیریت کارهای روزانه (کاربر: " + service.currentUsername() + ") ===");
            out.println("3) خروج از حساب");
            out.println("4) ایجاد فهرست");
            out.println("5) مشاهدهٔ فهرست‌ها");
            out.println("6) حذف فهرست");
            out.println("7) افزودن کار");
            out.println("8) مشاهدهٔ کارهای یک فهرست");
            out.println("9) ویرایش کار");
            out.println("10) تغییر وضعیت کار");
            out.println("11) حذف کار");
            out.println("12) مشاهدهٔ کارهای عقب‌افتاده");
        } else {
            out.println("=== مدیریت کارهای روزانه (مهمان) ===");
            out.println("1) ثبت‌نام");
            out.println("2) ورود");
        }
        out.println("0) پایان برنامه");
    }

    private void register() {
        String username = askRequired("نام کاربری: ");
        String password = askRequired("رمز عبور: ");
        service.register(username, password);
        out.println("حساب ساخته شد. اکنون وارد شوید.");
    }

    private void login() {
        String username = askRequired("نام کاربری: ");
        String password = askRequired("رمز عبور: ");
        service.login(username, password);
        out.println("وارد حساب شدید.");
    }

    private void logout() {
        service.logout();
        out.println("از حساب خارج شدید.");
    }

    private void createList() {
        TaskList list = service.createList(askRequired("نام فهرست: "));
        out.println("فهرست با شناسهٔ " + list.getId() + " ساخته شد.");
    }

    private void showLists() {
        List<TaskList> lists = service.getLists();
        if (lists.isEmpty()) {
            out.println("هنوز فهرستی ندارید.");
            return;
        }
        for (TaskList list : lists) {
            out.println("شناسه: " + list.getId() + " | نام: " + list.getName().value()
                    + " | کارهای باقی‌مانده: " + service.countRemaining(list.getId()));
        }
    }

    private void deleteList() {
        service.deleteList(askId("شناسهٔ فهرست: "));
        out.println("فهرست حذف شد.");
    }

    private void addTask() {
        long listId = askId("شناسهٔ فهرست: ");
        String title = askRequired("عنوان: ");
        Priority priority = parsePriority(askRequired("اولویت (1=کم، 2=متوسط، 3=زیاد): "));
        String deadlineText = askRequired("مهلت (YYYY-MM-DD، خالی = بدون مهلت): ").strip();
        LocalDate deadline = deadlineText.isEmpty() ? null : parseDate(deadlineText);
        Task task = service.addTask(listId, title, priority, deadline);
        out.println("کار با شناسهٔ " + task.getId() + " افزوده شد.");
    }

    private void showTasks() {
        List<Task> tasks = service.getTasks(askId("شناسهٔ فهرست: "));
        if (tasks.isEmpty()) {
            out.println("این فهرست کاری ندارد.");
            return;
        }
        for (Task task : tasks) {
            out.println(format(task));
        }
    }

    private void editTask() {
        long taskId = askId("شناسهٔ کار: ");
        Task task = service.getEditableTask(taskId);
        out.println(format(task));
        String title = askRequired("عنوان جدید (خالی = بدون تغییر): ");
        if (title.isEmpty()) {
            title = task.getTitle().value();
        }
        String priorityText = askRequired("اولویت جدید (1=کم، 2=متوسط، 3=زیاد، خالی = بدون تغییر): ");
        Priority priority = priorityText.isEmpty() ? task.getPriority() : parsePriority(priorityText);
        String deadlineText = askRequired("مهلت جدید (YYYY-MM-DD، خالی = بدون تغییر، - = حذف مهلت): ").strip();
        LocalDate deadline;
        if (deadlineText.isEmpty()) {
            deadline = task.getDeadline().map(Deadline::date).orElse(null);
        } else if (deadlineText.equals("-")) {
            deadline = null;
        } else {
            deadline = parseDate(deadlineText);
        }
        service.editTask(taskId, title, priority, deadline);
        out.println("کار ویرایش شد.");
    }

    private void changeStatus() {
        long taskId = askId("شناسهٔ کار: ");
        String choice = toLatinDigits(askRequired("وضعیت جدید (1=انجام‌شده، 2=انجام‌نشده): "));
        TaskStatus status = switch (choice) {
            case "1" -> TaskStatus.DONE;
            case "2" -> TaskStatus.PENDING;
            default -> throw new DomainException("وضعیت باید 1 یا 2 باشد.");
        };
        service.changeStatus(taskId, status);
        out.println("وضعیت کار تغییر کرد.");
    }

    private void deleteTask() {
        long taskId = askId("شناسهٔ کار: ");
        Task task = service.getTask(taskId);
        String answer = askRequired("کار «" + task.getTitle().value() + "» حذف شود؟ (بله/خیر): ").strip();
        if (!answer.equals("بله")) {
            out.println("حذف لغو شد.");
            return;
        }
        service.deleteTask(taskId);
        out.println("کار حذف شد.");
    }

    private void showOverdue() {
        List<Task> tasks = service.getOverdueTasks();
        if (tasks.isEmpty()) {
            out.println("کار عقب‌افتاده‌ای ندارید.");
            return;
        }
        for (Task task : tasks) {
            out.println(format(task) + " | فهرست: " + service.getListName(task.getListId()));
        }
    }

    private static String format(Task task) {
        String priority = switch (task.getPriority()) {
            case LOW -> "کم";
            case MEDIUM -> "متوسط";
            case HIGH -> "زیاد";
        };
        String deadline = task.getDeadline().map(d -> d.date().toString()).orElse("بدون مهلت");
        String status = task.isPending() ? "انجام‌نشده" : "انجام‌شده";
        return "شناسه: " + task.getId() + " | عنوان: " + task.getTitle().value()
                + " | اولویت: " + priority + " | مهلت: " + deadline + " | وضعیت: " + status;
    }

    private String ask(String prompt) {
        out.print(prompt);
        out.flush();
        try {
            return in.readLine();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private String askRequired(String prompt) {
        String line = ask(prompt);
        if (line == null) {
            throw new DomainException("ورودی ناقص است.");
        }
        return line;
    }

    private long askId(String prompt) {
        try {
            return Long.parseLong(toLatinDigits(askRequired(prompt)));
        } catch (NumberFormatException e) {
            throw new DomainException("شناسه باید یک عدد صحیح باشد.");
        }
    }

    private static Priority parsePriority(String text) {
        return switch (toLatinDigits(text)) {
            case "1" -> Priority.LOW;
            case "2" -> Priority.MEDIUM;
            case "3" -> Priority.HIGH;
            default -> throw new DomainException("اولویت باید کم، متوسط یا زیاد باشد (1، 2 یا 3).");
        };
    }

    private static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(toLatinDigits(text));
        } catch (DateTimeParseException e) {
            throw new DomainException("مهلت باید یک تاریخ معتبر میلادی به شکل YYYY-MM-DD باشد.");
        }
    }

    private static String toLatinDigits(String text) {
        StringBuilder result = new StringBuilder();
        for (char c : text.strip().toCharArray()) {
            int digit = Character.digit(c, 10);
            result.append(digit >= 0 ? (char) ('0' + digit) : c);
        }
        return result.toString();
    }
}
