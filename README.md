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

**Developed by:** Eng. Rehab Alnuwaisri &nbsp;·&nbsp; **Supervised by:** Dr. Rabie Al-Alwani<br>
**تصميم وتطوير:** م. رحاب النويصري &nbsp;·&nbsp; **تحت إشراف:** د. ربيع العلواني

**[English](#english) · [العربية](#arabic)**

<img src="docs/screenshots/dashboard.png" alt="Administrator dashboard" width="850">

</div>

---

<a id="english"></a>

## 📌 About

**School Control System** helps a school's control office run the whole examination cycle from one place: students and guardians, daily attendance, entering marks, approving grades, calculating results and handling grade appeals.

It was built with **Java (Swing)** and **SQL Server** as the course project for **PGCS653 – Advanced Object-Oriented Programming**, Department of Computer Science, **Omar Al-Mukhtar University**, Fall 2026.

## 🖼️ Screenshots · صور من النظام

| | |
|:---:|:---:|
| <img src="docs/screenshots/login.png" alt="Login" width="420"><br>**Login** · تسجيل الدخول | <img src="docs/screenshots/dashboard.png" alt="Administrator dashboard" width="420"><br>**Administrator dashboard** · لوحة تحكم المدير |
| <img src="docs/screenshots/academic-years.png" alt="Academic years & terms" width="420"><br>**Academic years & terms** · السنوات الدراسية والفصول | <img src="docs/screenshots/grade-scheme.png" alt="Grade distribution per term" width="420"><br>**Grade distribution per term** · توزيع الدرجات لكل فصل |
| <img src="docs/screenshots/enter-grades.png" alt="Teacher: entering marks" width="420"><br>**Teacher: entering marks** · المعلم: رصد الدرجات | <img src="docs/screenshots/attendance.png" alt="Teacher: daily attendance" width="420"><br>**Teacher: daily attendance** · المعلم: تسجيل الحضور |
| <img src="docs/screenshots/certificates.png" alt="Student certificates" width="420"><br>**Student certificates** · شهادات الطلاب | <img src="docs/screenshots/absence-report.png" alt="Absence report" width="420"><br>**Absence report** · تقرير الغياب |
| <img src="docs/screenshots/guardian.png" alt="Guardian: following their children" width="420"><br>**Guardian: following their children** · ولي الأمر: متابعة الأبناء | <img src="docs/screenshots/audit-log.png" alt="Audit log" width="420"><br>**Audit log** · سجل العمليات |

## ✨ Features

| Role | What they can do |
|---|---|
| 👨‍💼 **Administrator** | **Academic years with first and second terms, and the current term** · **Grade distribution per term: the administrator defines the grade components (coursework, midterm, final, quizzes…) and the mark of each, totalling 100** · Live dashboard (students, teachers, subjects, pending grades, open appeals, attendance rate, charts) · Manage students and link them to guardians · **Add teachers and assign each one their own subject** · Manage user accounts, reset passwords and **link each guardian to their own children** · Approve entered grades · Decide on grade appeals · **Student certificates: preview, print (one student or a whole class) and export to Excel** · Printable reports with export to Excel · **Import students from Excel** (downloadable template, row-by-row validation before import) · **Annual final certificate** combining both terms · **Absence report** · **Audit log** of every important action · One-click database backup |
| 👩‍🏫 **Teacher** | Enter marks **only for their own subject** for each grade component of the current term (as defined by the administrator) · Record daily attendance (present / absent / late, with editing of saved days) · **Absence report with a direct message to the guardian** · **Send messages to guardians and read their replies** |
| 🎒 **Student** | View approved results with totals, grade bands and pass / fail · **Print their term certificate or annual final certificate, or save it as Excel** · View attendance history · Submit a grade appeal and follow its status |
| 👪 **Guardian** | **Follow all of their children** in one table, then open each child's results and attendance · **Message their children's teachers and reply to them** |

Every user signs in through **one login screen** by **choosing their username from a list**, and the system opens the dashboard that matches the account's role. Every user can **change their password** from the top bar. Passwords are stored **hashed** (salted SHA-256), and existing plain-text passwords are upgraded automatically at the next sign-in.

## 🧱 Object-Oriented Design

| Concept | Where it is applied |
|---|---|
| **Encapsulation** | All model classes keep their fields `private` and expose getters / setters |
| **Inheritance** | Multilevel: `Person` ← `User` ← `Administrator`, `Teacher`, `Student`, `Guardian`; screens extend `BasePage`; dashboards extend `BaseDashboard` |
| **Abstract classes** | `Person`, `User` (`showDashboard()`), `BasePage`, `BaseDashboard` (`buildPages()`) |
| **Interfaces** | DAO interfaces (`UserDAO`, `StudentDAO`, `SubjectDAO`, `MessageDAO`…) implemented in `dao.impl` · `Validatable` (`GradeRecord`, `GradeAppeal`, `Message`) · `Communicable` (`Teacher`, `Guardian`) · `Report` · `Refreshable` (`BasePage`) · `Exporter` (`CertificateExcelExporter`) · `CertificateData` (`Certificate`, `AnnualCertificate`) · Java's `Printable` (`CertificatePrinter`) |
| **Polymorphism** | `showDashboard()` in every user type; `UserFactory` returns the right `User` subtype; services work with DAO interfaces returned by `DAOFactory` |
| **Records & Enums** | `GradeRecord`, `AttendanceRecord`, `AuditEntry`, `AbsenceRow`, `ImportRow` · `AttendanceStatus`, `AssessmentComponent`, `CertificateType` (each constant builds its own certificate kind) |
| **Exception handling** | `try / catch` around every database call and user action, custom `AuthenticationException` and `ValidationException`, `try-with-resources` for JDBC, transactions with `rollback()`, and a global handler in `Main` that shows any unexpected error in a message |

## 📊 Result calculation
`ResultCalculator` groups a student's approved marks by subject and applies:
- **Grade bands:** Excellent ≥ 85 · Very Good ≥ 75 · Good ≥ 65 · Pass ≥ 50 · Weak < 50
- **Success rule:** total ≥ 50 **and** the component marked as the final exam ≥ 40% of its maximum
- **Grade distribution:** set per term by the administrator (default: coursework 20 · midterm 30 · final 50)

## 📐 Class diagrams

<img src="docs/diagrams/uml_overview.svg" alt="Layered architecture" width="850">

| Diagram | What it shows |
|---|---|
| ⭐ [**Class diagram – domain model**](docs/diagrams/uml_class_diagram.svg) ([PDF](docs/diagrams/uml_class_diagram.pdf)) | All model classes with attributes, methods and relationships: inheritance, realization, association with multiplicity, composition, dependency |
| ⭐ [**Complete class diagram**](docs/diagrams/uml_complete.svg) ([PDF](docs/diagrams/uml_complete.pdf)) | Every class of the program (all four layers) and the relationships between them |
| ✏️ [Editable draw.io file](docs/diagrams/SchoolControlSystem.drawio) | The same diagrams (domain model, architecture, complete) as an editable [draw.io](https://app.diagrams.net) file |
| [Architecture overview](docs/diagrams/uml_overview.svg) | The four layers and how the packages depend on each other |
| [Model 1 – users](docs/diagrams/uml_model_users.svg) | `User` hierarchy, interfaces, exceptions, enumerations, messages |
| [Model 2 – academic](docs/diagrams/uml_model_academic.svg) | Terms, grade distribution, grades, results, certificates |
| [Data access (DAO)](docs/diagrams/uml_dao.svg) | DAO interfaces, `DAOFactory`, `DatabaseConnection` and the SQL Server implementations |
| [Services](docs/diagrams/uml_services.svg) | Use-case services, reports (Template Method), Excel and password hashing |
| [UI 1 – shared](docs/diagrams/uml_ui_common.svg) | Login, base pages and dashboards, messages, certificates |
| [UI 2 – users](docs/diagrams/uml_ui_users.svg) | Screens of the administrator, teacher, student and guardian |

## 🗂️ Project structure

```
src/control/school/com
├── Main.java          entry point
├── model/             user · academic · message · enums · exception · interfaces · report
├── dao/               DAO interfaces, DAOFactory, database connection
│   └── impl/          SQL Server implementations of the DAO interfaces
├── service/           services (login, users, students, academic years, grade distribution, grades,
│   │                  attendance, certificates, appeals, messages, audit log, backup, Excel import)
│   ├── report/        reports
│   ├── export/        Excel (.xlsx) reading and writing, no external library
│   └── security/      password hashing
└── ui/                Swing screens by user: admin · teacher · student · guardian · message · certificate · common
database/              SchoolControlDB.sql (schema) · SampleData.sql (demo data)
lib/                   Microsoft JDBC driver for SQL Server
docs/                  UML class diagrams (diagrams/), screenshots, JavaDoc
```

## 🗄️ Database
SQL Server database `SchoolControlDB`:

| Table | Purpose |
|---|---|
| `Users` | Login accounts and roles |
| `Students` | Student records, linked to `Users` |
| `Subjects` | Subjects, each assigned to one teacher (`teacher_username`) |
| `Grades` | Mark per student, subject, component and term, with approval status |
| `Attendance` | Daily attendance |
| `GradeAppeals` | Student appeals and the administrator's decision |
| `GuardianStudents` | Links guardians to their children (one guardian can have several children) |
| `Messages` | Messages and replies between teachers and guardians |
| `AcademicYears` / `SchoolTerms` | Academic years, their first and second terms, and the current term (grades and attendance are stored per term) |
| `AuditLog` | Audit log: who did what and when |
| `GradeComponents` | Grade distribution of each term: component name, maximum mark, final-exam flag, order |

## 🚀 Getting started

**Requirements:** JDK 21+ · SQL Server (Express) on port **1433** with SQL authentication (`sa`)

1. **Create the database:** open `database/SchoolControlDB.sql` in SQL Server Management Studio and execute it, then `database/SampleData.sql` for demo data.
2. **Check the connection** (server, user, password) in `src/control/school/com/dao/DatabaseConnection.java`.
3. **Run it:**
   - **From Eclipse:** *File → Import → Existing Projects into Workspace*, select the project, then run `control.school.com.Main`. The JDBC driver is already included in `lib/`.
   - **Without Eclipse:** download `SchoolControlSystem.jar` from **[Releases](../../releases)** and run `java -jar SchoolControlSystem.jar`.

### 🔑 Demo accounts

| Role | Username | Password |
|---|---|---|
| Administrator | `admin` | `admin123` |
| Teacher (Mathematics) | `teacher1` | `teach123` |
| Teacher (Physics) | `teacher2` | `teach123` |
| Student | `student1` | `stud123` |
| Guardian (3 children) | `guardian1` | `guard123` |

## 🗓️ Development timeline

| Date | Stage |
|---|---|
| 8 Nov 2026 | User classes and the OOP structure (inheritance, abstract classes), database connection |
| 15 Nov 2026 | Swing screens connected to SQL Server, bilingual README |
| 6 Dec 2026 | SQL Server JDBC driver, screenshots, MIT license, first release (v1.0.0) |
| 11 Dec 2026 | Packages reorganised (model / dao / service / ui) with interfaces · academic years and terms · grade distribution per term · certificates (term and annual) · password hashing · audit log · Excel import · absence report · teacher ↔ guardian messaging |

## 👩‍💻 Author

**Eng. Rehab Alnuwaisri** — Postgraduate student, Department of Computer Science, Omar Al-Mukhtar University
GitHub: [@rihabrizqsci-svg](https://github.com/rihabrizqsci-svg)

**Supervised by:** Dr. Rabie Al-Alwani — course PGCS653 Advanced Object-Oriented Programming

⭐ If you find this project useful, please give it a star!

## 🎨 Credits
Icons: [Font Awesome Free](https://fontawesome.com) — licensed under CC BY 4.0.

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
| 👨‍💼 **المدير** | **السنوات الدراسية بالفصل الأول والثاني وتحديد الفصل الحالي** · **توزيع الدرجات لكل فصل: المدير يحدد مكونات الدرجة (أعمال، نصفي، نهائي، اختبارات قصيرة...) ودرجة كل مكون ومجموعها 100** · لوحة تحكم بالإحصائيات والرسوم البيانية · إدارة الطلاب وربطهم بأولياء الأمور · **إضافة المعلمين وإسناد مادة خاصة لكل معلم** · إدارة الحسابات وإعادة تعيين كلمات المرور · اعتماد الدرجات · البت في التظلمات · **شهادات الطلاب: معاينة وطباعة (لطالب أو لصف كامل) وتصدير إلى Excel** · تقارير قابلة للطباعة والتصدير إلى Excel · **استيراد الطلاب من Excel** (نموذج جاهز للتنزيل وفحص كل سطر قبل الاستيراد) · **الشهادة النهائية للعام** بجمع الفصلين · **تقرير الغياب** · **سجل العمليات** لكل العمليات المهمة · نسخة احتياطية لقاعدة البيانات بضغطة زر |
| 👩‍🏫 **المعلم** | رصد درجات **مادته فقط** لكل مكون من مكونات الفصل الحالي (كما حددها المدير) · تسجيل الحضور اليومي (حاضر / غائب / متأخر مع تعديل الأيام المسجلة) · **تقرير الغياب مع مراسلة ولي الأمر مباشرة** · **مراسلة أولياء الأمور وقراءة ردودهم** |
| 🎒 **الطالب** | عرض النتائج المعتمدة مع المجموع والتقدير وحالة النجاح · **طباعة شهادة الفصل أو الشهادة النهائية للعام أو حفظها Excel** · عرض سجل الحضور · تقديم تظلم ومتابعة حالته |
| 👪 **ولي الأمر** | متابعة **كل أبنائه** في جدول واحد ثم عرض نتائج وحضور كل ابن · **مراسلة معلمي أبنائه والرد عليهم** |

يدخل كل مستخدم من **شاشة دخول واحدة** باختيار **اسمه من قائمة المستخدمين**، ويفتح النظام لوحة التحكم المناسبة لصلاحيته، ويستطيع أي مستخدم **تغيير كلمة المرور** من الشريط العلوي. وتُخزَّن كلمات المرور **مشفرة** (SHA-256 مع Salt)، وتُشفَّر كلمات المرور القديمة تلقائياً عند أول دخول.

## 🧱 التصميم كائني التوجه (OOP)

| المفهوم | مكان تطبيقه |
|---|---|
| **التغليف** | كل حقول الكلاسات `private` مع دوال getters و setters |
| **الوراثة** | وراثة متعددة المستويات: `Person` ← `User` ← `Administrator` و`Teacher` و`Student` و`Guardian`، والشاشات ترث من `BasePage`، ولوحات التحكم ترث من `BaseDashboard` |
| **الكلاسات المجردة** | `Person` و`User` و`BasePage` و`BaseDashboard` |
| **الواجهات** | واجهات DAO (`UserDAO` و`StudentDAO` و`SubjectDAO` و`MessageDAO`...) وتنفيذها في `dao.impl` · `Validatable` (`GradeRecord` و`GradeAppeal` و`Message`) · `Communicable` (`Teacher` و`Guardian`) · `Report` · `Refreshable` (`BasePage`) · `Exporter` (`CertificateExcelExporter`) · `CertificateData` (`Certificate` و`AnnualCertificate`) · `Printable` من جافا (`CertificatePrinter`) |
| **تعدد الأشكال** | `showDashboard()` في كل أنواع المستخدمين، و`UserFactory` يرجع النوع المناسب من `User`، والخدمات تتعامل مع واجهات DAO من `DAOFactory` |
| **Records و Enums** | `GradeRecord` و`AttendanceRecord` و`AuditEntry` و`AbsenceRow` و`ImportRow` · `AttendanceStatus` و`AssessmentComponent` و`CertificateType` (كل قيمة تبني نوع شهادتها) |
| **معالجة الاستثناءات** | `try / catch` حول كل عملية على قاعدة البيانات وكل إجراء من المستخدم، واستثناءات مخصصة `AuthenticationException` و`ValidationException`، و`try-with-resources` مع JDBC، والمعاملات مع `rollback()`، ومعالج عام في `Main` يعرض أي خطأ غير متوقع في رسالة |

## 📐 مخططات الكلاسات (UML)

| المخطط | المحتوى |
|---|---|
| ⭐ [**مخطط الكلاسات – نموذج النظام**](docs/diagrams/uml_class_diagram.svg) ([PDF](docs/diagrams/uml_class_diagram.pdf)) | كل كلاسات النموذج بخصائصها ودوالها وعلاقاتها: الوراثة، والتطبيق، والارتباط مع التعددية، والتركيب، والاعتماد |
| ⭐ [**مخطط الكلاسات الكامل**](docs/diagrams/uml_complete.svg) ([PDF](docs/diagrams/uml_complete.pdf)) | كل كلاسات البرنامج في الطبقات الأربع والعلاقات بينها |
| ✏️ [ملف draw.io قابل للتعديل](docs/diagrams/SchoolControlSystem.drawio) | نفس المخططات (نموذج النظام، الطبقات، المخطط الكامل) في ملف [draw.io](https://app.diagrams.net) يمكن تعديله |
| [نظرة عامة على الطبقات](docs/diagrams/uml_overview.svg) | الطبقات الأربع وعلاقة الحزم ببعضها |
| [النموذج 1 – المستخدمون](docs/diagrams/uml_model_users.svg) | وراثة `User`، والواجهات، والاستثناءات، والتعدادات، والرسائل |
| [النموذج 2 – الأكاديمي](docs/diagrams/uml_model_academic.svg) | الفصول، وتوزيع الدرجات، والدرجات، والنتائج، والشهادات |
| [الوصول للبيانات (DAO)](docs/diagrams/uml_dao.svg) | واجهات DAO و`DAOFactory` و`DatabaseConnection` وتنفيذها على SQL Server |
| [الخدمات](docs/diagrams/uml_services.svg) | خدمات حالات الاستخدام، والتقارير (Template Method)، وExcel، وتشفير كلمات المرور |
| [الشاشات 1 – المشتركة](docs/diagrams/uml_ui_common.svg) | الدخول، والصفحات الأساسية، والرسائل، والشهادات |
| [الشاشات 2 – المستخدمون](docs/diagrams/uml_ui_users.svg) | شاشات المدير والمعلم والطالب وولي الأمر |

## 📊 حساب النتائج
- **التقديرات:** ممتاز ≥ 85 · جيد جداً ≥ 75 · جيد ≥ 65 · مقبول ≥ 50 · ضعيف أقل من 50
- **قاعدة النجاح:** المجموع ≥ 50 **و** درجة المكون المحدد كامتحان نهائي لا تقل عن 40% من درجته
- **توزيع الدرجات:** يحدده المدير لكل فصل (الافتراضي: أعمال السنة 20 · النصفي 30 · النهائي 50)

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
| معلم (الرياضيات) | `teacher1` | `teach123` |
| معلم (الفيزياء) | `teacher2` | `teach123` |
| طالب | `student1` | `stud123` |
| ولي أمر (3 أبناء) | `guardian1` | `guard123` |

## 🗓️ مراحل تطوير المشروع

| التاريخ | المرحلة |
|---|---|
| 8 نوفمبر 2026 | كلاسات المستخدمين وهيكل البرمجة كائنية التوجه (الوراثة والكلاسات المجردة)، والاتصال بقاعدة البيانات |
| 15 نوفمبر 2026 | شاشات Swing وربطها بقاعدة بيانات SQL Server، وملف README بلغتين |
| 6 ديسمبر 2026 | مكتبة الاتصال بـ SQL Server، وصور الشاشات، والترخيص، والإصدار الأول (v1.0.0) |
| 11 ديسمبر 2026 | تنظيم الكلاسات في حزم (model / dao / service / ui) مع الواجهات · السنوات الدراسية والفصول · توزيع الدرجات لكل فصل · الشهادات (الفصل ونهاية العام) · تشفير كلمات المرور · سجل العمليات · الاستيراد من Excel · تقرير الغياب · المراسلة بين المعلم وولي الأمر |

## 👩‍💻 تصميم وتطوير

**م. رحاب النويصري** — طالبة دراسات عليا، قسم علوم الحاسوب، جامعة عمر المختار

**تحت إشراف:** د. ربيع العلواني — مقرر PGCS653 البرمجة كائنية التوجه المتقدمة

⭐ إذا أعجبك المشروع لا تنسَ وضع نجمة!

</div>
