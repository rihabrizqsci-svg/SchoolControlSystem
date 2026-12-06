package control.school.com.presentation;

import control.school.com.application.*;
import control.school.com.domain.*;



/**
 * لوحة تحكم الطالب
 */
public class StudentDashboard extends BaseDashboard {

    public StudentDashboard(Student student) {
        super(student, "طالب - " + student.getStudentId());
    }

    // OOP: Overriding — كل لوحة تحكم تعرّف صفحاتها الخاصة
    @Override
    protected void buildPages() {
        Student student = (Student) user;
        String id = student.getStudentId();

        addPage("نتائجي", "results", new BasePage("نتائجي", "الدرجات المعتمدة في كل مادة - الصف: " + student.getGradeLevel()) {
            private final ResultsPanel panel = new ResultsPanel();
            {
                body.add(panel);
            }

            @Override
            public void onShow() {
                try {
                    panel.load(id);
                } catch (ServiceException e) {
                    showError(e);
                }
            }
        });

        addPage("سجل الحضور", "attendance", new BasePage("سجل الحضور", "أيام الحضور والغياب والتأخير") {
            private final AttendanceViewPanel panel = new AttendanceViewPanel();
            {
                body.add(panel);
            }

            @Override
            public void onShow() {
                try {
                    panel.load(id);
                } catch (ServiceException e) {
                    showError(e);
                }
            }
        });

        addPage("تقديم تظلم", "appeal", new StudentAppealPage(id));
    }
}
