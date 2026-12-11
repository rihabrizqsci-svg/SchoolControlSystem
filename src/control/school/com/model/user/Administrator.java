package control.school.com.model.user;

/**
 * مدير النظام (موظف الكنترول): يرث من {@link User} ويعيد تعريف {@link #showDashboard()}.
 */
// OOP: Inheritance — Administrator يرث من الكلاس المجرد User
public class Administrator extends User {
    private int adminLevel;

    public Administrator(String username, String password, int adminLevel) {
        super(username, password, "Administrator");
        this.adminLevel = adminLevel;
    }

    public int getAdminLevel() {
        return adminLevel;
    }

    public void setAdminLevel(int adminLevel) {
        this.adminLevel = adminLevel;
    }

    // OOP: Overriding (Polymorphism) — إعادة تعريف الدالة المجردة من User
    @Override
    public void showDashboard() {
        System.out.println("Welcome Admin: " + getUsername() + " | Level: " + adminLevel);
    }
}