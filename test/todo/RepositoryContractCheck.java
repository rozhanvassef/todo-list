package todo;

import todo.model.DataAccessException;
import todo.model.Deadline;
import todo.model.ListName;
import todo.model.PasswordHash;
import todo.model.Priority;
import todo.model.Task;
import todo.model.TaskList;
import todo.model.TaskStatus;
import todo.model.TaskTitle;
import todo.model.User;
import todo.model.Username;
import todo.repository.TaskListRepository;
import todo.repository.TaskRepository;
import todo.repository.UserRepository;
import todo.repository.memory.InMemoryTaskListRepository;
import todo.repository.memory.InMemoryTaskRepository;
import todo.repository.memory.InMemoryUserRepository;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Checks the documented repository contracts on the in-memory implementations.
 * Run: java -cp out todo.RepositoryContractCheck
 */
public class RepositoryContractCheck {
    private static int failures = 0;

    public static void main(String[] args) {
        checkUsers(new InMemoryUserRepository());
        checkLists(new InMemoryTaskListRepository());
        checkTasks(new InMemoryTaskRepository());
        checkEmptyResultDiffersFromFailure();
        System.out.println(failures == 0 ? "ALL CONTRACT CHECKS PASSED" : failures + " CHECK(S) FAILED");
        if (failures > 0) {
            System.exit(1);
        }
    }

    private static void checkUsers(UserRepository users) {
        Username ali = new Username("ali");
        check("users: search without match is empty", users.findByUsername(ali).isEmpty());
        User user = new User(users.nextId(), ali, new PasswordHash("salt", "hash"));
        users.save(user);
        check("users: saved user is found", users.findByUsername(ali).orElseThrow().getId() == user.getId());
        check("users: ids are unique", users.nextId() != user.getId());
    }

    private static void checkLists(TaskListRepository lists) {
        ListName name = new ListName("درس");
        check("lists: search by id without match is empty", lists.findById(99).isEmpty());
        check("lists: search by owner without match is empty", lists.findByOwner(1).isEmpty());
        TaskList first = new TaskList(lists.nextId(), 1, name);
        TaskList second = new TaskList(lists.nextId(), 2, name);
        lists.save(second);
        lists.save(first);
        check("lists: search by owner returns only own lists", lists.findByOwner(1).equals(List.of(first)));
        check("lists: search by owner and name works",
                lists.findByOwnerAndName(2, name).equals(Optional.of(second)));
        lists.deleteById(first.getId());
        lists.deleteById(99);
        check("lists: delete keeps other lists",
                lists.findById(first.getId()).isEmpty() && lists.findById(second.getId()).isPresent());
    }

    private static void checkTasks(TaskRepository tasks) {
        check("tasks: search by id without match is empty", tasks.findById(99).isEmpty());
        check("tasks: search by list without match is empty", tasks.findByList(1).isEmpty());
        long firstId = tasks.nextId();
        long secondId = tasks.nextId();
        tasks.save(newTask(secondId));
        tasks.save(newTask(firstId));
        check("tasks: search by list is sorted by id",
                tasks.findByList(1).stream().map(Task::getId).toList().equals(List.of(firstId, secondId)));
        Task changed = tasks.findById(firstId).orElseThrow();
        changed.changeStatus(TaskStatus.DONE);
        check("tasks: a change is not stored before save", tasks.findById(firstId).orElseThrow().isPending());
        tasks.save(changed);
        check("tasks: save changes only the same task", !tasks.findById(firstId).orElseThrow().isPending()
                && tasks.findById(secondId).orElseThrow().isPending());
        tasks.deleteById(firstId);
        tasks.deleteById(99);
        check("tasks: delete keeps other tasks",
                tasks.findById(firstId).isEmpty() && tasks.findById(secondId).isPresent());
    }

    /** The same login runs once on empty data and once on a storage that fails. */
    private static void checkEmptyResultDiffersFromFailure() {
        String empty = login(new InMemoryUserRepository());
        String failed = login(new InMemoryUserRepository() {
            @Override
            public Optional<User> findByUsername(Username username) {
                throw new DataAccessException("Storage is not available", null);
            }
        });
        check("cli: empty result is a normal answer",
                empty.contains("نادرست است") && !empty.contains("دسترسی به داده‌ها"));
        check("cli: storage failure has its own message",
                failed.contains("دسترسی به داده‌ها ممکن نشد") && !failed.contains("نادرست است"));
    }

    private static String login(UserRepository users) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        Main.start(new BufferedReader(new StringReader("2\nali\npassword1\n0\n")),
                new PrintStream(bytes, true, StandardCharsets.UTF_8), Clock.systemUTC(),
                users, new InMemoryTaskListRepository(), new InMemoryTaskRepository());
        return bytes.toString(StandardCharsets.UTF_8);
    }

    private static Task newTask(long id) {
        return new Task(id, 1, new TaskTitle("تمرین"), Priority.HIGH, new Deadline(LocalDate.of(2027, 1, 10)));
    }

    private static void check(String name, boolean passed) {
        System.out.println((passed ? "PASS  " : "FAIL  ") + name);
        if (!passed) {
            failures++;
        }
    }
}
