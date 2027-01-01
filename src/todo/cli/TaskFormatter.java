package todo.cli;

import todo.model.Task;

/** Turns a task into one line of text. */
final class TaskFormatter {
    private TaskFormatter() {
    }

    static String format(Task task) {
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
}
