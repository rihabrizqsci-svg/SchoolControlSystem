package control.school.com.model.user;

/**
 * الكلاس المجرد (Abstract) لكل مستخدمي النظام.
 * <p>يطبق التغليف (حقول private مع getters و setters)، ويعرّف الدالة المجردة
 * {@link #showDashboard()} التي يعيد تعريفها كل نوع مستخدم (Polymorphism).</p>
 */
// OOP: Abstraction — كلاس مجرد لا يمكن إنشاء كائن منه مباشرة، ترث منه Administrator و Teacher و Student و Guardian
// OOP: Inheritance — User يرث من Person (وراثة متعددة المستويات: Person ← User ← Student)
public abstract class User extends Person {

    // OOP: Encapsulation — الحقول private ولا يُوصل لها إلا عبر getters و setters
    private String username;
    private String password;
    private String role;

    public User(String username, String password, String role) {
        super(0, null, null); // الاسم الكامل والبريد يُضافان لاحقاً عبر setFullName / setEmail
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

    /** @return الاسم الكامل (من Person)، أو اسم المستخدم إذا لم يُسجل الاسم */
    public String getFullName() {
        String name = getName();
        return name == null || name.isBlank() ? username : name;
    }

    /** يحفظ الاسم الكامل في حقل name الموروث من Person. */
    public void setFullName(String fullName) {
        setName(fullName);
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
