package todo;

import todo.cli.TodoCli;
import todo.service.TodoService;

import java.io.BufferedReader;
import java.io.Console;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.Clock;

/** Starts the application. */
public class Main {
    public static void main(String[] args) {
        Console console = System.console();
        Charset charset = console == null ? StandardCharsets.UTF_8 : console.charset();
        start(new BufferedReader(new InputStreamReader(System.in, charset)),
                new PrintStream(System.out, true, charset),
                Clock.systemDefaultZone());
    }

    /** Creates the objects and runs the menu with the given input, output and clock. */
    public static void start(BufferedReader in, PrintStream out, Clock clock) {
        new TodoCli(new TodoService(clock), in, out).start();
    }
}
