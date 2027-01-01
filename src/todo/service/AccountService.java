package todo.service;

import todo.model.DomainException;
import todo.model.User;
import todo.model.Username;
import todo.repository.UserRepository;

import java.util.Optional;

/** Stories 1 to 3: register, login and logout. */
public class AccountService {
    private static final int MIN_PASSWORD_LENGTH = 8;

    private final UserRepository users;
    private final PasswordHasher hasher;
    private final Session session;

    public AccountService(UserRepository users, PasswordHasher hasher, Session session) {
        this.users = users;
        this.hasher = hasher;
        this.session = session;
    }

    public void register(String usernameText, String password) {
        Username username = new Username(usernameText);
        requireValidPassword(password);
        if (users.findByUsername(username).isPresent()) {
            throw new DomainException("این نام کاربری قبلاً ثبت شده است.");
        }
        users.save(new User(users.nextId(), username, hasher.hash(password)));
    }

    public void login(String usernameText, String password) {
        User user = users.findByUsername(new Username(usernameText))
                .filter(found -> hasher.matches(password, found.getPasswordHash()))
                .orElseThrow(() -> new DomainException("نام کاربری یا رمز عبور نادرست است."));
        session.open(user);
    }

    public void logout() {
        session.requireUserId();
        session.close();
    }

    public Optional<String> currentUsername() {
        return session.getUser().map(user -> user.getUsername().value());
    }

    private static void requireValidPassword(String password) {
        if (password == null || password.isBlank()) {
            throw new DomainException("رمز عبور الزامی است.");
        }
        if (password.codePointCount(0, password.length()) < MIN_PASSWORD_LENGTH) {
            throw new DomainException("رمز عبور باید دست‌کم ۸ نویسه داشته باشد.");
        }
    }
}
