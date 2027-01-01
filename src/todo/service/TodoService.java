package todo.service;

import todo.model.Deadline;
import todo.model.DomainException;
import todo.model.ListName;
import todo.model.NotFoundException;
import todo.model.NotLoggedInException;
import todo.model.PasswordHash;
import todo.model.Priority;
import todo.model.Task;
import todo.model.TaskList;
import todo.model.TaskStatus;
import todo.model.TaskTitle;
import todo.model.User;
import todo.model.Username;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** First version: one service runs every story and keeps all data in maps. */
public class TodoService {
    private final Map<Long, User> users = new LinkedHashMap<>();
    private final Map<Long, TaskList> lists = new LinkedHashMap<>();
    private final Map<Long, Task> tasks = new LinkedHashMap<>();
    private final Clock clock;
    private long nextUserId = 1;
    private long nextListId = 1;
    private long nextTaskId = 1;
    private User currentUser;

    public TodoService(Clock clock) {
        this.clock = clock;
    }

    // Stories 1 to 3: account

    public void register(String usernameText, String password) {
        Username username = new Username(usernameText);
        if (password == null || password.isBlank()) {
            throw new DomainException("رمز عبور الزامی است.");
        }
        if (password.codePointCount(0, password.length()) < 8) {
            throw new DomainException("رمز عبور باید دست‌کم ۸ نویسه داشته باشد.");
        }
        if (findUser(username) != null) {
            throw new DomainException("این نام کاربری قبلاً ثبت شده است.");
        }
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        PasswordHash hash = new PasswordHash(
                Base64.getEncoder().encodeToString(salt),
                Base64.getEncoder().encodeToString(hash(password, salt)));
        User user = new User(nextUserId++, username, hash);
        users.put(user.getId(), user);
    }

    public void login(String usernameText, String password) {
        User user = findUser(new Username(usernameText));
        if (user == null || !matches(password, user.getPasswordHash())) {
            throw new DomainException("نام کاربری یا رمز عبور نادرست است.");
        }
        currentUser = user;
    }

    public void logout() {
        requireUserId();
        currentUser = null;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public String currentUsername() {
        requireUserId();
        return currentUser.getUsername().value();
    }

    // Stories 4 to 6: lists

    public TaskList createList(String nameText) {
        long userId = requireUserId();
        ListName name = new ListName(nameText);
        for (TaskList list : lists.values()) {
            if (list.isOwnedBy(userId) && list.getName().equals(name)) {
                throw new DomainException("فهرستی با این نام دارید.");
            }
        }
        TaskList list = new TaskList(nextListId++, userId, name);
        lists.put(list.getId(), list);
        return list;
    }

    public List<TaskList> getLists() {
        long userId = requireUserId();
        List<TaskList> result = new ArrayList<>();
        for (TaskList list : lists.values()) {
            if (list.isOwnedBy(userId)) {
                result.add(list);
            }
        }
        return result;
    }

    public long countRemaining(long listId) {
        long count = 0;
        for (Task task : getTasks(listId)) {
            if (task.isPending()) {
                count++;
            }
        }
        return count;
    }

    public void deleteList(long listId) {
        if (!getTasks(listId).isEmpty()) {
            throw new DomainException("فهرست خالی نیست و حذف نمی‌شود.");
        }
        lists.remove(listId);
    }

    // Stories 7 to 12: tasks

    public Task addTask(long listId, String title, Priority priority, LocalDate deadline) {
        requireList(listId);
        TaskTitle taskTitle = new TaskTitle(title);
        Deadline taskDeadline = deadline == null ? null : Deadline.upcoming(deadline, today());
        Task task = new Task(nextTaskId++, listId, taskTitle, priority, taskDeadline);
        tasks.put(task.getId(), task);
        return task;
    }

    public List<Task> getTasks(long listId) {
        requireList(listId);
        List<Task> result = new ArrayList<>();
        for (Task task : tasks.values()) {
            if (task.getListId() == listId) {
                result.add(task);
            }
        }
        return result;
    }

    public Task getTask(long taskId) {
        requireUserId();
        Task task = tasks.get(taskId);
        if (task == null) {
            throw new NotFoundException();
        }
        requireList(task.getListId());
        return task;
    }

    public Task getEditableTask(long taskId) {
        Task task = getTask(taskId);
        task.requireEditable();
        return task;
    }

    public void editTask(long taskId, String title, Priority priority, LocalDate deadline) {
        Task task = getEditableTask(taskId);
        TaskTitle newTitle = new TaskTitle(title);
        LocalDate currentDate = task.getDeadline().map(Deadline::date).orElse(null);
        Deadline newDeadline = null;
        if (deadline != null) {
            newDeadline = deadline.equals(currentDate)
                    ? new Deadline(deadline)
                    : Deadline.upcoming(deadline, today());
        }
        task.edit(newTitle, priority, newDeadline);
    }

    public void changeStatus(long taskId, TaskStatus status) {
        getTask(taskId).changeStatus(status);
    }

    public void deleteTask(long taskId) {
        getTask(taskId);
        tasks.remove(taskId);
    }

    public List<Task> getOverdueTasks() {
        List<Task> result = new ArrayList<>();
        for (TaskList list : getLists()) {
            for (Task task : getTasks(list.getId())) {
                if (task.isOverdue(today())) {
                    result.add(task);
                }
            }
        }
        result.sort(Comparator
                .comparing((Task task) -> task.getDeadline().orElseThrow().date())
                .thenComparing(Task::getId));
        return result;
    }

    public String getListName(long listId) {
        return requireList(listId).getName().value();
    }

    // Helpers

    private long requireUserId() {
        if (currentUser == null) {
            throw new NotLoggedInException();
        }
        return currentUser.getId();
    }

    private TaskList requireList(long listId) {
        long userId = requireUserId();
        TaskList list = lists.get(listId);
        if (list == null || !list.isOwnedBy(userId)) {
            throw new NotFoundException();
        }
        return list;
    }

    private User findUser(Username username) {
        for (User user : users.values()) {
            if (user.getUsername().equals(username)) {
                return user;
            }
        }
        return null;
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    private static boolean matches(String password, PasswordHash stored) {
        byte[] salt = Base64.getDecoder().decode(stored.salt());
        byte[] expected = Base64.getDecoder().decode(stored.hash());
        return MessageDigest.isEqual(expected, hash(password, salt));
    }

    private static byte[] hash(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 120_000, 256);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Password hashing is not available", e);
        }
    }
}
