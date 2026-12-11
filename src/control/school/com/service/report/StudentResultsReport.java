package control.school.com.service.report;

import control.school.com.dao.DAOFactory;
import control.school.com.dao.GradeDAO;
import control.school.com.model.academic.ResultCalculator;
import control.school.com.model.academic.SubjectResult;
import control.school.com.model.user.Student;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * تقرير 2: كشف النتائج العام لكل طالب (من الدرجات المعتمدة فقط).
 */
public class StudentResultsReport extends AbstractReport {

    private final GradeDAO gradeDAO = DAOFactory.getGradeDAO();

    @Override
    public String getTitle() {
        return "كشف النتائج العام";
    }

    @Override
    public String getDescription() {
        return "مجموع ومعدل وتقدير ونتيجة كل طالب في المواد المعتمدة";
    }

    @Override
    protected String[] columns() {
        return new String[]{"رقم القيد", "الاسم الكامل", "الصف", "عدد المواد", "المجموع", "المعدل %", "التقدير", "النتيجة"};
    }

    // OOP: Overriding — خطوة متغيرة في Template Method
    @Override
    protected List<Object[]> buildRows() throws SQLException {
        Map<String, Student> students = studentsByCode();
        Map<String, List<SubjectResult>> results = ResultCalculator.calculateByStudent(gradeDAO.findAllApproved(termId), DAOFactory.getGradeSchemeDAO().loadScheme(termId));
        List<Object[]> rows = new ArrayList<>();
        for (Map.Entry<String, List<SubjectResult>> e : results.entrySet()) {
            Student s = students.get(e.getKey());
            double total = 0;
            for (SubjectResult r : e.getValue()) total += r.getTotal();
            double avg = total / e.getValue().size();
            rows.add(new Object[]{
                    e.getKey(),
                    s == null ? "—" : s.getFullName(),
                    s == null ? "—" : s.getGradeLevel(),
                    e.getValue().size(),
                    round1(total),
                    round1(avg),
                    ResultCalculator.gradeBand(avg),
                    ResultCalculator.overallPassed(e.getValue()) ? "ناجح" : "راسب"
            });
        }
        return rows;
    }

    @Override
    protected String buildSummary(List<Object[]> rows) {
        int passed = 0;
        for (Object[] r : rows) if ("ناجح".equals(r[7])) passed++;
        double rate = rows.isEmpty() ? 0 : passed * 100.0 / rows.size();
        return "عدد الطلاب: " + rows.size() + "    الناجحون: " + passed + "    نسبة النجاح: " + round1(rate) + "%";
    }
}
