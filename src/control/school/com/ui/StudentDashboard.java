package control.school.com.ui;

import control.school.com.Student;

import java.sql.SQLException;

// لوحة تحكم الطالب
public class StudentDashboard extends BaseDashboard {

    public StudentDashboard(Student student) {
        super(student, "طالب - " + student.getStudentId());
    }

    @Override
    protected void buildPages() {
        Student student = (Student) user;
        String id = student.getStudentId();

        addPage("نتائجي", new BasePage("نتائجي", "الدرجات المعتمدة في كل مادة - الصف: " + student.getGradeLevel()) {
            private final ResultsPanel panel = new ResultsPanel();
            {
                body.add(panel);
            }

            @Override
            public void onShow() {
                try {
                    panel.load(id);
                } catch (SQLException e) {
                    dbError(e);
                }
            }
        });

        addPage("سجل الحضور", new BasePage("سجل الحضور", "أيام الحضور والغياب والتأخير") {
            private final AttendanceViewPanel panel = new AttendanceViewPanel();
            {
                body.add(panel);
            }

            @Override
            public void onShow() {
                try {
                    panel.load(id);
                } catch (SQLException e) {
                    dbError(e);
                }
            }
        });

        addPage("تقديم تظلم", new StudentAppealPage(id));
    }
}
