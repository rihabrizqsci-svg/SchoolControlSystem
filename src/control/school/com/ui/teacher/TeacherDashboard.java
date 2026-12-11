package control.school.com.ui.teacher;

import control.school.com.model.interfaces.Communicable;
import control.school.com.model.user.Teacher;
import control.school.com.ui.common.AbsenceReportPage;
import control.school.com.ui.common.BaseDashboard;
import control.school.com.ui.message.MessagesPage;

/**
 * لوحة تحكم المعلم: الحضور، ورصد درجات مادته فقط، ومراسلة أولياء الأمور.
 */
public class TeacherDashboard extends BaseDashboard {

    public TeacherDashboard(Teacher teacher) {
        super(teacher, "معلم" + (teacher.getSubjects().isEmpty() ? "" : " - " + String.join("، ", teacher.getSubjects())));
    }

    // OOP: Overriding — كل لوحة تحكم تعرّف صفحاتها الخاصة
    @Override
    protected void buildPages() {
        Teacher teacher = (Teacher) user;
        addPage("إدخال الدرجات", "grades", new EnterGradesPage(teacher));
        addPage("تسجيل الحضور", "attendance", new AttendancePage(teacher.getUsername()));
        addPage("تقرير الغياب", "absence", new AbsenceReportPage(teacher));
        // OOP: Interface — صفحة الرسائل تظهر لأن Teacher يطبق Communicable
        if (user instanceof Communicable) {
            addPage("الرسائل", "message", new MessagesPage(user));
        }
    }
}
