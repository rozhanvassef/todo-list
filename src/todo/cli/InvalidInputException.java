package todo.cli;

/** The typed text does not have the expected shape. */
public class InvalidInputException extends RuntimeException {
    public InvalidInputException(String message) {
        super(message);
    }
}
