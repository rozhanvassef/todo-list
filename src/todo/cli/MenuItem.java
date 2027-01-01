package todo.cli;

/** One menu line, the kind of visitor that may use it, and the action behind it. */
public record MenuItem(int number, String label, Audience audience, Runnable action) {
    public enum Audience {
        GUEST, MEMBER
    }
}
