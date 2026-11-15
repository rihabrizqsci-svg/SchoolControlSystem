package control.school.com;

// ولي الأمر: يرث من User (Inheritance) ويعيد تعريف showDashboard (Polymorphism)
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

    @Override
    public void showDashboard() {
        System.out.println("Welcome Guardian: " + getUsername() + " | " + fullName);
    }
}
