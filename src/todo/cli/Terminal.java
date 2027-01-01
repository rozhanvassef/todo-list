package todo.cli;

import todo.model.Priority;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Optional;

/** Prints text, reads lines and converts them to simple values. */
public class Terminal {
    private final BufferedReader in;
    private final PrintStream out;

    public Terminal(BufferedReader in, PrintStream out) {
        this.in = in;
        this.out = out;
    }

    public void print(String line) {
        out.println(line);
    }

    /** Reads one line, or returns an empty Optional at the end of the input. */
    public Optional<String> ask(String prompt) {
        out.print(prompt);
        out.flush();
        try {
            return Optional.ofNullable(in.readLine());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public String askText(String prompt) {
        return ask(prompt).orElseThrow(() -> new InvalidInputException("ورودی ناقص است."));
    }

    public long askId(String prompt) {
        try {
            return Long.parseLong(toLatinDigits(askText(prompt)));
        } catch (NumberFormatException e) {
            throw new InvalidInputException("شناسه باید یک عدد صحیح باشد.");
        }
    }

    public static Priority parsePriority(String text) {
        return switch (toLatinDigits(text)) {
            case "1" -> Priority.LOW;
            case "2" -> Priority.MEDIUM;
            case "3" -> Priority.HIGH;
            default -> throw new InvalidInputException("اولویت باید کم، متوسط یا زیاد باشد (1، 2 یا 3).");
        };
    }

    public static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(toLatinDigits(text));
        } catch (DateTimeParseException e) {
            throw new InvalidInputException("مهلت باید یک تاریخ معتبر میلادی به شکل YYYY-MM-DD باشد.");
        }
    }

    public static String toLatinDigits(String text) {
        StringBuilder result = new StringBuilder();
        for (char c : text.strip().toCharArray()) {
            int digit = Character.digit(c, 10);
            result.append(digit >= 0 ? (char) ('0' + digit) : c);
        }
        return result.toString();
    }
}
