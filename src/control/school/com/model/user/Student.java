package control.school.com.model.user;

import control.school.com.Main;

/**
 * الطالب: يرث من {@link User} ويضيف رقم القيد والصف والتخصص والاسم الكامل.
 */
// OOP: Inheritance — Student يرث من الكلاس المجرد User
public class Student extends User {
    private String studentId;
    private String gradeLevel;
    private String major;
    private String fullName; // الاسم الكامل (عمود full_name في جدول Students)

    public String getFullName() {
        return fullName == null || fullName.isBlank() ? getUsername() : fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    // المُشيد الأول: يقبل 5 قيم (مخصص للواجهة الرسومية والشاشات)
    // OOP: Overloading (Constructor) — مُشيدان بنفس الاسم وعدد معاملات مختلف (5 هنا، و 3 في الأسفل)
    public Student(String username, String password, String studentId, String gradeLevel, String major) {
        super(username, password, "Student");
        this.studentId = studentId;
        this.gradeLevel = gradeLevel;
        this.major = major;
    }

    // المُشيد الثاني: يقبل 3 قيم (مخصص لكلاس الـ Main الذي كتبته)
    // OOP: Overloading (Constructor) — المُشيد الثاني بثلاث معاملات
    public Student(String username, String password, String studentId) {
        super(username, password, "Student");
        this.studentId = studentId;
        this.gradeLevel = "غير محدد";
        this.major = "غير محدد";
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getGradeLevel() {
        return gradeLevel;
    }

    public void setGradeLevel(String gradeLevel) {
        this.gradeLevel = gradeLevel;
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = major;
    }

    // OOP: Overriding (Polymorphism)
    @Override
    public void showDashboard() {
        System.out.println("Welcome Student Dashboard: " + getUsername() + " | Student ID: " + studentId);
    }
}