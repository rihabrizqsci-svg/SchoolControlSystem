package control.school.com.presentation;

import control.school.com.application.*;
import control.school.com.domain.*;


/**
 * لوحة تحكم المعلم
 */
public class TeacherDashboard extends BaseDashboard {

    public TeacherDashboard(User user) {
        super(user, "معلم");
    }

    // OOP: Overriding — كل لوحة تحكم تعرّف صفحاتها الخاصة
    @Override
    protected void buildPages() {
        addPage("تسجيل الحضور", "attendance", new AttendancePage(user.getUsername()));
        addPage("إدخال الدرجات", "grades", new EnterGradesPage(user.getUsername()));
    }
}
