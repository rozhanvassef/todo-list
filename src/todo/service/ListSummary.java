package todo.service;

/** One row of story 5: a list and the number of its pending tasks. */
public record ListSummary(long id, String name, long remainingTasks) {
}
