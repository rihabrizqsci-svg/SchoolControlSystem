package control.school.com.model.user;

import control.school.com.model.enums.Role;
import control.school.com.model.interfaces.Communicable;

import java.util.ArrayList;
import java.util.List;

/**
 * المعلم: يرث من {@link User}، وله مادة (أو مواد) خاصة به لا يرصد درجات غيرها،
 * ويطبق الواجهة {@link Communicable} ليراسل أولياء الأمور.
 */
// OOP: Inheritance — Teacher يرث من الكلاس المجرد User
// OOP: Interface — Teacher يطبق الواجهة Communicable
public class Teacher extends User implements Communicable {
    private String department;
    private String fullName;
    private List<String> subjects = new ArrayList<>(); // المواد المسندة لهذا المعلم

    public Teacher(String username, String password, String department) {
        super(username, password, "Teacher");
        this.department = department;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getFullName() {
        return fullName == null || fullName.isBlank() ? getUsername() : fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    /** @return نسخة من قائمة مواد المعلم (لا يمكن تعديل القائمة الأصلية من الخارج - Encapsulation) */
    public List<String> getSubjects() {
        return new ArrayList<>(subjects);
    }

    public void setSubjects(List<String> subjects) {
        this.subjects = subjects == null ? new ArrayList<>() : new ArrayList<>(subjects);
    }

    /** @return {@code true} إذا كانت المادة مسندة لهذا المعلم */
    public boolean teaches(String subject) {
        return subjects.contains(subject);
    }

    // OOP: Overriding — تنفيذ دالة الواجهة Communicable: المعلم يراسل أولياء الأمور
    @Override
    public Role getMessageRecipientRole() {
        return Role.GUARDIAN;
    }

    // OOP: Overriding (Polymorphism) — إعادة تعريف الدالة المجردة من User
    @Override
    public void showDashboard() {
        System.out.println("Welcome Teacher: " + getUsername() + " | Subjects: " + subjects);
    }
}
