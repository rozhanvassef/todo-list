package todo;

import todo.cli.AccountMenu;
import todo.cli.ListMenu;
import todo.cli.MainMenu;
import todo.cli.MenuSection;
import todo.cli.OverdueMenu;
import todo.cli.TaskMenu;
import todo.cli.Terminal;
import todo.repository.TaskListRepository;
import todo.repository.TaskRepository;
import todo.repository.UserRepository;
import todo.repository.memory.InMemoryTaskListRepository;
import todo.repository.memory.InMemoryTaskRepository;
import todo.repository.memory.InMemoryUserRepository;
import todo.security.Pbkdf2PasswordHasher;
import todo.service.AccountService;
import todo.service.OverdueTaskService;
import todo.service.OwnershipGuard;
import todo.service.Session;
import todo.service.TaskListService;
import todo.service.TaskService;

import java.io.BufferedReader;
import java.io.Console;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.List;

/** Starts the application. */
public class Main {
    public static void main(String[] args) {
        Console console = System.console();
        Charset charset = console == null ? StandardCharsets.UTF_8 : console.charset();
        start(new BufferedReader(new InputStreamReader(System.in, charset)),
                new PrintStream(System.out, true, charset),
                Clock.systemDefaultZone());
    }

    /** Creates the objects, connects them through constructors and runs the menu. */
    public static void start(BufferedReader in, PrintStream out, Clock clock) {
        start(in, out, clock, new InMemoryUserRepository(),
                new InMemoryTaskListRepository(), new InMemoryTaskRepository());
    }

    /** Runs the same application with the given repository implementations. */
    static void start(BufferedReader in, PrintStream out, Clock clock,
                      UserRepository users, TaskListRepository lists, TaskRepository tasks) {
        Session session = new Session();
        OwnershipGuard guard = new OwnershipGuard(lists, tasks, session);
        AccountService accountService = new AccountService(users, new Pbkdf2PasswordHasher(), session);
        TaskListService listService = new TaskListService(lists, tasks, session, guard);
        TaskService taskService = new TaskService(tasks, guard, clock);
        OverdueTaskService overdueService = new OverdueTaskService(lists, tasks, session, clock);

        Terminal terminal = new Terminal(in, out);
        List<MenuSection> sections = List.of(
                new AccountMenu(accountService, terminal),
                new ListMenu(listService, terminal),
                new TaskMenu(taskService, terminal),
                new OverdueMenu(overdueService, terminal));
        new MainMenu(sections, accountService, terminal).start();
    }
}
