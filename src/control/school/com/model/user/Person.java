package control.school.com.model.user;

/**
 * الشخص: أعلى كلاس في سلسلة وراثة المستخدمين، ويحمل البيانات المشتركة لأي شخص (رقم، اسم، بريد).
 * <pre>
 * Person  ←  User  ←  Student / Teacher / Guardian / Administrator
 * </pre>
 * <p>كل مستخدم في النظام هو في الأصل شخص، فيرث منه هذه البيانات بدل تكرارها في كل كلاس.</p>
 */
// OOP: Abstraction — كلاس مجرد: لا يوجد "شخص" عام في النظام، بل مستخدمون من أنواع محددة
// OOP: Inheritance — المستوى الأول في الوراثة متعددة المستويات (Multilevel Inheritance)
public abstract class Person {

    // OOP: Encapsulation — الحقول private ولا يُوصل لها إلا عبر getters و setters
    private int id;
    private String name;
    private String email;

    // المُشيد (Constructor): تستدعيه الكلاسات الفرعية عبر super(...)
    protected Person(int id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // OOP: Overriding — إعادة تعريف toString من الكلاس Object
    @Override
    public String toString() {
        return name == null ? "" : name;
    }
}
