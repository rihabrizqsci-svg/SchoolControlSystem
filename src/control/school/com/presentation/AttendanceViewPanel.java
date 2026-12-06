package control.school.com.presentation;

import control.school.com.application.*;
import control.school.com.domain.*;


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

    public void load(String studentId) throws ServiceException {
        List<AttendanceRecord> list = new AttendanceService().getHistory(studentId);
        model.setRowCount(0);
        int absent = 0, late = 0;
        for (AttendanceRecord r : list) {
            model.addRow(new Object[]{r.date().toString(), r.status().getArabic(), r.teacher()});
            if (r.status() == AttendanceStatus.ABSENT) absent++;
            if (r.status() == AttendanceStatus.LATE) late++;
        }
        lblSummary.setText("عدد الأيام: " + list.size() + "    الغياب: " + absent + "    التأخير: " + late);
    }
}
