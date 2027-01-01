package todo.cli;

import todo.cli.MenuItem.Audience;
import todo.service.AccountService;

import java.util.List;

/** Input and output of stories 1 to 3. */
public class AccountMenu implements MenuSection {
    private final AccountService accounts;
    private final Terminal terminal;

    public AccountMenu(AccountService accounts, Terminal terminal) {
        this.accounts = accounts;
        this.terminal = terminal;
    }

    @Override
    public List<MenuItem> items() {
        return List.of(
                new MenuItem(1, "ثبت‌نام", Audience.GUEST, this::register),
                new MenuItem(2, "ورود", Audience.GUEST, this::login),
                new MenuItem(3, "خروج از حساب", Audience.MEMBER, this::logout));
    }

    private void register() {
        String username = terminal.askText("نام کاربری: ");
        String password = terminal.askText("رمز عبور: ");
        accounts.register(username, password);
        terminal.print("حساب ساخته شد. اکنون وارد شوید.");
    }

    private void login() {
        String username = terminal.askText("نام کاربری: ");
        String password = terminal.askText("رمز عبور: ");
        accounts.login(username, password);
        terminal.print("وارد حساب شدید.");
    }

    private void logout() {
        accounts.logout();
        terminal.print("از حساب خارج شدید.");
    }
}
