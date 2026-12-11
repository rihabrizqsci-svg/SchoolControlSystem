package control.school.com.ui.student;

import control.school.com.model.academic.Term;
import control.school.com.model.exception.ServiceException;
import control.school.com.model.user.Student;
import control.school.com.ui.certificate.CertificateType;
import control.school.com.ui.certificate.CertificateViewPanel;
import control.school.com.ui.common.AttendanceViewPanel;
import control.school.com.ui.common.BaseDashboard;
import control.school.com.ui.common.ResultsPanel;
import control.school.com.ui.common.TermPage;
import control.school.com.ui.common.UITheme;

import java.awt.*;

/**
 * لوحة تحكم الطالب: النتائج والحضور والشهادة لكل فصل دراسي، وتقديم تظلم.
 */
public class StudentDashboard extends BaseDashboard {

    public StudentDashboard(Student student) {
        super(student, "طالب - " + student.getStudentId());
    }

    // OOP: Overriding — كل لوحة تحكم تعرّف صفحاتها الخاصة
    @Override
    protected void buildPages() {
        Student student = (Student) user;
        String id = student.getStudentId();

        addPage("نتائجي", "results", new TermPage("نتائجي", "الدرجات المعتمدة في كل مادة - الصف: " + student.getGradeLevel()) {
            private final ResultsPanel panel = new ResultsPanel();
            {
                body.add(termBar(), BorderLayout.NORTH);
                body.add(panel, BorderLayout.CENTER);
            }

            @Override
            protected void loadFor(Term term) throws ServiceException {
                panel.load(id, term);
            }
        });

        addPage("سجل الحضور", "attendance", new TermPage("سجل الحضور", "أيام الحضور والغياب والتأخير") {
            private final AttendanceViewPanel panel = new AttendanceViewPanel();
            {
                body.add(termBar(), BorderLayout.NORTH);
                body.add(panel, BorderLayout.CENTER);
            }

            @Override
            protected void loadFor(Term term) throws ServiceException {
                panel.load(id, term);
            }
        });

        addPage("شهادتي", "certificate", new TermPage("شهادتي", "شهادة الفصل أو الشهادة النهائية للعام، يمكنك طباعتها أو حفظها Excel") {
            private final CertificateViewPanel viewer = new CertificateViewPanel();
            private final javax.swing.JComboBox<CertificateType> cmbType = UITheme.combo();
            {
                for (CertificateType t : CertificateType.values()) cmbType.addItem(t);
                cmbType.setPreferredSize(new Dimension(220, 32));
                cmbType.addActionListener(e -> refresh());
                body.add(termBar(UITheme.label("نوع الشهادة:"), cmbType), BorderLayout.NORTH);
                body.add(viewer, BorderLayout.CENTER);
            }

            @Override
            protected void loadFor(Term term) throws ServiceException {
                viewer.setCertificate(term == null ? null : ((CertificateType) cmbType.getSelectedItem()).build(student, term));
            }
        });

        addPage("تقديم تظلم", "appeal", new StudentAppealPage(id));
    }
}
