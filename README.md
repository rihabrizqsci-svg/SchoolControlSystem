# School Control System · نظام الكنترول المدرسي

**[English](#english) · [العربية](#arabic)**

<a id="english"></a>

## English

A desktop application for managing a school's examination and results cycle: students, attendance, grades, grade approval, results and grade appeals.
Built with **Java (Swing)** and **SQL Server** as the course project for **PGCS653 – Advanced Object-Oriented Programming**, Omar Al-Mukhtar University, Fall 2026.
The user interface is in Arabic (right-to-left).

### Features by user role

| Role | What they can do |
|---|---|
| **Administrator** | Dashboard statistics · Manage students and link them to guardians · Manage user accounts and roles · Approve entered grades · Review and decide on grade appeals |
| **Teacher** | Record daily attendance (present / absent / late) · Enter marks per assessment component (coursework 20, midterm 30, final 50) |
| **Student** | View approved results with totals, grade bands and pass/fail · View attendance history · Submit a grade appeal and follow its status |
| **Guardian** | View the results and attendance of their linked children |

Every user signs in through one login screen; the system opens the dashboard that matches the account's role.

### Object-Oriented Design

| Concept | Where it is applied |
|---|---|
| **Encapsulation** | All model classes keep their fields `private` and expose getters/setters |
| **Inheritance** | `Administrator`, `Teacher`, `Student`, `Guardian` extend `User`; all screens extend `BasePage`; all dashboards extend `BaseDashboard` |
| **Abstract classes** | `User` (abstract `showDashboard()`), `BasePage`, `BaseDashboard` (abstract `buildPages()`) |
| **Interfaces** | `Validatable`, implemented by `GradeRecord` and `GradeAppeal` |
| **Overriding / Polymorphism** | `showDashboard()` in every user type; `buildPages()` and `onShow()` in every dashboard and page; `UserDAO.login()` returns the correct `User` subtype |
| **Records** | `GradeRecord`, `AttendanceRecord` |
| **Enums** | `AttendanceStatus`, `AssessmentComponent` |
| **Exception handling** | Custom `AuthenticationException` and `ValidationException`; `try-with-resources` for JDBC; transactions with `rollback()` on failure |

### Result calculation
`ResultCalculator` groups a student's approved marks by subject and applies:
- **Grade bands:** Excellent ≥ 85 · Very Good ≥ 75 · Good ≥ 65 · Pass ≥ 50 · Weak < 50
- **Success rule:** total ≥ 50 **and** final exam ≥ 40% of its maximum

### Four-layer architecture (Sprint 3)

| Layer | Package | Contents |
|---|---|---|
| 1. Presentation | `control.school.com.presentation` | Swing screens: login, dashboards, pages, dialogs, `UITheme` |
| 2. Application | `control.school.com.application` | Services (`AuthService`, `StudentService`, `GradeService`, `DashboardService`, …) and `reports` |
| 3. Domain | `control.school.com.domain` | `User` hierarchy, records, enums, `ResultCalculator`, `UserFactory`, exceptions |
| 4. Data Access | `control.school.com.dataaccess` | `DatabaseConnection` (Singleton), `DbUtil`, DAOs |

Each layer only calls the layer below it; screens never touch JDBC.

### Design patterns
- **Singleton** — `DatabaseConnection` (one shared connection)
- **Factory Method** — `UserFactory` (creates the right `User` subtype)
- **Strategy** — `Report` interface (each report is a strategy)
- **Template Method** — `AbstractReport.generate()`

### Dashboard & reports
- Dashboard: students, teachers, subjects, pending grades, open appeals, attendance rate, students-per-class bar chart, pass-rate meter.
- Reports (print / export to Excel): students by class · overall results · attendance summary · subject performance.

### Documentation
- `docs/S3_262605.pdf` — Sprint 3 report (statistical analysis, class diagrams, architecture)
- `docs/diagrams/*.svg` — class diagrams
- `doc/` — generated JavaDoc (open `doc/index.html`)

### Database
SQL Server database `SchoolControlDB`:

| Table | Purpose |
|---|---|
| `Users` | Login accounts and roles |
| `Students` | Student records, linked to `Users` by `user_id` |
| `Subjects` | Subjects taught |
| `Grades` | Mark per student, subject and assessment component, plus approval flag |
| `Attendance` | Daily attendance per student |
| `GradeAppeals` | Student appeals and the administrator's decision |
| `GuardianStudents` | Links guardians to their children |

### How to run
**Requirements:** JDK 21, SQL Server (Express), Microsoft JDBC Driver for SQL Server (`mssql-jdbc`), Eclipse IDE.

1. Open `database/SchoolControlDB.sql` in SQL Server Management Studio and execute it, then (optional) `database/SampleData.sql` for demo data.
2. Check the server name, user and password in `DatabaseConnection.java`.
3. Import the project into Eclipse and add the `mssql-jdbc` JAR to the build path.
4. Run `control.school.com.Main`.

### Sample accounts

| Role | Username | Password |
|---|---|---|
| Administrator | `admin` | `admin123` |
| Teacher | `teacher1` | `teach123` |
| Student | `student1` | `stud123` |
| Guardian | `guardian1` | `guard123` |


---

<a id="arabic"></a>

<div dir="rtl">

## العربية

تطبيق سطح مكتب لإدارة دورة الامتحانات والنتائج في المدرسة: الطلاب، والحضور، والدرجات واعتمادها، والنتائج، وتظلمات الدرجات.
مبني بلغة **Java (Swing)** وقاعدة بيانات **SQL Server**، كمشروع لمقرر **PGCS653 – البرمجة كائنية التوجه المتقدمة**، جامعة عمر المختار، خريف 2026.
واجهة البرنامج باللغة العربية (من اليمين لليسار).

### المميزات حسب نوع المستخدم

| المستخدم | الصلاحيات |
|---|---|
| **المدير** | إحصائيات لوحة التحكم · إدارة الطلاب وربطهم بأولياء الأمور · إدارة حسابات المستخدمين وصلاحياتهم · اعتماد الدرجات · مراجعة تظلمات الدرجات والبت فيها |
| **المعلم** | تسجيل الحضور اليومي (حاضر / غائب / متأخر) · إدخال الدرجات لكل مكون (أعمال السنة 20، النصفي 30، النهائي 50) |
| **الطالب** | عرض النتائج المعتمدة مع المجموع والتقدير وحالة النجاح · عرض سجل الحضور · تقديم تظلم ومتابعة حالته |
| **ولي الأمر** | عرض نتائج وحضور أبنائه المرتبطين بحسابه |

يدخل كل مستخدم من شاشة دخول واحدة، ويفتح النظام لوحة التحكم المناسبة لصلاحيته.

### التصميم كائني التوجه (OOP)

| المفهوم | مكان تطبيقه |
|---|---|
| **التغليف (Encapsulation)** | كل حقول الكلاسات `private` مع دوال getters و setters |
| **الوراثة (Inheritance)** | `Administrator` و`Teacher` و`Student` و`Guardian` ترث من `User`، وكل الصفحات ترث من `BasePage`، وكل لوحات التحكم ترث من `BaseDashboard` |
| **الكلاسات المجردة (Abstract)** | `User` و`BasePage` و`BaseDashboard` |
| **الواجهات (Interfaces)** | `Validatable`، يطبقها `GradeRecord` و`GradeAppeal` |
| **إعادة التعريف وتعدد الأشكال** | `showDashboard()` في كل أنواع المستخدمين، و`buildPages()` و`onShow()` في الشاشات، و`UserDAO.login()` يرجع النوع المناسب من `User` |
| **Records** | `GradeRecord` و`AttendanceRecord` |
| **Enums** | `AttendanceStatus` و`AssessmentComponent` |
| **معالجة الاستثناءات** | الاستثناءات المخصصة `AuthenticationException` و`ValidationException`، و`try-with-resources` مع JDBC، والمعاملات مع `rollback()` عند الفشل |

### حساب النتائج
الكلاس `ResultCalculator` يجمع درجات الطالب المعتمدة حسب المادة ويطبق:
- **التقديرات:** ممتاز ≥ 85 · جيد جداً ≥ 75 · جيد ≥ 65 · مقبول ≥ 50 · ضعيف أقل من 50
- **قاعدة النجاح:** المجموع ≥ 50 **و** درجة النهائي لا تقل عن 40% من درجته

### قاعدة البيانات
قاعدة بيانات SQL Server باسم `SchoolControlDB`:

| الجدول | الوظيفة |
|---|---|
| `Users` | حسابات الدخول والصلاحيات |
| `Students` | بيانات الطلاب، مرتبطة بـ `Users` عن طريق `user_id` |
| `Subjects` | المواد الدراسية |
| `Grades` | درجة الطالب في كل مادة ومكون، مع حالة الاعتماد |
| `Attendance` | الحضور اليومي |
| `GradeAppeals` | تظلمات الطلاب وقرار الإدارة |
| `GuardianStudents` | ربط أولياء الأمور بأبنائهم |

### معمارية الطبقات الأربع (Sprint 3)
| الطبقة | الحزمة |
|---|---|
| 1. العرض (الشاشات) | `presentation` |
| 2. التطبيق (الخدمات والتقارير) | `application` |
| 3. المجال (منطق العمل) | `domain` |
| 4. الوصول للبيانات | `dataaccess` |

أنماط التصميم: **Singleton** في `DatabaseConnection`، و**Factory Method** في `UserFactory`، و**Strategy** في واجهة `Report`، و**Template Method** في `AbstractReport`.

لوحة التحكم تعرض الإحصائيات ورسماً بيانياً، وشاشة التقارير فيها 4 تقارير قابلة للطباعة والتصدير إلى Excel. التقرير الكامل في `docs/S3_262605.pdf`.

### طريقة التشغيل
**المتطلبات:** JDK 21، و SQL Server (Express)، وتعريف JDBC الخاص بـ SQL Server (`mssql-jdbc`)، وبيئة Eclipse.

1. افتح الملف `database/SchoolControlDB.sql` في SQL Server Management Studio ونفّذه، ثم (اختياري) `database/SampleData.sql` لبيانات تجريبية.
2. تأكد من اسم السيرفر واسم المستخدم وكلمة المرور في `DatabaseConnection.java`.
3. افتح المشروع في Eclipse وأضف ملف `mssql-jdbc` إلى الـ Build Path.
4. شغّل الكلاس `control.school.com.Main`.

### الحسابات التجريبية

| الصلاحية | اسم المستخدم | كلمة المرور |
|---|---|---|
| مدير | `admin` | `admin123` |
| معلم | `teacher1` | `teach123` |
| طالب | `student1` | `stud123` |
| ولي أمر | `guardian1` | `guard123` |


</div>
