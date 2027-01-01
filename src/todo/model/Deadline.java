package todo.model;

import java.time.LocalDate;
import java.util.Objects;

/** Value object: the Gregorian due date of a task. */
public record Deadline(LocalDate date) {
    public Deadline {
        Objects.requireNonNull(date);
    }

    /** Creates a new deadline and rejects dates before today. */
    public static Deadline upcoming(LocalDate date, LocalDate today) {
        if (date.isBefore(today)) {
            throw new DomainException("مهلت نمی‌تواند قبل از امروز باشد.");
        }
        return new Deadline(date);
    }

    public boolean isBefore(LocalDate day) {
        return date.isBefore(day);
    }
}
