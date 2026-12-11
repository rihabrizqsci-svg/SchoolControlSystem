package control.school.com.model.user;

import control.school.com.model.enums.Role;
import control.school.com.model.interfaces.Communicable;

/**
 * ولي الأمر: يرث من {@link User}، ويمكن أن يكون له أكثر من ابن،
 * ويطبق الواجهة {@link Communicable} ليراسل المعلمين.
 */
// OOP: Inheritance — Guardian يرث من الكلاس المجرد User
// OOP: Interface — Guardian يطبق الواجهة Communicable
public class Guardian extends User implements Communicable {
    private String fullName;

    public Guardian(String username, String password, String fullName) {
        super(username, password, "Guardian");
        this.fullName = fullName;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    // OOP: Overriding — تنفيذ دالة الواجهة Communicable: ولي الأمر يراسل المعلمين
    @Override
    public Role getMessageRecipientRole() {
        return Role.TEACHER;
    }

    // OOP: Overriding (Polymorphism) — إعادة تعريف الدالة المجردة من User
    @Override
    public void showDashboard() {
        System.out.println("Welcome Guardian: " + getUsername() + " | " + fullName);
    }
}
