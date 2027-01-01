package todo.cli;

import java.util.List;

/** A group of menu items. New sections can be added without changing MainMenu. */
public interface MenuSection {
    List<MenuItem> items();
}
