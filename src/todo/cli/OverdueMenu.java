package todo.cli;

import todo.cli.MenuItem.Audience;
import todo.service.OverdueTask;
import todo.service.OverdueTaskService;

import java.util.List;

/** Output of story 12. */
public class OverdueMenu implements MenuSection {
    private final OverdueTaskService overdueTasks;
    private final Terminal terminal;

    public OverdueMenu(OverdueTaskService overdueTasks, Terminal terminal) {
        this.overdueTasks = overdueTasks;
        this.terminal = terminal;
    }

    @Override
    public List<MenuItem> items() {
        return List.of(new MenuItem(12, "مشاهدهٔ کارهای عقب‌افتاده", Audience.MEMBER, this::showOverdue));
    }

    private void showOverdue() {
        List<OverdueTask> rows = overdueTasks.getOverdueTasks();
        if (rows.isEmpty()) {
            terminal.print("کار عقب‌افتاده‌ای ندارید.");
        }
        rows.forEach(row -> terminal.print(
                TaskFormatter.format(row.task()) + " | فهرست: " + row.listName()));
    }
}
