package todo.service;

/** The only part of the session that the list and task services need. */
public interface CurrentUser {
    /**
     * Returns the id of the logged-in user.
     *
     * @throws todo.model.NotLoggedInException if nobody is logged in
     */
    long requireUserId();
}
