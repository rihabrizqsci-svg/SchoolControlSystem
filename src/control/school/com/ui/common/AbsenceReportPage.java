package control.school.com.ui.common;

import control.school.com.model.academic.Term;
import control.school.com.model.exception.ServiceException;
import control.school.com.model.interfaces.Communicable;
import control.school.com.model.report.AbsenceRow;
import control.school.com.model.user.Student;
import control.school.com.model.user.User;
import control.school.com.service.AttendanceService;
import control.school.com.service.StudentService;
import control.school.com.ui.message.ComposeMessageDialog;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * تقرير الغياب: الطلاب الذين بلغ غيابهم حداً معيناً في الفصل المختار.
 * <p>المعلم يستطيع مراسلة ولي أمر الطالب مباشرة من التقرير (لأنه يطبق الواجهة {@link Communicable}).</p>
 */
public class AbsenceReportPage extends TermPage {

    private static final String ALL = "كل الصفوف";

    private final User user;
    private final AttendanceService service = new AttendanceService();
    private final JComboBox<String> cmbClass = UITheme.combo();
    private final JSpinner spMin = new JSpinner(new SpinnerNumberModel(3, 1, 100, 1));
    private final DefaultTableModel model = UITheme.readOnlyModel("رقم القيد", "اسم الطالب", "الصف", "أيام الغياب",
            "أيام التأخير", "الأيام المسجلة", "نسبة الحضور", "ولي الأمر");
    private final JTable table = UITheme.table(model);
    private final JLabel lblCount = UITheme.label(" ");
    private final JButton btnMessage = UITheme.button("مراسلة ولي الأمر", UITheme.ACCENT, "message");
    private List<AbsenceRow> rows = new ArrayList<>();
    private boolean classesLoaded;

    public AbsenceReportPage(User user) {
        super("تقرير الغياب", "الطلاب الذين بلغ غيابهم الحد المحدد في الفصل المختار، مرتبين من الأكثر غياباً");
        this.user = user;
        spMin.setFont(UITheme.font(Font.PLAIN, 14));
        table.setAutoCreateRowSorter(false);
        lblCount.setFont(UITheme.font(Font.BOLD, 14));

        JButton btnExcel = UITheme.button("تصدير Excel", UITheme.SUCCESS, "excel");
        JPanel actions = user instanceof Communicable ? UITheme.row(btnMessage, btnExcel) : UITheme.row(btnExcel);
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.add(termBar(UITheme.label("الصف:"), cmbClass, UITheme.label("الغياب ≥"), spMin, UITheme.label("أيام")),
                BorderLayout.LINE_START);
        toolbar.add(actions, BorderLayout.LINE_END);

        body.add(toolbar, BorderLayout.NORTH);
        body.add(UITheme.scroll(table), BorderLayout.CENTER);
        body.add(lblCount, BorderLayout.SOUTH);

        cmbClass.addActionListener(e -> refresh());
        spMin.addChangeListener(e -> refresh());
        btnExcel.addActionListener(e -> export());
        btnMessage.addActionListener(e -> message());
        // الصفوف التي غيابها كبير تظهر باللون الأحمر
        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean f, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, f, row, col);
                setHorizontalAlignment(SwingConstants.CENTER);
                boolean high = row < rows.size() && rows.get(row).attendanceRate() < 75;
                if (!sel) c.setBackground(high ? new Color(0xFD, 0xEC, 0xEC) : row % 2 == 0 ? Color.WHITE : UITheme.ROW_ALT);
                c.setForeground(high && (col == 3 || col == 6) ? UITheme.DANGER : UITheme.TEXT);
                return c;
            }
        });
    }

    @Override
    protected void loadFor(Term term) throws ServiceException {
        if (!classesLoaded) {
            classesLoaded = true;
            cmbClass.addItem(ALL);
            for (String c : new StudentService().getClassNames()) cmbClass.addItem(c);
        }
        String cls = (String) cmbClass.getSelectedItem();
        rows = service.getAbsenceReport(cls == null || ALL.equals(cls) ? null : cls,
                term == null ? null : term.id(), (Integer) spMin.getValue());
        model.setRowCount(0);
        for (AbsenceRow r : rows) {
            Student s = r.student();
            model.addRow(new Object[]{s.getStudentId(), s.getFullName(), s.getGradeLevel(), r.absent(), r.late(), r.days(),
                    Math.round(r.attendanceRate()) + "%", r.guardian().isEmpty() ? "—" : r.guardian()});
        }
        lblCount.setText(rows.isEmpty() ? "لا يوجد طلاب بلغ غيابهم هذا الحد"
                : "عدد الطلاب: " + rows.size() + "   (الصفوف الحمراء: نسبة الحضور أقل من 75%)");
        lblCount.setForeground(rows.isEmpty() ? UITheme.SUCCESS : UITheme.DANGER);
    }

    private void export() {
        if (rows.isEmpty()) {
            UITheme.error(this, "لا يوجد طلاب في التقرير");
            return;
        }
        List<String[]> data = new ArrayList<>();
        for (AbsenceRow r : rows) {
            data.add(new String[]{r.student().getStudentId(), r.student().getFullName(), r.student().getGradeLevel(),
                    String.valueOf(r.absent()), String.valueOf(r.late()), String.valueOf(r.days()),
                    String.valueOf(Math.round(r.attendanceRate())), r.guardian()});
        }
        Term t = cmbTerm.getSelectedTerm();
        TableExport.toExcel(this, "تقرير الغياب", new String[]{"رقم القيد", "اسم الطالب", "الصف", "أيام الغياب",
                        "أيام التأخير", "الأيام المسجلة", "نسبة الحضور %", "ولي الأمر"},
                new double[]{14, 24, 14, 12, 12, 14, 14, 16}, data,
                "تقرير_الغياب" + (t == null ? "" : "_" + t.name()));
    }

    // مراسلة ولي أمر الطالب المختار برسالة جاهزة يمكن تعديلها
    private void message() {
        int i = table.getSelectedRow();
        if (i < 0 || i >= rows.size()) {
            UITheme.error(this, "اختر طالباً من الجدول");
            return;
        }
        AbsenceRow r = rows.get(i);
        if (r.guardian().isEmpty()) {
            UITheme.error(this, "هذا الطالب غير مرتبط بولي أمر");
            return;
        }
        ComposeMessageDialog dlg = new ComposeMessageDialog(SwingUtilities.getWindowAncestor(this), user,
                r.student().getStudentId());
        dlg.setDraft("غياب متكرر: " + r.student().getFullName(),
                "السلام عليكم،\nنود إعلامكم بأن الطالب/ة " + r.student().getFullName() + " تغيّب/ت " + r.absent()
                        + " أيام" + (r.late() > 0 ? " وتأخر/ت " + r.late() + " أيام" : "")
                        + " خلال الفصل الحالي.\nنرجو متابعة الأمر والتواصل مع المدرسة.\nوشكراً.");
        dlg.setVisible(true);
    }
}
