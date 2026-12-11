package control.school.com.ui.common;

import control.school.com.model.academic.AttendanceRecord;
import control.school.com.model.academic.Term;
import control.school.com.model.enums.AttendanceStatus;
import control.school.com.model.exception.ServiceException;
import control.school.com.service.AttendanceService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * لوحة قابلة لإعادة الاستخدام لعرض سجل حضور طالب
 */
public class AttendanceViewPanel extends JPanel {

    private final DefaultTableModel model = UITheme.readOnlyModel("التاريخ", "الحالة", "المعلم");
    private final JLabel lblSummary = new JLabel(" ");

    public AttendanceViewPanel() {
        super(new BorderLayout(0, 10));
        setOpaque(false);
        lblSummary.setFont(UITheme.font(Font.BOLD, 15));
        add(UITheme.scroll(UITheme.table(model)), BorderLayout.CENTER);
        add(lblSummary, BorderLayout.SOUTH);
    }

    /** يعرض حضور الطالب في الفصل الحالي. */
    public void load(String studentId) throws ServiceException {
        display(new AttendanceService().getHistory(studentId));
    }

    /** يعرض حضور الطالب في فصل محدد. */
    // OOP: Overloading (Method)
    public void load(String studentId, Term term) throws ServiceException {
        display(new AttendanceService().getHistory(studentId, term == null ? null : term.id()));
    }

    private void display(List<AttendanceRecord> list) {
        model.setRowCount(0);
        int absent = 0, late = 0;
        for (AttendanceRecord r : list) {
            model.addRow(new Object[]{r.date().toString(), r.status().getArabic(), r.teacher()});
            if (r.status() == AttendanceStatus.ABSENT) absent++;
            if (r.status() == AttendanceStatus.LATE) late++;
        }
        double rate = AttendanceService.rate(list);
        lblSummary.setText("عدد الأيام: " + list.size() + "    الغياب: " + absent + "    التأخير: " + late
                + (rate < 0 ? "" : "    نسبة الحضور: " + Math.round(rate) + "%"));
    }
}
