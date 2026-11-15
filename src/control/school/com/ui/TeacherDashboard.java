package control.school.com.ui;

import control.school.com.User;

// لوحة تحكم المعلم
public class TeacherDashboard extends BaseDashboard {

    public TeacherDashboard(User user) {
        super(user, "معلم");
    }

    @Override
    protected void buildPages() {
        addPage("تسجيل الحضور", new AttendancePage(user.getUsername()));
        addPage("إدخال الدرجات", new EnterGradesPage(user.getUsername()));
    }
}
