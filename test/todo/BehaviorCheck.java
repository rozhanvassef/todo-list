package todo;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Runs every user story through the command line and checks the visible result.
 * It only uses Main.start, so the same file runs on the first and on the refactored version.
 * Run: java -cp out todo.BehaviorCheck [transcript-file]
 */
public class BehaviorCheck {
    private static final String TODAY = "2027-01-10";
    private static final String NEXT_DAY = "@next-day";
    private static final String ALI = "1|ali|password1|2|ali|password1|";
    private static final String NOT_FOUND = "خطا: مورد یافت نشد.";

    private static final StringBuilder transcript = new StringBuilder();
    private static int failures = 0;

    public static void main(String[] args) throws Exception {
        // In each scenario "|" separates the lines typed by the user.
        // The expected fragments must appear in this order; a fragment after "!" must not appear.
        check("01-a register trims the username and allows login", "1|  ali  |password1|2|ali|password1",
                "حساب ساخته شد", "وارد حساب شدید", "(کاربر: ali)");
        check("01-b register rejects an empty username", "1|   |password1", "نام کاربری الزامی است", "!حساب ساخته شد");
        check("01-c register rejects an empty password", "1|ali|", "رمز عبور الزامی است", "!حساب ساخته شد");
        check("01-d register rejects 7 characters", "1|ali|1234567|2|ali|1234567",
                "دست‌کم ۸ نویسه", "نادرست است", "!حساب ساخته شد");
        check("01-e register rejects a duplicate username", "1|ali|password1|1| ali |password2|2|ali|password2|2|ali|password1",
                "حساب ساخته شد", "قبلاً ثبت شده", "نادرست است", "وارد حساب شدید");

        check("02-a login accepts the right password", ALI, "وارد حساب شدید", "(کاربر: ali)");
        check("02-b login rejects a wrong password", "1|ali|password1|2|ali|password2|4",
                "نادرست است", "(مهمان)", "ابتدا وارد حساب شوید", "!وارد حساب شدید");
        check("02-c login rejects an unknown username", "2|sara|password1", "نادرست است", "(مهمان)", "!وارد حساب شدید");

        check("03-a logout requires a new login for stories 4 to 12", ALI + "3|4|5|6|7|8|9|10|11|12",
                "از حساب خارج شدید", "(مهمان)",
                "ابتدا وارد حساب شوید", "ابتدا وارد حساب شوید", "ابتدا وارد حساب شوید",
                "ابتدا وارد حساب شوید", "ابتدا وارد حساب شوید", "ابتدا وارد حساب شوید",
                "ابتدا وارد حساب شوید", "ابتدا وارد حساب شوید", "ابتدا وارد حساب شوید");
        check("03-b data is still there after logout and login", ALI + "4|درس|3|2|ali|password1|5",
                "از حساب خارج شدید", "وارد حساب شدید", "نام: درس");

        check("04-a create list trims the name", ALI + "4|  درس  |5", "فهرست با شناسهٔ 1 ساخته شد", "نام: درس | ");
        check("04-b create list accepts 40 and rejects 0 and 41 characters",
                ALI + "4|   |4|" + "a".repeat(41) + "|5|4|" + "b".repeat(40),
                "بین ۱ تا ۴۰", "بین ۱ تا ۴۰", "هنوز فهرستی ندارید", "فهرست با شناسهٔ 1 ساخته شد");
        check("04-c create list rejects a duplicate name of the same user", ALI + "4|درس|4| درس |5",
                "ساخته شد", "فهرستی با این نام دارید", "شناسه: 1 | نام: درس", "!شناسه: 2");
        check("04-d another user can use the same name", ALI + "4|درس|3|1|sara|password2|2|sara|password2|4|درس|5",
                "فهرست با شناسهٔ 1", "فهرست با شناسهٔ 2", "شناسه: 2 | نام: درس", "!شناسه: 1 | نام");

        check("05-a show lists counts pending tasks only",
                ALI + "4|درس|4|خرید|7|1|تمرین|3||7|1|مطالعه|1||10|2|1|5",
                "شناسه: 1 | نام: درس | کارهای باقی‌مانده: 1", "شناسه: 2 | نام: خرید | کارهای باقی‌مانده: 0");
        check("05-b show lists without any list", ALI + "5", "هنوز فهرستی ندارید");

        check("06-a delete an empty list", ALI + "4|درس|6|1|5", "فهرست حذف شد", "هنوز فهرستی ندارید");
        check("06-b a done task prevents deletion", ALI + "4|درس|7|1|تمرین|2||10|1|1|6|1|5",
                "فهرست خالی نیست", "نام: درس", "!فهرست حذف شد");
        check("06-c missing or foreign list", ALI + "4|درس|3|1|sara|password2|2|sara|password2|6|1|6|99|3|2|ali|password1|5",
                NOT_FOUND, NOT_FOUND, "نام: درس", "!فهرست حذف شد");

        check("07-a add tasks with the same title, with and without deadline",
                ALI + "4|درس|7|1|  تمرین  |3|" + TODAY + "|7|1|تمرین|1||8|1",
                "شناسه: 1 | عنوان: تمرین | اولویت: زیاد | مهلت: " + TODAY + " | وضعیت: انجام‌نشده",
                "شناسه: 2 | عنوان: تمرین | اولویت: کم | مهلت: بدون مهلت | وضعیت: انجام‌نشده");
        check("07-b add task rejects bad titles and accepts 80 characters",
                ALI + "4|درس|7|1|  |1||7|1|" + "a".repeat(81) + "|1||8|1|7|1|" + "b".repeat(80) + "|1|",
                "بین ۱ تا ۸۰", "بین ۱ تا ۸۰", "این فهرست کاری ندارد", "کار با شناسهٔ 1 افزوده شد");
        check("07-c add task rejects a bad priority or deadline",
                ALI + "4|درس|7|1|تمرین|4|7|1|تمرین|1|2027-02-30|7|1|تمرین|1|2027-01-09|8|1",
                "اولویت باید", "تاریخ معتبر میلادی", "قبل از امروز", "این فهرست کاری ندارد", "!افزوده شد");
        check("07-d missing or foreign list", ALI + "4|درس|3|1|sara|password2|2|sara|password2|7|1|کار|1||7|99|کار|1||3|2|ali|password1|8|1",
                NOT_FOUND, NOT_FOUND, "این فهرست کاری ندارد", "!افزوده شد");

        check("08-a show tasks of one list only", ALI + "4|درس|4|خرید|7|1|تمرین|2||7|2|نان|1||8|2",
                "عنوان: نان | اولویت: کم | مهلت: بدون مهلت", "!عنوان: تمرین");
        check("08-b show an empty list", ALI + "4|درس|8|1", "این فهرست کاری ندارد");
        check("08-c missing or foreign list", ALI + "4|درس|3|1|sara|password2|2|sara|password2|8|1|8|99|8|x",
                NOT_FOUND, NOT_FOUND, "شناسه باید یک عدد صحیح باشد");

        String oneTask = ALI + "4|درس|7|1|تمرین|3|" + TODAY + "|";
        check("09-a edit all values and remove the deadline",
                oneTask + "9|1|پروژه|1|2027-02-01|8|1|9|1|||-|8|1",
                "کار ویرایش شد", "عنوان: پروژه | اولویت: کم | مهلت: 2027-02-01",
                "کار ویرایش شد", "عنوان: پروژه | اولویت: کم | مهلت: بدون مهلت");
        check("09-b one invalid value cancels the whole edit",
                oneTask + "9|1|پروژه|1|2027-01-09|9|1|پروژه|7|9|1|  |1|-|8|1",
                "قبل از امروز", "اولویت باید", "بین ۱ تا ۸۰",
                "وضعیت: انجام‌نشده", "!کار ویرایش شد", "!عنوان: پروژه", "!اولویت: کم");
        check("09-c a done task cannot be edited", oneTask + "10|1|1|9|1|8|1",
                "کار انجام‌شده قابل ویرایش نیست", "عنوان: تمرین", "!کار ویرایش شد");
        check("09-d an unchanged past deadline does not block editing",
                oneTask + NEXT_DAY + "|9|1|پروژه|||8|1", "کار ویرایش شد", "عنوان: پروژه | اولویت: زیاد | مهلت: " + TODAY);
        check("09-e missing or foreign task", oneTask + "3|1|sara|password2|2|sara|password2|9|1|9|99",
                NOT_FOUND, NOT_FOUND, "!کار ویرایش شد");

        check("10-a change status in both directions and update the count", oneTask + "10|1|1|5|10|1|2|5",
                "وضعیت کار تغییر کرد", "باقی‌مانده: 0", "وضعیت کار تغییر کرد", "باقی‌مانده: 1");
        check("10-b reject the current status", oneTask + "10|1|2|10|1|1|10|1|1|5",
                "در همین وضعیت است", "وضعیت کار تغییر کرد", "در همین وضعیت است", "باقی‌مانده: 0");
        check("10-c missing or foreign task", oneTask + "3|1|sara|password2|2|sara|password2|10|1|1|10|99|1|3|2|ali|password1|5",
                NOT_FOUND, NOT_FOUND, "باقی‌مانده: 1", "!وضعیت کار تغییر کرد");

        check("11-a delete a pending and a done task after confirmation",
                oneTask + "7|1|مطالعه|1||10|2|1|11|1|بله|11|2|بله|8|1",
                "«تمرین» حذف شود؟", "کار حذف شد", "«مطالعه» حذف شود؟", "کار حذف شد", "این فهرست کاری ندارد");
        check("11-b cancel the deletion", oneTask + "11|1|خیر|8|1", "حذف لغو شد", "عنوان: تمرین", "!کار حذف شد");
        check("11-c missing or foreign task", oneTask + "3|1|sara|password2|2|sara|password2|11|1|11|99|3|2|ali|password1|8|1",
                NOT_FOUND, NOT_FOUND, "وضعیت: انجام‌نشده", "!حذف شود؟");

        check("12-a overdue tasks are pending, past and sorted by deadline then id",
                ALI + "4|درس|4|خرید|7|1|سوم|1|2027-01-11|7|2|دوم|1|2027-01-10|7|1|اول|1|2027-01-10"
                        + "|7|1|انجام|1|2027-01-10|10|4|1|7|1|امروز|1|2027-01-12|7|1|بی‌مهلت|1||"
                        + NEXT_DAY + "|" + NEXT_DAY + "|12",
                "@@", "شناسه: 2 | عنوان: دوم", "فهرست: خرید", "شناسه: 3 | عنوان: اول", "فهرست: درس",
                "شناسه: 1 | عنوان: سوم", "!عنوان: انجام", "!عنوان: امروز", "!عنوان: بی‌مهلت");
        check("12-b nothing is overdue on the day of the deadline", oneTask + "12", "کار عقب‌افتاده‌ای ندارید");
        check("12-c overdue tasks of other users are hidden",
                oneTask + NEXT_DAY + "|3|1|sara|password2|2|sara|password2|12", "کار عقب‌افتاده‌ای ندارید", "!عنوان: تمرین");

        if (args.length > 0) {
            Files.writeString(Path.of(args[0]), transcript, StandardCharsets.UTF_8);
        }
        System.out.println(failures == 0 ? "ALL SCENARIOS PASSED" : failures + " CHECK(S) FAILED");
        if (failures > 0) {
            System.exit(1);
        }
    }

