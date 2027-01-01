package todo.cli;

import todo.cli.MenuItem.Audience;
import todo.model.DataAccessException;
import todo.model.DomainException;
import todo.service.AccountService;

import java.util.List;
import java.util.Optional;

/** Shows the menu, runs the chosen item and prints errors. */
public class MainMenu {
    private final List<MenuItem> items;
    private final AccountService accounts;
    private final Terminal terminal;

    public MainMenu(List<MenuSection> sections, AccountService accounts, Terminal terminal) {
        this.items = sections.stream().flatMap(section -> section.items().stream()).toList();
        this.accounts = accounts;
        this.terminal = terminal;
    }

    public void start() {
        while (true) {
            printMenu();
            Optional<String> choice = terminal.ask("شمارهٔ گزینه: ").map(Terminal::toLatinDigits);
            if (choice.isEmpty() || choice.get().equals("0")) {
                terminal.print("برنامه پایان یافت.");
                return;
            }
            try {
                run(choice.get());
            } catch (DomainException | InvalidInputException e) {
                terminal.print("خطا: " + e.getMessage());
            } catch (DataAccessException e) {
                terminal.print("خطا: دسترسی به داده‌ها ممکن نشد. دوباره تلاش کنید.");
            }
        }
    }

    private void printMenu() {
        Optional<String> username = accounts.currentUsername();
        terminal.print("");
        terminal.print("=== مدیریت کارهای روزانه ("
                + username.map(name -> "کاربر: " + name).orElse("مهمان") + ") ===");
        items.stream()
                .filter(item -> item.audience() == currentAudience())
                .forEach(item -> terminal.print(item.number() + ") " + item.label()));
        terminal.print("0) پایان برنامه");
    }

    private void run(String choice) {
        MenuItem item = items.stream()
                .filter(candidate -> String.valueOf(candidate.number()).equals(choice))
                .findFirst()
                .orElseThrow(() -> new InvalidInputException("گزینه نامعتبر است."));
        if (item.audience() != currentAudience()) {
            throw new InvalidInputException(item.audience() == Audience.GUEST
                    ? "ابتدا از حساب خارج شوید."
                    : "ابتدا وارد حساب شوید.");
        }
        item.action().run();
    }

    private Audience currentAudience() {
        return accounts.currentUsername().isPresent() ? Audience.MEMBER : Audience.GUEST;
    }
}
