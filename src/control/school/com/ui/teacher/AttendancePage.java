package control.school.com.ui.teacher;

import control.school.com.model.academic.AttendanceRecord;
import control.school.com.model.academic.Term;
import control.school.com.model.enums.AttendanceStatus;
import control.school.com.model.exception.ServiceException;
import control.school.com.model.exception.ValidationException;
import control.school.com.model.user.Student;
import control.school.com.service.AttendanceService;
import control.school.com.service.StudentService;
import control.school.com.ui.common.BasePage;
import control.school.com.ui.common.Icons;
import control.school.com.ui.common.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * تسجيل الحضور اليومي (Use Case 11):
 * <ul>
 *   <li>اختيار الصف والتاريخ (والتنقل بين الأيام) يحدّث القائمة تلقائياً.</li>
 *   <li>لكل طالب ثلاثة أزرار: حاضر / غائب / متأخر، بالضغط على الخانة.</li>
 *   <li>إذا كان اليوم مسجلاً من قبل تفتح الصفحة في "وضع التعديل".</li>
 * </ul>
 */
public class AttendancePage extends BasePage {

    private static final AttendanceStatus[] STATUS_COLUMNS = {
            AttendanceStatus.PRESENT, AttendanceStatus.ABSENT, AttendanceStatus.LATE};
    private static final int FIRST_STATUS_COL = 3;

    private final String teacher;
    private final StudentService studentService = new StudentService();
    private final AttendanceService attendanceService = new AttendanceService();
    private final JComboBox<String> cmbClass = UITheme.combo();
    private final JSpinner spnDate = UITheme.dateSpinner(LocalDate.now());
    private final DefaultTableModel model = UITheme.readOnlyModel("م", "رقم القيد", "اسم الطالب", "حاضر", "غائب", "متأخر");
    private final JTable table = UITheme.table(model);
    private final List<AttendanceStatus> statuses = new ArrayList<>();   // حالة كل صف
    private final JLabel lblMode = new JLabel(" ");
    private final JLabel valPresent = statValue(), valAbsent = statValue(), valLate = statValue(), valRate = statValue();
    private final JButton btnSave = UITheme.button("حفظ الحضور", UITheme.SUCCESS, "save");
    private boolean editMode;       // اليوم مسجل مسبقاً
    private boolean dirty;          // يوجد تغييرات غير محفوظة
    private boolean loading;

