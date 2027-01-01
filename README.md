<div dir="rtl">

# مدیریت کارهای روزانه (To Do List)

میان‌ترم عملی درس اصول طراحی نرم‌افزار — دانشگاه صنعتی امیرکبیر

روژان واصف — ۴۰۱۱۳۴۳۴

برنامه با جاوا، رابط خط فرمان و ذخیره‌سازی درون‌حافظه‌ای نوشته شده است و هر ۱۲ داستان کاربری را پوشش می‌دهد. داده‌ها با پایان برنامه پاک می‌شوند.

## پیش‌نیاز

- JDK نسخهٔ ۱۷ یا بالاتر (`java -version`)
- کتابخانهٔ جانبی لازم نیست.

## راهنمای اجرا

دستورها را در پوشهٔ اصلی پروژه اجرا کنید.

</div>

```bash
javac -encoding UTF-8 -d out -sourcepath src src/todo/Main.java
java -cp out todo.Main
```

<div dir="rtl">

در ترمینال ویندوز، برای نمایش درست فارسی ابتدا دستور `chcp 65001` را اجرا کنید یا از ترمینال IntelliJ IDEA استفاده کنید.

ساخت فایل اجرایی `todo.jar`:

</div>

```bash
jar --create --file todo.jar --main-class todo.Main -C out .
java -jar todo.jar
```

<div dir="rtl">

شمارهٔ هر گزینهٔ منو با شمارهٔ داستان کاربری یکسان است. تاریخ‌ها میلادی و به شکل `YYYY-MM-DD` هستند.

## بررسی رفتار

</div>

```bash
javac -encoding UTF-8 -d out -sourcepath src src/todo/Main.java
javac -encoding UTF-8 -d out -cp out test/todo/BehaviorCheck.java test/todo/RepositoryContractCheck.java
java -cp out todo.BehaviorCheck docs/behavior/after.txt
java -cp out todo.RepositoryContractCheck
git diff --no-index docs/behavior/before.txt docs/behavior/after.txt
```

<div dir="rtl">

- `BehaviorCheck` چهل سناریوی مربوط به ۱۲ داستان کاربری را از راه خط فرمان اجرا می‌کند.
- `RepositoryContractCheck` قرارداد مخزن‌ها را بررسی می‌کند.
- دستور آخر خروجی پیش و پس از بازطراحی را مقایسه می‌کند. نبود خروجی یعنی رفتار یکسان است.

## ساختار پروژه

</div>

```text
.
├── src/todo
│   ├── Main.java              startup: creates and connects the objects
│   ├── cli                    input, output and menus
│   ├── service                use cases and access rules
│   ├── repository             repository interfaces and their contracts
│   │   └── memory             in-memory implementations
│   ├── security               password hashing
│   └── model                  entities, value objects and exceptions
├── test/todo                  behavior and repository contract checks
├── docs
│   ├── domain                 domain stories and domain model (.puml + .png)
│   ├── uml                    UML diagrams (.puml + .png)
│   ├── behavior               output before and after the redesign
│   └── report                 report (.tex + .pdf)
├── .gitignore
└── README.md
```

<div dir="rtl">

## نمودارها

فایل اصلی هر نمودار با پسوند `.puml` کنار تصویر آن قرار دارد و با [PlantUML](https://plantuml.com) ساخته شده است.

- داستان‌های دامنه: `docs/domain/stories`
- مدل دامنه: `docs/domain/domain-model.puml`
- کلاس، شیء، فعالیت، کامپوننت، استقرار و توالی: `docs/uml`

گزارش کامل: [docs/report/report.pdf](docs/report/report.pdf)

</div>
