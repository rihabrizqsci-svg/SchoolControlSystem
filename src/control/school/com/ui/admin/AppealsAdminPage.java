package control.school.com.ui.admin;

import control.school.com.model.academic.GradeAppeal;
import control.school.com.model.exception.ServiceException;
import control.school.com.model.exception.ValidationException;
import control.school.com.service.AppealService;
import control.school.com.ui.common.BasePage;
import control.school.com.ui.common.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * معالجة تظلمات الدرجات من جهة المدير (Use Case 10)
 */
public class AppealsAdminPage extends BasePage {

    private final AppealService dao = new AppealService();
    private final DefaultTableModel model = UITheme.readOnlyModel("رقم", "رقم القيد", "المادة", "سبب التظلم", "الحالة", "القرار");
    private final JTable table = UITheme.table(model);
    private List<GradeAppeal> current = List.of();

    public AppealsAdminPage() {
        super("تظلمات الدرجات", "مراجعة طلبات الطلاب وتسجيل القرار");

        JButton btnAccept = UITheme.button("قبول التظلم", UITheme.SUCCESS, "check");
        JButton btnReject = UITheme.button("رفض التظلم", UITheme.DANGER, "error");
        JButton btnRefresh = UITheme.button("تحديث", UITheme.PRIMARY, "refresh");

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
            current = dao.getAll();
            model.setRowCount(0);
            for (GradeAppeal a : current) {
                model.addRow(new Object[]{a.getId(), a.getStudentId(), a.getSubject(), a.getReason(),
                        a.getStatusArabic(), a.getDecision() == null ? "" : a.getDecision()});
            }
        } catch (ServiceException e) {
            showError(e);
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
            dao.decide(a, accept, note);
            onShow();
        } catch (ValidationException | ServiceException e) {
            showError(e);
        }
    }
}
