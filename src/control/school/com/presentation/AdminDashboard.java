package control.school.com.presentation;

import control.school.com.application.*;
import control.school.com.domain.*;


/**
 * لوحة تحكم المدير (موظف الكنترول)
 */
public class AdminDashboard extends BaseDashboard {

    public AdminDashboard(User user) {
        super(user, "مدير النظام");
    }

    // OOP: Overriding — كل لوحة تحكم تعرّف صفحاتها الخاصة
    @Override
    protected void buildPages() {
        addPage("لوحة التحكم", "dashboard", new AdminHomePage());
        addPage("الطلاب وأولياء الأمور", "students", new StudentsPage());
        addPage("المستخدمون والصلاحيات", "user", new UsersPage());
        addPage("اعتماد الدرجات", "approve", new ApproveGradesPage());
        addPage("تظلمات الدرجات", "appeal", new AppealsAdminPage());
        addPage("التقارير", "reports", new ReportsPage());
    }
}
