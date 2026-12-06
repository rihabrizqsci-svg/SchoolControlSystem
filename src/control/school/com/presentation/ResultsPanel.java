package control.school.com.presentation;

import control.school.com.application.*;
import control.school.com.domain.*;


import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * لوحة قابلة لإعادة الاستخدام لعرض نتيجة طالب (تستخدمها شاشة الطالب وولي الأمر)
 */
public class ResultsPanel extends JPanel {

    private final DefaultTableModel model;
    private final JLabel lblOverall = new JLabel(" ");

    public ResultsPanel() {
        super(new BorderLayout(0, 10));
        setOpaque(false);

        String[] cols = new String[AssessmentComponent.values().length + 4];
        cols[0] = "المادة";
        int i = 1;
        for (AssessmentComponent c : AssessmentComponent.values()) cols[i++] = shortName(c) + " (" + c.getMaxMark() + ")";
        cols[i++] = "المجموع (100)";
        cols[i++] = "التقدير";
        cols[i] = "الحالة";
        model = UITheme.readOnlyModel(cols);

        lblOverall.setFont(UITheme.font(Font.BOLD, 16));
        add(UITheme.scroll(UITheme.table(model)), BorderLayout.CENTER);
        add(lblOverall, BorderLayout.SOUTH);
    }

    private static String shortName(AssessmentComponent c) {
        switch (c) {
            case COURSEWORK: return "أعمال السنة";
            case MIDTERM: return "النصفي";
            default: return "النهائي";
        }
    }

    public void load(String studentId) throws ServiceException {
        List<SubjectResult> results = new GradeService().getResults(studentId);
        model.setRowCount(0);
        for (SubjectResult r : results) {
            Object[] row = new Object[model.getColumnCount()];
            row[0] = r.getSubject();
            int i = 1;
            for (AssessmentComponent c : AssessmentComponent.values()) {
                Double m = r.getMark(c);
                row[i++] = m == null ? "—" : m;
            }
            row[i++] = r.getTotal();
            row[i++] = r.getBand();
            row[i] = !r.isComplete() ? "غير مكتملة" : (r.isPassed() ? "ناجح" : "راسب");
            model.addRow(row);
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