    public AttendancePage(String teacher) {
        super("تسجيل الحضور", "اختر الصف واليوم، ثم اضغط على حالة كل طالب (حاضر / غائب / متأخر) واحفظ");
        this.teacher = teacher;

        table.setAutoCreateRowSorter(false);
        table.setRowHeight(38);
        table.setRowSelectionAllowed(false);
        table.getColumnModel().getColumn(0).setMaxWidth(55);
        table.getColumnModel().getColumn(1).setPreferredWidth(110);
        table.getColumnModel().getColumn(2).setPreferredWidth(200);
        for (int i = 0; i < STATUS_COLUMNS.length; i++) {
            table.getColumnModel().getColumn(FIRST_STATUS_COL + i).setCellRenderer(new StatusRenderer(STATUS_COLUMNS[i]));
            table.getColumnModel().getColumn(FIRST_STATUS_COL + i).setPreferredWidth(110);
        }
        table.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int col = table.convertColumnIndexToModel(table.columnAtPoint(e.getPoint()));
                if (row >= 0 && col >= FIRST_STATUS_COL) setStatus(row, STATUS_COLUMNS[col - FIRST_STATUS_COL]);
            }
        });

        JButton btnPrev = UITheme.button("", UITheme.PRIMARY, "arrow_right"); // اليوم السابق (السهم لليمين في العربي)
        JButton btnNext = UITheme.button("", UITheme.PRIMARY, "arrow_left");  // اليوم التالي
        JButton btnToday = UITheme.button("اليوم", UITheme.ACCENT, "calendar");
        btnPrev.setToolTipText("اليوم السابق");
        btnNext.setToolTipText("اليوم التالي");
        JButton btnAllPresent = UITheme.button("الكل حاضر", UITheme.ACCENT, "check");

        JPanel filters = UITheme.row(UITheme.label("الصف:"), cmbClass, UITheme.label("التاريخ:"), btnPrev, spnDate, btnNext, btnToday);
        JPanel actions = UITheme.row(btnAllPresent, btnSave);
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.add(filters, BorderLayout.LINE_START);
        toolbar.add(actions, BorderLayout.LINE_END);

        lblMode.setFont(UITheme.font(Font.BOLD, 14));
        lblMode.setOpaque(true);
        lblMode.setBorder(new EmptyBorder(8, 14, 8, 14));
        lblMode.setIconTextGap(10);

        JPanel cards = new JPanel(new GridLayout(1, 4, 12, 0));
        cards.setOpaque(false);
        cards.add(statCard("حاضر", valPresent, UITheme.SUCCESS));
        cards.add(statCard("غائب", valAbsent, UITheme.DANGER));
        cards.add(statCard("متأخر", valLate, UITheme.WARNING));
        cards.add(statCard("نسبة الحضور", valRate, UITheme.PRIMARY));

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);
        top.add(toolbar, BorderLayout.NORTH);
        top.add(lblMode, BorderLayout.CENTER);
        top.add(cards, BorderLayout.SOUTH);

        body.add(top, BorderLayout.NORTH);
        body.add(UITheme.scroll(table), BorderLayout.CENTER);

        cmbClass.addActionListener(e -> reload());
        spnDate.addChangeListener(e -> reload());
        btnPrev.addActionListener(e -> UITheme.setDate(spnDate, UITheme.getDate(spnDate).minusDays(1)));
        btnNext.addActionListener(e -> UITheme.setDate(spnDate, UITheme.getDate(spnDate).plusDays(1)));
        btnToday.addActionListener(e -> UITheme.setDate(spnDate, LocalDate.now()));
        btnAllPresent.addActionListener(e -> {
            for (int r = 0; r < statuses.size(); r++) statuses.set(r, AttendanceStatus.PRESENT);
            changed();
        });
        btnSave.addActionListener(e -> save());
    }

    private static JLabel statValue() {
        JLabel l = new JLabel("0", SwingConstants.CENTER);
        l.setFont(UITheme.font(Font.BOLD, 22));
        return l;
    }

    private static JPanel statCard(String title, JLabel value, Color color) {
        JPanel p = new JPanel(new BorderLayout(0, 2));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 4, color),
                BorderFactory.createCompoundBorder(new LineBorder(UITheme.BORDER, 1), new EmptyBorder(8, 12, 8, 12))));
        JLabel t = new JLabel(title, SwingConstants.CENTER);
        t.setFont(UITheme.font(Font.PLAIN, 13));
        t.setForeground(UITheme.MUTED);
        value.setForeground(color);
        p.add(t, BorderLayout.NORTH);
        p.add(value, BorderLayout.CENTER);
        return p;
    }

    @Override
    public void onShow() {
        loading = true;
        try {
            Object keep = cmbClass.getSelectedItem();
            cmbClass.removeAllItems();
            for (String c : studentService.getClassNames()) cmbClass.addItem(c);
            if (keep != null) cmbClass.setSelectedItem(keep);
        } catch (ServiceException e) {
            showError(e);
        } finally {
            loading = false;
        }
        reload();
    }

    // يُستدعى تلقائياً عند تغيير الصف أو التاريخ
    private void reload() {
        if (!loading) loadStudents();
    }

    private void loadStudents() {
        model.setRowCount(0);
        statuses.clear();
        dirty = false;
        String cls = (String) cmbClass.getSelectedItem();
        if (cls == null) {
            updateUi();
            return;
        }
        LocalDate date = UITheme.getDate(spnDate);
        try {
            List<Student> students = studentService.getByClass(cls);
            Map<String, AttendanceStatus> saved = attendanceService.getForDate(date);
            editMode = false;
            int i = 1;
            for (Student s : students) {
                AttendanceStatus st = saved.get(s.getStudentId());
                if (st != null) editMode = true;
                statuses.add(st == null ? AttendanceStatus.PRESENT : st);
                model.addRow(new Object[]{i++, s.getStudentId(), s.getFullName(), "", "", ""});
            }
        } catch (ServiceException e) {
            showError(e);
        }
        updateUi();
    }

    private void setStatus(int row, AttendanceStatus st) {
        if (row < statuses.size() && statuses.get(row) != st) {
            statuses.set(row, st);
            changed();
        }
    }

    private void changed() {
        dirty = true;
        updateUi();
    }

    private void updateUi() {
        table.repaint();
        int p = 0, a = 0, l = 0;
        for (AttendanceStatus s : statuses) {
            if (s == AttendanceStatus.PRESENT) p++;
            else if (s == AttendanceStatus.ABSENT) a++;
            else l++;
        }
        valPresent.setText(String.valueOf(p));
        valAbsent.setText(String.valueOf(a));
        valLate.setText(String.valueOf(l));
        valRate.setText(statuses.isEmpty() ? "—" : Math.round((p + l) * 100.0 / statuses.size()) + "%");

        LocalDate date = UITheme.getDate(spnDate);
        boolean future = date.isAfter(LocalDate.now());
        btnSave.setEnabled(!future && !statuses.isEmpty());
        btnSave.setText(editMode ? "حفظ التعديلات" : "حفظ الحضور");
        if (future) {
            mode("لا يمكن تسجيل حضور ليوم في المستقبل (" + date + ")", new Color(0xFB, 0xE4, 0xE4), UITheme.DANGER, "warning");
        } else if (dirty) {
            mode("توجد تغييرات غير محفوظة — اضغط \"" + btnSave.getText() + "\"", new Color(0xFF, 0xF3, 0xE0), UITheme.WARNING, "edit");
        } else if (editMode) {
            mode("وضع التعديل: حضور يوم " + date + " مسجل مسبقاً، يمكنك تعديله ثم الحفظ", new Color(0xE3, 0xF0, 0xFB), UITheme.ACCENT, "edit");
        } else {
            mode("لم يُسجل حضور يوم " + date + " بعد — الكل حاضر افتراضياً، غيّر الغائبين والمتأخرين ثم احفظ",
                    new Color(0xE3, 0xF2, 0xE5), UITheme.SUCCESS, "info");
        }
    }

    private void mode(String text, Color bg, Color fg, String icon) {
        lblMode.setText(text);
        lblMode.setBackground(bg);
        lblMode.setForeground(fg);
        lblMode.setIcon(Icons.get(icon, 18, fg));
    }

    private void save() {
        if (statuses.isEmpty()) return;
        LocalDate date = UITheme.getDate(spnDate);
        List<AttendanceRecord> records = new ArrayList<>();
        for (int r = 0; r < statuses.size(); r++) {
            records.add(new AttendanceRecord((String) model.getValueAt(r, 1), date, statuses.get(r), teacher));
        }
        try {
            Term term = attendanceService.save(records);
            boolean wasEdit = editMode;
            editMode = true;
            dirty = false;
            updateUi();
            UITheme.info(this, (wasEdit ? "تم تعديل" : "تم حفظ") + " حضور " + records.size() + " طالب ليوم " + date
                    + "\n" + term.fullName());
        } catch (ValidationException | ServiceException e) {
            showError(e);
        }
    }

    /** يرسم خانة الحالة كزر: ملون إذا كانت هي الحالة المختارة للطالب. */
    private class StatusRenderer extends DefaultTableCellRenderer {
        private final AttendanceStatus status;

        StatusRenderer(AttendanceStatus status) {
            this.status = status;
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int row, int col) {
            boolean on = row < statuses.size() && statuses.get(row) == status;
            Color color = status == AttendanceStatus.PRESENT ? UITheme.SUCCESS
                    : status == AttendanceStatus.ABSENT ? UITheme.DANGER : UITheme.WARNING;
            JLabel chip = new JLabel(status.getArabic(), SwingConstants.CENTER);
            chip.setOpaque(true);
            chip.setFont(UITheme.font(on ? Font.BOLD : Font.PLAIN, 13));
            chip.setBackground(on ? color : new Color(0xF1, 0xF3, 0xF6));
            chip.setForeground(on ? Color.WHITE : UITheme.MUTED);
            chip.setIcon(on ? Icons.white("check", 14) : null);
            chip.setIconTextGap(6);
            JPanel cell = new JPanel(new BorderLayout());
            cell.setBackground(row % 2 == 0 ? Color.WHITE : UITheme.ROW_ALT);
            cell.setBorder(new EmptyBorder(5, 10, 5, 10));
            cell.add(chip);
            return cell;
        }
    }
}
