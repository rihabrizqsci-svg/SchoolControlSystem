package control.school.com.ui.admin;

import control.school.com.model.user.User;
import control.school.com.ui.common.AbsenceReportPage;
import control.school.com.ui.common.BaseDashboard;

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
        addPage("السنوات والفصول", "calendar", new AcademicYearsPage());
        addPage("توزيع الدرجات", "scheme", new GradeSchemePage());
        addPage("الطلاب وأولياء الأمور", "students", new StudentsPage());
        addPage("المعلمون والمواد", "teacher", new TeachersPage());
        addPage("المستخدمون والصلاحيات", "user", new UsersPage());
        addPage("اعتماد الدرجات", "approve", new ApproveGradesPage());
        addPage("تظلمات الدرجات", "appeal", new AppealsAdminPage());
        addPage("شهادات الطلاب", "certificate", new CertificatesPage());
        addPage("تقرير الغياب", "absence", new AbsenceReportPage(user));
        addPage("التقارير", "reports", new ReportsPage());
        addPage("سجل العمليات", "history", new AuditLogPage());
    }
}
