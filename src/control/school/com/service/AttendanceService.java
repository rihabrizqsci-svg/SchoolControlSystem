package control.school.com.service;

import control.school.com.dao.AttendanceDAO;
import control.school.com.dao.DAOFactory;
import control.school.com.dao.StudentDAO;
import control.school.com.model.academic.AttendanceRecord;
import control.school.com.model.academic.Term;
import control.school.com.model.enums.AttendanceStatus;
import control.school.com.model.exception.ServiceException;
import control.school.com.model.exception.ValidationException;
import control.school.com.model.report.AbsenceRow;
import control.school.com.model.user.Student;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * خدمة الحضور (Use Case 11) وعرض سجل الحضور (Use Case 15).
 * <p>كل يوم حضور يُسجل في الفصل الدراسي الذي يقع فيه التاريخ (أو الفصل الحالي).</p>
 */
public class AttendanceService extends BaseService {

    private final AttendanceDAO attendanceDAO = DAOFactory.getAttendanceDAO();
    private final AcademicService academicService = new AcademicService();

    /** @return حضور يوم معين: رقم القيد ← الحالة (فارغ إذا لم يُسجل بعد) */
    public Map<String, AttendanceStatus> getForDate(LocalDate date) throws ServiceException {
        return execute(() -> attendanceDAO.findByDate(date));
    }

    /**
     * يحفظ حضور يوم (إضافة أو تعديل).
     *
     * @return الفصل الذي سُجل فيه الحضور
     * @throws ValidationException إذا كانت القائمة فارغة أو التاريخ في المستقبل أو لا يوجد فصل حالي
     */
    public Term save(List<AttendanceRecord> records) throws ValidationException, ServiceException {
        if (records.isEmpty()) {
            throw new ValidationException("لا يوجد طلاب في هذا الصف");
        }
        LocalDate date = records.get(0).date();
        if (date.isAfter(LocalDate.now())) {
            throw new ValidationException("لا يمكن تسجيل حضور لتاريخ مستقبلي");
        }
        Term term = academicService.termFor(date);
        execute(() -> {
            attendanceDAO.saveAll(records, term.id());
            return null;
        });
        AuditService.log("تسجيل حضور", date + " — " + records.size() + " طالب — " + term.fullName());
        return term;
    }

    /** @return سجل حضور الطالب في الفصل الحالي */
    public List<AttendanceRecord> getHistory(String studentCode) throws ServiceException {
        Term t = academicService.getCurrentTerm();
        return getHistory(studentCode, t == null ? null : t.id());
    }

    /**
     * @param termId الفصل ({@code null} = كل الفصول)
     * @return سجل حضور الطالب في فصل
     */
    // OOP: Overloading (Method) — getHistory للفصل الحالي، و getHistory لفصل محدد
    public List<AttendanceRecord> getHistory(String studentCode, Integer termId) throws ServiceException {
        return execute(() -> attendanceDAO.findByStudent(studentCode, termId));
    }

    /**
     * @return نسبة الحضور (حاضر + متأخر) من 0 إلى 100، أو -1 إذا لا توجد سجلات
     */
    public static double rate(List<AttendanceRecord> list) {
        if (list.isEmpty()) return -1;
        long present = list.stream().filter(r -> r.status() != AttendanceStatus.ABSENT).count();
        return present * 100.0 / list.size();
    }

    /**
     * تقرير الغياب: الطلاب الذين بلغ غيابهم حداً معيناً في فصل.
     *
     * @param className  الصف ({@code null} = كل الصفوف)
     * @param termId     الفصل ({@code null} = كل الفصول)
     * @param minAbsent  أقل عدد أيام غياب ليظهر الطالب
     * @return الطلاب مرتبين من الأكثر غياباً
     */
    public List<AbsenceRow> getAbsenceReport(String className, Integer termId, int minAbsent) throws ServiceException {
        return execute(() -> {
            StudentDAO studentDAO = DAOFactory.getStudentDAO();
            Map<String, String> guardians = studentDAO.findGuardianLinks();
            Map<String, int[]> counts = new java.util.HashMap<>(); // رقم القيد ← [غياب، تأخير، أيام]
            for (AttendanceRecord r : attendanceDAO.findAll(termId)) {
                int[] c = counts.computeIfAbsent(r.studentId(), k -> new int[3]);
                if (r.status() == AttendanceStatus.ABSENT) c[0]++;
                if (r.status() == AttendanceStatus.LATE) c[1]++;
                c[2]++;
            }
            List<AbsenceRow> rows = new java.util.ArrayList<>();
            List<Student> students = className == null ? studentDAO.search("") : studentDAO.findByClass(className);
            for (Student s : students) {
                int[] c = counts.getOrDefault(s.getStudentId(), new int[3]);
                if (c[0] >= minAbsent) {
                    rows.add(new AbsenceRow(s, c[0], c[1], c[2], guardians.getOrDefault(s.getStudentId(), "")));
                }
            }
            rows.sort((a, b) -> Integer.compare(b.absent(), a.absent()));
            return rows;
        });
    }
}
