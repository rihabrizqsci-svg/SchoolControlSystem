package control.school.com.domain;

/**
 * ولي الأمر: يرث من User (Inheritance) ويعيد تعريف showDashboard (Polymorphism)
 */
// OOP: Inheritance — Guardian يرث من الكلاس المجرد User
public class Guardian extends User {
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

    // OOP: Overriding (Polymorphism) — إعادة تعريف الدالة المجردة من User
    @Override
    public void showDashboard() {
        System.out.println("Welcome Guardian: " + getUsername() + " | " + fullName);
    }
}
