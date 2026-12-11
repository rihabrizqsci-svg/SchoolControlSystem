package control.school.com.ui.common;

import control.school.com.model.academic.GradeComponent;
import control.school.com.model.academic.GradeScheme;
import control.school.com.model.academic.ResultCalculator;
import control.school.com.model.academic.SubjectResult;
import control.school.com.model.academic.Term;
import control.school.com.model.exception.ServiceException;
import control.school.com.service.GradeService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * لوحة قابلة لإعادة الاستخدام لعرض نتيجة طالب (تستخدمها شاشة الطالب وولي الأمر)
 */
public class ResultsPanel extends JPanel {

    private final DefaultTableModel model = UITheme.readOnlyModel("المادة");
    private final JLabel lblOverall = new JLabel(" ");
    private final GradeService service = new GradeService();

    public ResultsPanel() {
        super(new BorderLayout(0, 10));
        setOpaque(false);
        lblOverall.setFont(UITheme.font(Font.BOLD, 16));
        add(UITheme.scroll(UITheme.table(model)), BorderLayout.CENTER);
        add(lblOverall, BorderLayout.SOUTH);
    }

    /** يعرض نتيجة الطالب في الفصل الحالي. */
    public void load(String studentId) throws ServiceException {
        display(service.getResults(studentId), service.getScheme(null));
    }

    /** يعرض نتيجة الطالب في فصل محدد. */
    // OOP: Overloading (Method)
    public void load(String studentId, Term term) throws ServiceException {
        Integer termId = term == null ? null : term.id();
        display(service.getResults(studentId, termId), service.getScheme(termId));
    }

    // أعمدة الجدول تتغير حسب توزيع درجات الفصل
    private void display(List<SubjectResult> results, GradeScheme scheme) {
        List<String> cols = new ArrayList<>();
        cols.add("المادة");
        for (GradeComponent c : scheme.getComponents()) cols.add(c.toString());
        cols.add("المجموع (100)");
        cols.add("التقدير");
        cols.add("الحالة");
        model.setColumnIdentifiers(cols.toArray());
        model.setRowCount(0);

        for (SubjectResult r : results) {
            List<Object> row = new ArrayList<>();
            row.add(r.getSubject());
            for (GradeComponent c : scheme.getComponents()) {
                Double m = r.getMark(c);
                row.add(m == null ? "—" : GradeComponent.format(m));
            }
            row.add(GradeComponent.format(r.getTotal()));
            row.add(r.getBand());
            row.add(!r.isComplete() ? "غير مكتملة" : (r.isPassed() ? "ناجح" : "راسب"));
            model.addRow(row.toArray());
        }
        if (results.isEmpty()) {
            lblOverall.setForeground(UITheme.MUTED);
            lblOverall.setText("لا توجد درجات معتمدة بعد");
        } else if (ResultCalculator.overallPassed(results)) {
            lblOverall.setForeground(UITheme.SUCCESS);
            lblOverall.setText("النتيجة العامة: ناجح");
        } else {
            lblOverall.setForeground(UITheme.DANGER);
            lblOverall.setText("النتيجة العامة: راسب / غير مكتملة");
        }
    }
}
