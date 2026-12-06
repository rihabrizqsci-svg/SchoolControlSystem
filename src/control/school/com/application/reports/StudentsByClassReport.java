package control.school.com.application.reports;

import control.school.com.domain.Student;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * تقرير 1: قائمة الطلاب مرتبة حسب الصف.
 */
public class StudentsByClassReport extends AbstractReport {

    @Override
    public String getTitle() {
        return "قائمة الطلاب حسب الصف";
    }

    @Override
    public String getDescription() {
        return "كل الطلاب المسجلين مرتبين حسب الصف الدراسي";
    }

    @Override
    protected String[] columns() {
        return new String[]{"الصف", "رقم القيد", "الاسم الكامل", "اسم المستخدم", "التخصص"};
    }

    // OOP: Overriding — خطوة متغيرة في Template Method
    @Override
    protected List<Object[]> buildRows() throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        for (Student s : studentDAO.search("")) {
            rows.add(new Object[]{nz(s.getGradeLevel()), s.getStudentId(), s.getFullName(), s.getUsername(), nz(s.getMajor())});
        }
        return rows;
    }

    @Override
    protected String buildSummary(List<Object[]> rows) {
        Set<Object> classes = new HashSet<>();
        for (Object[] r : rows) classes.add(r[0]);
        return "إجمالي الطلاب: " + rows.size() + "    عدد الصفوف: " + classes.size();
    }

    private static String nz(String s) {
        return s == null || s.isBlank() ? "غير محدد" : s;
    }
}
