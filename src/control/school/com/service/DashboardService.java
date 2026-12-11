package control.school.com.service;

import control.school.com.dao.AppealDAO;
import control.school.com.dao.AttendanceDAO;
import control.school.com.dao.DAOFactory;
import control.school.com.dao.GradeDAO;
import control.school.com.dao.StudentDAO;
import control.school.com.dao.SubjectDAO;
import control.school.com.dao.UserDAO;
import control.school.com.model.academic.AttendanceRecord;
import control.school.com.model.academic.ResultCalculator;
import control.school.com.model.academic.SubjectResult;
import control.school.com.model.academic.Term;
import control.school.com.model.enums.AttendanceStatus;
import control.school.com.model.enums.Role;
import control.school.com.model.exception.ServiceException;
import control.school.com.model.report.DashboardStats;

import java.util.List;

/**
 * خدمة لوحة التحكم: تجمع الإحصائيات من كل الجداول في كائن {@link DashboardStats}.
 */
public class DashboardService extends BaseService {

    private final StudentDAO studentDAO = DAOFactory.getStudentDAO();
    private final UserDAO userDAO = DAOFactory.getUserDAO();
    private final GradeDAO gradeDAO = DAOFactory.getGradeDAO();
    private final SubjectDAO subjectDAO = DAOFactory.getSubjectDAO();
    private final AppealDAO appealDAO = DAOFactory.getAppealDAO();
    private final AttendanceDAO attendanceDAO = DAOFactory.getAttendanceDAO();

    /** @return إحصائيات النظام الحالية */
    public DashboardStats getStats() throws ServiceException {
        Term term = new AcademicService().getCurrentTerm();
        Integer termId = term == null ? null : term.id();
        return execute(() -> {
            int teachers = userDAO.findByRole(Role.TEACHER).size();

            // نسبة الحضور: (حاضر + متأخر) ÷ كل السجلات
            List<AttendanceRecord> attendance = attendanceDAO.findAll(termId);
            int present = 0;
            for (AttendanceRecord r : attendance) {
                if (r.status() != AttendanceStatus.ABSENT) present++;
            }
            double attendanceRate = attendance.isEmpty() ? 0 : present * 100.0 / attendance.size();

            // نسبة النجاح: المواد المكتملة الناجحة ÷ كل المواد المكتملة (لكل الطلاب)
            int complete = 0, passed = 0;
            for (List<SubjectResult> results : ResultCalculator.calculateByStudent(gradeDAO.findAllApproved(termId), DAOFactory.getGradeSchemeDAO().loadScheme(termId)).values()) {
                for (SubjectResult r : results) {
                    if (r.isComplete()) {
                        complete++;
                        if (r.isPassed()) passed++;
                    }
                }
            }
            double passRate = complete == 0 ? 0 : passed * 100.0 / complete;

            return new DashboardStats(studentDAO.count(), teachers, subjectDAO.count(),
                    gradeDAO.countPending(termId), appealDAO.countOpen(), attendanceRate, passRate,
                    studentDAO.countPerClass());
        });
    }
}
