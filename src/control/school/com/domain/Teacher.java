package control.school.com.domain;

/**
 * المعلم: يرث من {@link User} ويضيف القسم.
 */
// OOP: Inheritance — Teacher يرث من الكلاس المجرد User
public class Teacher extends User {
    private String department;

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

    // OOP: Overriding (Polymorphism) — إعادة تعريف الدالة المجردة من User
    @Override
    public void showDashboard() {
        System.out.println("Welcome Teacher: " + getUsername() + " | Dept: " + department);
    }
}