package todo.model;

/**
 * The storage could not complete a read or write. The result is unknown,
 * so this is never used for "nothing was found".
 */
public class DataAccessException extends RuntimeException {
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
