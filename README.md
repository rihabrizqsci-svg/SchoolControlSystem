<div align="center">

# 🎓 School Control System
### نظام الكنترول المدرسي

**A desktop system for managing a school's examinations, grades, attendance and results — with a fully Arabic, right-to-left interface.**

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/GUI-Swing-5382A1?style=for-the-badge)
![SQL Server](https://img.shields.io/badge/SQL%20Server-Express-CC2927?style=for-the-badge&logo=microsoftsqlserver&logoColor=white)
![Eclipse](https://img.shields.io/badge/IDE-Eclipse-2C2255?style=for-the-badge&logo=eclipseide&logoColor=white)
![OOP](https://img.shields.io/badge/Design-OOP-1F4E79?style=for-the-badge)
![UI](https://img.shields.io/badge/UI-Arabic%20RTL-2E7D32?style=for-the-badge)
![License](https://img.shields.io/badge/License-MIT-yellow?style=for-the-badge)

**[English](#english) · [العربية](#arabic)**

<img src="docs/screenshots/dashboard.png" alt="Administrator dashboard" width="850">

</div>

---

<a id="english"></a>

## 📌 About

**School Control System** helps a school's control office run the whole examination cycle from one place: students and guardians, daily attendance, entering marks, approving grades, calculating results and handling grade appeals.

It was built with **Java (Swing)** and **SQL Server** as the course project for **PGCS653 – Advanced Object-Oriented Programming**, Department of Computer Science, **Omar Al-Mukhtar University**, Fall 2026.

## 🖼️ Screenshots

| Login | Administrator dashboard |
|:---:|:---:|
| <img src="docs/screenshots/login.png" alt="Login screen" width="420"> | <img src="docs/screenshots/dashboard.png" alt="Dashboard" width="420"> |

## ✨ Features

| Role | What they can do |
|---|---|
| 👨‍💼 **Administrator** | Live dashboard (students, teachers, subjects, pending grades, open appeals, attendance rate, charts) · Manage students and link them to guardians · Manage user accounts and roles · Approve entered grades · Decide on grade appeals · Printable reports with export to Excel |
| 👩‍🏫 **Teacher** | Record daily attendance (present / absent / late) · Enter marks per assessment component (coursework 20, midterm 30, final 50) |
| 🎒 **Student** | View approved results with totals, grade bands and pass / fail · View attendance history · Submit a grade appeal and follow its status |
| 👪 **Guardian** | Follow the results and attendance of their linked children |

Every user signs in through **one login screen**, and the system opens the dashboard that matches the account's role.

## 🧱 Object-Oriented Design

| Concept | Where it is applied |
|---|---|
| **Encapsulation** | All model classes keep their fields `private` and expose getters / setters |
| **Inheritance** | `Administrator`, `Teacher`, `Student`, `Guardian` extend `User`; screens extend `BasePage`; dashboards extend `BaseDashboard` |
| **Abstract classes** | `User` (`showDashboard()`), `BasePage`, `BaseDashboard` (`buildPages()`) |
| **Interfaces** | `Validatable`, implemented by `GradeRecord` and `GradeAppeal` |
| **Polymorphism** | `showDashboard()` in every user type; `UserDAO.login()` returns the right `User` subtype |
| **Records & Enums** | `GradeRecord`, `AttendanceRecord` · `AttendanceStatus`, `AssessmentComponent` |
| **Exception handling** | Custom `AuthenticationException` and `ValidationException`, `try-with-resources` for JDBC, transactions with `rollback()` |

## 📊 Result calculation
`ResultCalculator` groups a student's approved marks by subject and applies:
- **Grade bands:** Excellent ≥ 85 · Very Good ≥ 75 · Good ≥ 65 · Pass ≥ 50 · Weak < 50
- **Success rule:** total ≥ 50 **and** final exam ≥ 40% of its maximum

## 🗂️ Project structure

```
src/control/school/com
├── Main.java          entry point
├── presentation/      Swing screens, dashboards, dialogs, theme and icons
├── application/       services (login, students, grades, attendance, appeals) and reports
├── domain/            users, records, enums, result calculation, validation
└── dataaccess/        database connection and DAO classes
database/              SchoolControlDB.sql (schema) · SampleData.sql (demo data)
lib/                   Microsoft JDBC driver for SQL Server
docs/                  class diagrams, JavaDoc, screenshots
```

## 🗄️ Database
SQL Server database `SchoolControlDB`:

| Table | Purpose |
|---|---|
| `Users` | Login accounts and roles |
| `Students` | Student records, linked to `Users` |
| `Subjects` | Subjects taught |
| `Grades` | Mark per student, subject and component, with approval status |
| `Attendance` | Daily attendance |
| `GradeAppeals` | Student appeals and the administrator's decision |
| `GuardianStudents` | Links guardians to their children |

## 🚀 Getting started

**Requirements:** JDK 21+ · SQL Server (Express) on port **1433** with SQL authentication (`sa`)

1. **Create the database:** open `database/SchoolControlDB.sql` in SQL Server Management Studio and execute it, then `database/SampleData.sql` for demo data.
2. **Check the connection** (server, user, password) in `src/control/school/com/dataaccess/DatabaseConnection.java`.
3. **Run it:**
   - **From Eclipse:** *File → Import → Existing Projects into Workspace*, select the project, then run `control.school.com.Main`. The JDBC driver is already included in `lib/`.
   - **Without Eclipse:** download `SchoolControlSystem.jar` from **[Releases](../../releases)** and run `java -jar SchoolControlSystem.jar`.

### 🔑 Demo accounts

| Role | Username | Password |
|---|---|---|
| Administrator | `admin` | `admin123` |
| Teacher | `teacher1` | `teach123` |
| Student | `student1` | `stud123` |
| Guardian | `guardian1` | `guard123` |

## 👩‍💻 Author

**Eng. Rehab Alnuwaisri** — Postgraduate student, Department of Computer Science, Omar Al-Mukhtar University
GitHub: [@rihabrizqsci-svg](https://github.com/rihabrizqsci-svg)

⭐ If you find this project useful, please give it a star!

## 📄 License
This project is released under the [MIT License](LICENSE).

---

<a id="arabic"></a>

<div dir="rtl">

## 📌 نبذة عن المشروع

**نظام الكنترول المدرسي** يساعد مكتب الكنترول في المدرسة على إدارة دورة الامتحانات كاملة من مكان واحد: الطلاب وأولياء الأمور، والحضور اليومي، وإدخال الدرجات واعتمادها، وحساب النتائج، ومتابعة تظلمات الدرجات.

مبني بلغة **Java (Swing)** وقاعدة بيانات **SQL Server**، كمشروع لمقرر **PGCS653 – البرمجة كائنية التوجه المتقدمة**، قسم علوم الحاسوب، **جامعة عمر المختار**، خريف 2026.
واجهة البرنامج **عربية بالكامل** ومن اليمين لليسار.

## ✨ المميزات

| المستخدم | الصلاحيات |
|---|---|
| 👨‍💼 **المدير** | لوحة تحكم بالإحصائيات والرسوم البيانية · إدارة الطلاب وربطهم بأولياء الأمور · إدارة حسابات المستخدمين وصلاحياتهم · اعتماد الدرجات · البت في التظلمات · تقارير قابلة للطباعة والتصدير إلى Excel |
| 👩‍🏫 **المعلم** | تسجيل الحضور اليومي (حاضر / غائب / متأخر) · إدخال الدرجات لكل مكون (أعمال السنة 20، النصفي 30، النهائي 50) |
| 🎒 **الطالب** | عرض النتائج المعتمدة مع المجموع والتقدير وحالة النجاح · عرض سجل الحضور · تقديم تظلم ومتابعة حالته |
| 👪 **ولي الأمر** | متابعة نتائج وحضور أبنائه المرتبطين بحسابه |

يدخل كل مستخدم من **شاشة دخول واحدة**، ويفتح النظام لوحة التحكم المناسبة لصلاحيته.

## 🧱 التصميم كائني التوجه (OOP)

| المفهوم | مكان تطبيقه |
|---|---|
| **التغليف** | كل حقول الكلاسات `private` مع دوال getters و setters |
| **الوراثة** | `Administrator` و`Teacher` و`Student` و`Guardian` ترث من `User`، والشاشات ترث من `BasePage`، ولوحات التحكم ترث من `BaseDashboard` |
| **الكلاسات المجردة** | `User` و`BasePage` و`BaseDashboard` |
| **الواجهات** | `Validatable`، يطبقها `GradeRecord` و`GradeAppeal` |
| **تعدد الأشكال** | `showDashboard()` في كل أنواع المستخدمين، و`UserDAO.login()` يرجع النوع المناسب من `User` |
| **Records و Enums** | `GradeRecord` و`AttendanceRecord` · `AttendanceStatus` و`AssessmentComponent` |
| **معالجة الاستثناءات** | استثناءات مخصصة `AuthenticationException` و`ValidationException`، و`try-with-resources` مع JDBC، والمعاملات مع `rollback()` |

## 📊 حساب النتائج
- **التقديرات:** ممتاز ≥ 85 · جيد جداً ≥ 75 · جيد ≥ 65 · مقبول ≥ 50 · ضعيف أقل من 50
- **قاعدة النجاح:** المجموع ≥ 50 **و** درجة النهائي لا تقل عن 40% من درجته

## 🚀 طريقة التشغيل

**المتطلبات:** JDK 21 أو أحدث · SQL Server (Express) على المنفذ **1433** مع تفعيل الدخول بالمستخدم `sa`

1. **إنشاء قاعدة البيانات:** افتح `database/SchoolControlDB.sql` في SQL Server Management Studio ونفّذه، ثم `database/SampleData.sql` للبيانات التجريبية.
2. **إعدادات الاتصال** (السيرفر واسم المستخدم وكلمة المرور) في الملف `DatabaseConnection.java`.
3. **التشغيل:**
   - **من Eclipse:** *File ← Import ← Existing Projects into Workspace*، ثم شغّل `control.school.com.Main`. مكتبة SQL Server موجودة مسبقاً في فولدر `lib`.
   - **بدون Eclipse:** حمّل الملف `SchoolControlSystem.jar` من صفحة **[Releases](../../releases)** وشغّله بالأمر `java -jar SchoolControlSystem.jar`.

### 🔑 الحسابات التجريبية

| الصلاحية | اسم المستخدم | كلمة المرور |
|---|---|---|
| مدير | `admin` | `admin123` |
| معلم | `teacher1` | `teach123` |
| طالب | `student1` | `stud123` |
| ولي أمر | `guardian1` | `guard123` |

## 👩‍💻 تصميم وتطوير

**م. رحاب النويصري** — طالبة دراسات عليا، قسم علوم الحاسوب، جامعة عمر المختار

⭐ إذا أعجبك المشروع لا تنسَ وضع نجمة!

</div>
