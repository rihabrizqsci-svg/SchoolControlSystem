package control.school.com.application;

import control.school.com.dataaccess.*;
import control.school.com.domain.*;

import java.util.List;

/**
 * خدمة لوحة التحكم: تجمع الإحصائيات من كل الجداول في كائن {@link DashboardStats}.
 */
public class DashboardService extends BaseService {

    private final StudentDAO studentDAO = new StudentDAO();
    private final UserDAO userDAO = new UserDAO();
    private final GradeDAO gradeDAO = new GradeDAO();
    private final AppealDAO appealDAO = new AppealDAO();
    private final AttendanceDAO attendanceDAO = new AttendanceDAO();

    /** @return إحصائيات النظام الحالية */
    public DashboardStats getStats() throws ServiceException {
        return execute(() -> {
            int teachers = 0;
            for (UserAccount u : userDAO.findAll()) {
                if (u.role() == Role.TEACHER) teachers++;
            }

            // نسبة الحضور: (حاضر + متأخر) ÷ كل السجلات
            List<AttendanceRecord> attendance = attendanceDAO.findAll();
            int present = 0;
            for (AttendanceRecord r : attendance) {
                if (r.status() != AttendanceStatus.ABSENT) present++;
            }
            double attendanceRate = attendance.isEmpty() ? 0 : present * 100.0 / attendance.size();

            // نسبة النجاح: المواد المكتملة الناجحة ÷ كل المواد المكتملة (لكل الطلاب)
            int complete = 0, passed = 0;
            for (List<SubjectResult> results : ResultCalculator.calculateByStudent(gradeDAO.findAllApproved()).values()) {
                for (SubjectResult r : results) {
                    if (r.isComplete()) {
                        complete++;
                        if (r.isPassed()) passed++;
                    }
                }
            }
            double passRate = complete == 0 ? 0 : passed * 100.0 / complete;

            return new DashboardStats(studentDAO.count(), teachers, gradeDAO.countSubjects(),
                    gradeDAO.countPending(), appealDAO.countOpen(), attendanceRate, passRate,
                    studentDAO.countPerClass());
        });
    }
}
