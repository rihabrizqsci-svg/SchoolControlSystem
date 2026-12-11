package control.school.com.service.report;

import control.school.com.dao.AttendanceDAO;
import control.school.com.dao.DAOFactory;
import control.school.com.model.academic.AttendanceRecord;
import control.school.com.model.enums.AttendanceStatus;
import control.school.com.model.user.Student;

import java.sql.SQLException;
import java.util.*;

/**
 * تقرير 3: ملخص الحضور والغياب لكل طالب.
 */
public class AttendanceSummaryReport extends AbstractReport {

    private final AttendanceDAO attendanceDAO = DAOFactory.getAttendanceDAO();

    @Override
    public String getTitle() {
        return "تقرير الحضور والغياب";
    }

    @Override
    public String getDescription() {
        return "عدد أيام الحضور والغياب والتأخير ونسبة الحضور لكل طالب";
    }

    @Override
    protected String[] columns() {
        return new String[]{"رقم القيد", "الاسم الكامل", "الصف", "الأيام المسجلة", "حاضر", "غائب", "متأخر", "نسبة الحضور %"};
    }

    // OOP: Overriding — خطوة متغيرة في Template Method
    @Override
    protected List<Object[]> buildRows() throws SQLException {
        Map<String, int[]> counts = new LinkedHashMap<>(); // [حاضر، غائب، متأخر]
        for (AttendanceRecord r : attendanceDAO.findAll(termId)) {
            int[] c = counts.computeIfAbsent(r.studentId(), k -> new int[3]);
            c[r.status().ordinal()]++;
        }
        Map<String, Student> students = studentsByCode();
        List<Object[]> rows = new ArrayList<>();
        for (Map.Entry<String, int[]> e : counts.entrySet()) {
            int[] c = e.getValue();
            int days = c[0] + c[1] + c[2];
            Student s = students.get(e.getKey());
            rows.add(new Object[]{
                    e.getKey(),
                    s == null ? "—" : s.getFullName(),
                    s == null ? "—" : s.getGradeLevel(),
                    days,
                    c[AttendanceStatus.PRESENT.ordinal()],
                    c[AttendanceStatus.ABSENT.ordinal()],
                    c[AttendanceStatus.LATE.ordinal()],
                    round1((days - c[AttendanceStatus.ABSENT.ordinal()]) * 100.0 / days)
            });
        }
        // الأكثر غياباً أولاً
        rows.sort((a, b) -> Integer.compare((int) b[5], (int) a[5]));
        return rows;
    }

    @Override
    protected String buildSummary(List<Object[]> rows) {
        int days = 0, absent = 0;
        for (Object[] r : rows) {
            days += (int) r[3];
            absent += (int) r[5];
        }
        double rate = days == 0 ? 0 : (days - absent) * 100.0 / days;
        return "عدد الطلاب: " + rows.size() + "    إجمالي الغياب: " + absent + "    نسبة الحضور العامة: " + round1(rate) + "%";
    }
}
