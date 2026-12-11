package control.school.com.ui.admin;

import control.school.com.model.academic.GradeRecord;
import control.school.com.model.exception.ServiceException;
import control.school.com.model.exception.ValidationException;
import control.school.com.service.GradeService;
import control.school.com.ui.common.BasePage;
import control.school.com.ui.common.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * اعتماد الدرجات (Use Case 8): بعد الاعتماد تظهر الدرجات في نتيجة الطالب
 */
public class ApproveGradesPage extends BasePage {

    private static final String ALL = "كل المواد";

    private final GradeService dao = new GradeService();
    private final JComboBox<String> cmbSubject = UITheme.combo();
    private final DefaultTableModel model = UITheme.readOnlyModel("رقم القيد", "المادة", "المكون", "الدرجة", "المعلم");
    private final JTable table = UITheme.table(model);
    private final JLabel lblCount = UITheme.muted(" ");
    private List<GradeRecord> current = new ArrayList<>();

    public ApproveGradesPage() {
        super("اعتماد الدرجات", "مراجعة الدرجات التي أدخلها المعلمون واعتمادها لتظهر في النتائج");

        JButton btnApproveSel = UITheme.button("اعتماد المحدد", UITheme.ACCENT, "check");
        JButton btnApproveAll = UITheme.button("اعتماد الكل", UITheme.SUCCESS, "approve");

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.add(UITheme.row(UITheme.label("المادة:"), cmbSubject, lblCount), BorderLayout.LINE_START);
        toolbar.add(UITheme.row(btnApproveSel, btnApproveAll), BorderLayout.LINE_END);

        body.add(toolbar, BorderLayout.NORTH);
        body.add(UITheme.scroll(table), BorderLayout.CENTER);

        cmbSubject.addActionListener(e -> load());
        btnApproveSel.addActionListener(e -> approve(false));
        btnApproveAll.addActionListener(e -> approve(true));
    }

    @Override
    public void onShow() {
        try {
            Object keep = cmbSubject.getSelectedItem();
            cmbSubject.removeAllItems();
            cmbSubject.addItem(ALL);
            for (String s : dao.getSubjects()) cmbSubject.addItem(s);
            if (keep != null) cmbSubject.setSelectedItem(keep);
        } catch (ServiceException e) {
            showError(e);
        }
        load();
    }

    private void load() {
        Object sel = cmbSubject.getSelectedItem();
        if (sel == null) return;
        try {
            current = dao.getPending(ALL.equals(sel) ? null : sel.toString());
            model.setRowCount(0);
            for (GradeRecord g : current) {
                model.addRow(new Object[]{g.studentId(), g.subject(), g.component().getName(), g.mark(), g.teacher()});
            }
            lblCount.setText("  " + current.size() + " درجة بانتظار الاعتماد");
        } catch (ServiceException e) {
            showError(e);
        }
    }

    private void approve(boolean all) {
        List<Integer> ids = new ArrayList<>();
        if (all) {
            for (GradeRecord g : current) ids.add(g.id());
        } else {
            for (int r : table.getSelectedRows()) ids.add(current.get(table.convertRowIndexToModel(r)).id());
        }
        if (ids.isEmpty()) {
            UITheme.error(this, "لا توجد درجات محددة للاعتماد");
            return;
        }
        if (!UITheme.confirm(this, "اعتماد " + ids.size() + " درجة؟")) return;
        try {
            dao.approve(ids);
            load();
            UITheme.info(this, "تم اعتماد الدرجات، وستظهر الآن في نتائج الطلاب");
        } catch (ValidationException | ServiceException e) {
            showError(e);
        }
    }
}
