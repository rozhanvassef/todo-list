package todo.service;

import todo.model.NotLoggedInException;
import todo.model.User;

import java.util.Optional;

/** Remembers who is logged in while the program runs. */
public class Session implements CurrentUser {
    private User user;

    public void open(User loggedInUser) {
        this.user = loggedInUser;
    }

    public void close() {
        this.user = null;
    }

    public Optional<User> getUser() {
        return Optional.ofNullable(user);
    }

    @Override
    public long requireUserId() {
        return getUser().orElseThrow(NotLoggedInException::new).getId();
    }
}
