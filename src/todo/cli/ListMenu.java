package todo.cli;

import todo.cli.MenuItem.Audience;
import todo.service.ListSummary;
import todo.service.TaskListService;

import java.util.List;

/** Input and output of stories 4 to 6. */
public class ListMenu implements MenuSection {
    private final TaskListService lists;
    private final Terminal terminal;

    public ListMenu(TaskListService lists, Terminal terminal) {
        this.lists = lists;
        this.terminal = terminal;
    }

    @Override
    public List<MenuItem> items() {
        return List.of(
                new MenuItem(4, "ایجاد فهرست", Audience.MEMBER, this::createList),
                new MenuItem(5, "مشاهدهٔ فهرست‌ها", Audience.MEMBER, this::showLists),
                new MenuItem(6, "حذف فهرست", Audience.MEMBER, this::deleteList));
    }

    private void createList() {
        long id = lists.createList(terminal.askText("نام فهرست: ")).getId();
        terminal.print("فهرست با شناسهٔ " + id + " ساخته شد.");
    }

    private void showLists() {
        List<ListSummary> summaries = lists.getLists();
        if (summaries.isEmpty()) {
            terminal.print("هنوز فهرستی ندارید.");
        }
        for (ListSummary summary : summaries) {
            terminal.print("شناسه: " + summary.id() + " | نام: " + summary.name()
                    + " | کارهای باقی‌مانده: " + summary.remainingTasks());
        }
    }

    private void deleteList() {
        lists.deleteList(terminal.askId("شناسهٔ فهرست: "));
        terminal.print("فهرست حذف شد.");
    }
}
