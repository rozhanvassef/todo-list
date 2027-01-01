package todo.service;

import todo.model.Task;

/** One row of story 12: an overdue task and the name of its list. */
public record OverdueTask(Task task, String listName) {
}
