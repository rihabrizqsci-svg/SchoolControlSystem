package control.school.com.model.user;

/**
 * الكلاس المجرد (Abstract) لكل مستخدمي النظام.
 * <p>يطبق التغليف (حقول private مع getters و setters)، ويعرّف الدالة المجردة
 * {@link #showDashboard()} التي يعيد تعريفها كل نوع مستخدم (Polymorphism).</p>
 */
// OOP: Abstraction — كلاس مجرد لا يمكن إنشاء كائن منه مباشرة، ترث منه Administrator و Teacher و Student و Guardian
public abstract class User {

    // OOP: Encapsulation — الحقول private ولا يُوصل لها إلا عبر getters و setters
    private String username;
    private String password;
    private String role;

    public User(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    // OOP: Abstract method — بدون جسم، وكل كلاس فرعي يعيد تعريفها (Overriding / Polymorphism)
    public abstract void showDashboard();
}
