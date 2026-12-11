package control.school.com.model.user;

/**
 * كلاس عام يمثل شخصاً (رقم، اسم، بريد) مع تطبيق مبدأ التغليف.
 */
public class Person {
    // مبدأ التغليف (Encapsulation)
    private int id;
    private String name;
    private String email;

    // المُشيد (Constructor)
    public Person(int id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    // دوال الـ Getters والـ Setters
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
}