package control.school.com.ui.guardian;

import control.school.com.model.academic.ResultCalculator;
import control.school.com.model.academic.SubjectResult;
import control.school.com.model.academic.Term;
import control.school.com.model.exception.ServiceException;
import control.school.com.model.user.Student;
import control.school.com.model.user.User;
import control.school.com.service.AttendanceService;
import control.school.com.service.GradeService;
import control.school.com.service.StudentService;
import control.school.com.ui.certificate.CertificateType;
import control.school.com.ui.certificate.CertificateViewPanel;
import control.school.com.ui.common.AttendanceViewPanel;
import control.school.com.ui.common.Icons;
import control.school.com.ui.common.ResultsPanel;
import control.school.com.ui.common.TermPage;
import control.school.com.ui.common.UITheme;
import control.school.com.ui.message.ComposeMessageDialog;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * صفحة "أبنائي" لولي الأمر الذي له أكثر من ابن:
 * <ol>
 *   <li>جدول بكل الأبناء مع ملخص (الصف، النتيجة العامة، نسبة الحضور).</li>
 *   <li>عند اختيار ابن تظهر تفاصيله: النتائج والحضور.</li>
 *   <li>زر لمراسلة معلم بخصوص الابن المختار.</li>
 * </ol>
 */
public class ChildrenPage extends TermPage {

    private final User guardian;
    private final StudentService studentService = new StudentService();
    private final GradeService gradeService = new GradeService();
    private final AttendanceService attendanceService = new AttendanceService();
    private final DefaultTableModel model = UITheme.readOnlyModel("الابن", "رقم القيد", "الصف", "مواد معتمدة",
            "النتيجة العامة", "نسبة الحضور");
    private final JTable table = UITheme.table(model);
    private final JLabel lblCount = UITheme.label(" ");
    private final JLabel lblSelected = UITheme.title(" ");
    private final ResultsPanel results = new ResultsPanel();
    private final AttendanceViewPanel attendance = new AttendanceViewPanel();
    private final JButton btnMessage = UITheme.button("مراسلة معلم بخصوص هذا الابن", UITheme.ACCENT, "message");
    private final JButton btnCertificate = UITheme.button("شهادة الابن", UITheme.PRIMARY, "certificate");
    private List<Student> children = new ArrayList<>();

    public ChildrenPage(User guardian) {
        super("أبنائي", "اختر الفصل الدراسي ثم أحد أبنائك من الجدول لعرض نتائجه وحضوره بالتفصيل");
        this.guardian = guardian;

        table.setAutoCreateRowSorter(false);
        lblCount.setFont(UITheme.font(Font.BOLD, 15));
        lblCount.setIcon(Icons.get("family", 22));
        lblSelected.setFont(UITheme.font(Font.BOLD, 17));

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(lblCount, BorderLayout.LINE_START);
        head.add(termBar(), BorderLayout.LINE_END);
        top.add(head, BorderLayout.NORTH);
        JScrollPane sp = UITheme.scroll(table);
        sp.setPreferredSize(new Dimension(0, 150));
        top.add(sp, BorderLayout.CENTER);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.font(Font.BOLD, 14));
        tabs.addTab("النتائج", Icons.get("results", 16), wrap(results));
        tabs.addTab("الحضور", Icons.get("attendance", 16), wrap(attendance));

        JPanel detailsHeader = new JPanel(new BorderLayout());
        detailsHeader.setOpaque(false);
        detailsHeader.add(lblSelected, BorderLayout.LINE_START);
        detailsHeader.add(UITheme.row(btnCertificate, btnMessage), BorderLayout.LINE_END);

        JPanel details = new JPanel(new BorderLayout(0, 8));
        details.setOpaque(false);
        details.add(detailsHeader, BorderLayout.NORTH);
        details.add(tabs, BorderLayout.CENTER);

        body.add(top, BorderLayout.NORTH);
        body.add(details, BorderLayout.CENTER);

        btnMessage.setEnabled(false);
        btnCertificate.setEnabled(false);
        btnCertificate.addActionListener(e -> showCertificate());
        btnMessage.addActionListener(e -> messageTeacher());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showChild();
        });
    }

    private static JPanel wrap(JComponent c) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UITheme.BG);
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        p.add(c);
        return p;
    }

    private Term term;

    @Override
    protected void loadFor(Term term) throws ServiceException {
        this.term = term;
        Integer termId = term == null ? null : term.id();
        try {
            children = studentService.getChildren(guardian.getUsername()); // أبناء هذا الولي فقط
            model.setRowCount(0);
            for (Student s : children) {
                List<SubjectResult> res = gradeService.getResults(s.getStudentId(), termId);
                String overall = res.isEmpty() ? "لا توجد درجات"
                        : ResultCalculator.overallPassed(res) ? "ناجح" : "راسب / غير مكتملة";
                model.addRow(new Object[]{s.getFullName(), s.getStudentId(), s.getGradeLevel(), res.size(),
                        overall, attendanceRate(s.getStudentId(), termId)});
            }
            lblCount.setText(children.isEmpty()
                    ? "لا يوجد أبناء مرتبطون بحسابك. تواصل مع إدارة المدرسة."
                    : "عدد أبنائك المسجلين: " + children.size());
            if (!children.isEmpty()) {
                table.setRowSelectionInterval(0, 0);
            }
        } catch (ServiceException e) {
            showError(e);
        }
    }

    private String attendanceRate(String studentId, Integer termId) throws ServiceException {
        double rate = AttendanceService.rate(attendanceService.getHistory(studentId, termId));
        return rate < 0 ? "—" : Math.round(rate) + "%";
    }

    private Student selected() {
        int i = table.getSelectedRow();
        return i < 0 || i >= children.size() ? null : children.get(i);
    }

    private void showChild() {
        Student s = selected();
        btnMessage.setEnabled(s != null);
        btnCertificate.setEnabled(s != null);
        if (s == null) return;
        lblSelected.setText("تفاصيل: " + s.getFullName() + "  —  " + s.getGradeLevel());
        try {
            results.load(s.getStudentId(), term);
            attendance.load(s.getStudentId(), term);
        } catch (ServiceException e) {
            showError(e);
        }
    }

    // نافذة معاينة شهادة الابن مع الطباعة والتصدير
    private void showCertificate() {
        Student s = selected();
        if (s == null) return;
        if (term == null) {
            UITheme.error(this, "لا توجد فصول دراسية بعد");
            return;
        }
        // اختيار نوع الشهادة: الفصل المختار أو نهاية العام
        CertificateType type = (CertificateType) JOptionPane.showInputDialog(this, "اختر نوع الشهادة:", "شهادة الابن",
                JOptionPane.PLAIN_MESSAGE, null, CertificateType.values(), CertificateType.TERM);
        if (type == null) return;
        try {
            CertificateViewPanel viewer = new CertificateViewPanel();
            viewer.setCertificate(type.build(s, term));
            viewer.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
            JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this), "شهادة " + s.getFullName() + " — " + (type == CertificateType.ANNUAL ? "نهاية العام " + term.yearName() : term.fullName()),
                    Dialog.ModalityType.APPLICATION_MODAL);
            dlg.setContentPane(viewer);
            UITheme.rtl(viewer);
            dlg.setSize(620, 860);
            dlg.setLocationRelativeTo(this);
            dlg.setVisible(true);
        } catch (ServiceException e) {
            showError(e);
        }
    }

    private void messageTeacher() {
        Student s = selected();
        if (s == null) return;
        new ComposeMessageDialog(SwingUtilities.getWindowAncestor(this), guardian, s.getStudentId()).setVisible(true);
    }
}
