package control.school.com.ui;

import control.school.com.AppealDAO;
import control.school.com.GradeAppeal;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

// معالجة تظلمات الدرجات من جهة المدير (Use Case 10)
public class AppealsAdminPage extends BasePage {

    private final AppealDAO dao = new AppealDAO();
    private final DefaultTableModel model = UITheme.readOnlyModel("رقم", "رقم القيد", "المادة", "سبب التظلم", "الحالة", "القرار");
    private final JTable table = UITheme.table(model);
    private List<GradeAppeal> current = List.of();

    public AppealsAdminPage() {
        super("تظلمات الدرجات", "مراجعة طلبات الطلاب وتسجيل القرار");

        JButton btnAccept = UITheme.button("قبول التظلم", UITheme.SUCCESS);
        JButton btnReject = UITheme.button("رفض التظلم", UITheme.DANGER);
        JButton btnRefresh = UITheme.button("تحديث", UITheme.PRIMARY);

        body.add(UITheme.row(btnAccept, btnReject, btnRefresh), BorderLayout.NORTH);
        body.add(UITheme.scroll(table), BorderLayout.CENTER);
        table.getColumnModel().getColumn(0).setMaxWidth(60);

        btnAccept.addActionListener(e -> decide(true));
        btnReject.addActionListener(e -> decide(false));
        btnRefresh.addActionListener(e -> onShow());
    }

    @Override
    public void onShow() {
        try {
            current = dao.getAppeals(null);
            model.setRowCount(0);
            for (GradeAppeal a : current) {
                model.addRow(new Object[]{a.getId(), a.getStudentId(), a.getSubject(), a.getReason(),
                        a.getStatusArabic(), a.getDecision() == null ? "" : a.getDecision()});
            }
        } catch (SQLException e) {
            dbError(e);
        }
    }

    private void decide(boolean accept) {
        int row = table.getSelectedRow();
        if (row < 0) {
            UITheme.error(this, "اختر تظلماً من الجدول");
            return;
        }
        GradeAppeal a = current.get(table.convertRowIndexToModel(row));
        if (!"Pending".equals(a.getStatus())) {
            UITheme.error(this, "تم البت في هذا التظلم مسبقاً");
            return;
        }
        String note = JOptionPane.showInputDialog(this, "اكتب ملاحظة القرار:", accept ? "قبول" : "رفض",
                JOptionPane.QUESTION_MESSAGE);
        if (note == null) return; // ضغط إلغاء
        try {
            dao.decide(a.getId(), accept, note.trim());
            onShow();
        } catch (SQLException e) {
            dbError(e);
        }
    }
}
