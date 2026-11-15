package control.school.com.ui;

import control.school.com.User;

// لوحة تحكم المدير (موظف الكنترول)
public class AdminDashboard extends BaseDashboard {

    public AdminDashboard(User user) {
        super(user, "مدير النظام");
    }

    @Override
    protected void buildPages() {
        addPage("الرئيسية", new AdminHomePage());
        addPage("الطلاب وأولياء الأمور", new StudentsPage());
        addPage("المستخدمون والصلاحيات", new UsersPage());
        addPage("اعتماد الدرجات", new ApproveGradesPage());
        addPage("تظلمات الدرجات", new AppealsAdminPage());
    }
}
