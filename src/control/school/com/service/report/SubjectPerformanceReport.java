package control.school.com.service.report;

import control.school.com.dao.DAOFactory;
import control.school.com.dao.GradeDAO;
import control.school.com.model.academic.ResultCalculator;
import control.school.com.model.academic.SubjectResult;

import java.sql.SQLException;
import java.util.*;

/**
 * تقرير 4: أداء الطلاب في كل مادة (متوسط، أعلى، أدنى، نسبة النجاح).
 */
public class SubjectPerformanceReport extends AbstractReport {

    private final GradeDAO gradeDAO = DAOFactory.getGradeDAO();

    @Override
    public String getTitle() {
        return "تقرير أداء المواد";
    }

    @Override
    public String getDescription() {
        return "إحصائيات الدرجات المعتمدة المكتملة في كل مادة";
    }

    @Override
    protected String[] columns() {
        return new String[]{"المادة", "عدد الطلاب", "المتوسط", "أعلى درجة", "أدنى درجة", "الناجحون", "نسبة النجاح %"};
    }

    // OOP: Overriding — خطوة متغيرة في Template Method
    @Override
    protected List<Object[]> buildRows() throws SQLException {
        Map<String, List<SubjectResult>> bySubject = new TreeMap<>();
        for (List<SubjectResult> results : ResultCalculator.calculateByStudent(gradeDAO.findAllApproved(termId), DAOFactory.getGradeSchemeDAO().loadScheme(termId)).values()) {
            for (SubjectResult r : results) {
                if (r.isComplete()) bySubject.computeIfAbsent(r.getSubject(), k -> new ArrayList<>()).add(r);
            }
        }
        List<Object[]> rows = new ArrayList<>();
        for (Map.Entry<String, List<SubjectResult>> e : bySubject.entrySet()) {
            double sum = 0, max = 0, min = 100;
            int passed = 0;
            for (SubjectResult r : e.getValue()) {
                double t = r.getTotal();
                sum += t;
                max = Math.max(max, t);
                min = Math.min(min, t);
                if (r.isPassed()) passed++;
            }
            int n = e.getValue().size();
            rows.add(new Object[]{e.getKey(), n, round1(sum / n), round1(max), round1(min), passed, round1(passed * 100.0 / n)});
        }
        return rows;
    }

    @Override
    protected String buildSummary(List<Object[]> rows) {
        if (rows.isEmpty()) return "لا توجد نتائج مكتملة ومعتمدة بعد";
        Object[] best = rows.get(0);
        for (Object[] r : rows) if ((double) r[2] > (double) best[2]) best = r;
        return "عدد المواد: " + rows.size() + "    أعلى متوسط: " + best[0] + " (" + best[2] + ")";
    }
}