    private static void check(String name, String typedLines, String... expected) {
        String output = run(typedLines);
        transcript.append("##### ").append(name).append('\n').append(output).append('\n');
        List<String> problems = new ArrayList<>();
        int from = 0;
        for (String fragment : expected) {
            if (fragment.equals("@@")) {
                from = output.lastIndexOf("> 12\n");
            } else if (fragment.startsWith("!")) {
                if (output.contains(fragment.substring(1))) {
                    problems.add("unexpected: " + fragment.substring(1));
                }
            } else {
                int index = output.indexOf(fragment, from);
                if (index < 0) {
                    problems.add("missing: " + fragment);
                } else {
                    from = index + fragment.length();
                }
            }
        }
        failures += problems.size();
        System.out.println((problems.isEmpty() ? "PASS  " : "FAIL  ") + name + (problems.isEmpty() ? "" : " " + problems));
    }

    private static String run(String typedLines) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        MovableClock clock = new MovableClock();
        Main.start(new ScriptedInput(typedLines, out, clock), out, clock);
        return bytes.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }

    /** Feeds the typed lines one by one, echoes them, and moves the clock on "@next-day". */
    private static final class ScriptedInput extends BufferedReader {
        private final String[] lines;
        private final PrintStream out;
        private final MovableClock clock;
        private int next = 0;

        ScriptedInput(String typedLines, PrintStream out, MovableClock clock) {
            super(new StringReader(""));
            this.lines = typedLines.split("\\|", -1);
            this.out = out;
            this.clock = clock;
        }

        @Override
        public String readLine() {
            while (next < lines.length && lines[next].equals(NEXT_DAY)) {
                clock.nextDay();
                next++;
            }
            if (next >= lines.length) {
                out.print("> (end)\n");
                return null;
            }
            out.print("> " + lines[next] + "\n");
            return lines[next++];
        }
    }

    private static final class MovableClock extends Clock {
        private Instant now = Instant.parse(TODAY + "T09:00:00Z");

        void nextDay() {
            now = now.plus(1, ChronoUnit.DAYS);
        }

        @Override
        public Instant instant() {
            return now;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }
    }
}
