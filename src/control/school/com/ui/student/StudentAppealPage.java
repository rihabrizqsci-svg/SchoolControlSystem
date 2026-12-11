package control.school.com.ui.student;

import control.school.com.model.academic.GradeAppeal;
import control.school.com.model.exception.ServiceException;
import control.school.com.model.exception.ValidationException;
import control.school.com.service.AppealService;
import control.school.com.service.GradeService;
import control.school.com.ui.common.BasePage;
import control.school.com.ui.common.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * تقديم تظلم على درجة من جهة الطالب (Use Case 10)
 */
public class StudentAppealPage extends BasePage {

    private final String studentId;
    private final AppealService dao = new AppealService();
    private final JComboBox<String> cmbSubject = UITheme.combo();
    private final JTextArea txtReason = new JTextArea(4, 40);
    private final DefaultTableModel model = UITheme.readOnlyModel("المادة", "سبب التظلم", "الحالة", "قرار الإدارة");

    public StudentAppealPage(String studentId) {
        super("تقديم تظلم", "اطلب مراجعة درجتك في مادة معينة");
        this.studentId = studentId;

        txtReason.setFont(UITheme.font(Font.PLAIN, 14));
        txtReason.setLineWrap(true);
        txtReason.setWrapStyleWord(true);
        txtReason.setBorder(new EmptyBorder(6, 8, 6, 8));
        JScrollPane reasonScroll = new JScrollPane(txtReason);
        reasonScroll.setBorder(new LineBorder(UITheme.BORDER));

        JButton btnSubmit = UITheme.button("إرسال التظلم", UITheme.PRIMARY, "send");

        JPanel form = UITheme.card(new BorderLayout(0, 10));
        form.add(UITheme.row(UITheme.label("المادة:"), cmbSubject), BorderLayout.NORTH);
        JPanel reason = new JPanel(new BorderLayout(0, 6));
        reason.setOpaque(false);
        reason.add(UITheme.label("سبب التظلم:"), BorderLayout.NORTH);
        reason.add(reasonScroll, BorderLayout.CENTER);
        form.add(reason, BorderLayout.CENTER);
        form.add(UITheme.row(btnSubmit), BorderLayout.SOUTH);

        JPanel history = new JPanel(new BorderLayout(0, 6));
        history.setOpaque(false);
        history.add(UITheme.label("تظلماتي السابقة"), BorderLayout.NORTH);
        history.add(UITheme.scroll(UITheme.table(model)), BorderLayout.CENTER);

        body.add(form, BorderLayout.NORTH);
        body.add(history, BorderLayout.CENTER);

        btnSubmit.addActionListener(e -> submit());
    }

    @Override
    public void onShow() {
        try {
            if (cmbSubject.getItemCount() == 0) {
                for (String s : new GradeService().getSubjects()) cmbSubject.addItem(s);
            }
            model.setRowCount(0);
            for (GradeAppeal a : dao.getForStudent(studentId)) {
                model.addRow(new Object[]{a.getSubject(), a.getReason(), a.getStatusArabic(),
                        a.getDecision() == null ? "" : a.getDecision()});
            }
        } catch (ServiceException e) {
            showError(e);
        }
    }

    private void submit() {
        try {
            dao.submit(new GradeAppeal(studentId, (String) cmbSubject.getSelectedItem(), txtReason.getText()));
            txtReason.setText("");
            onShow();
            UITheme.info(this, "تم إرسال التظلم، وسيتم إشعارك بالقرار هنا");
        } catch (ValidationException e) {
            UITheme.error(this, e.getMessage());
        } catch (ServiceException e) {
            showError(e);
        }
    }
}
