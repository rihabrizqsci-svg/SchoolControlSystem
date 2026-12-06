package control.school.com.presentation;

import control.school.com.application.*;
import control.school.com.domain.*;


import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * تسجيل الحضور اليومي (Use Case 11)
 */
public class AttendancePage extends BasePage {

    private final String teacher;
    private final StudentService studentService = new StudentService();
    private final AttendanceService attendanceService = new AttendanceService();
    private final JComboBox<String> cmbClass = UITheme.combo();
    private final JSpinner spnDate = new JSpinner(new SpinnerDateModel());
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"رقم القيد", "اسم الطالب", "الحالة"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return column == 2; // عمود الحالة فقط قابل للتعديل
        }
    };
    private final JTable table = UITheme.table(model);
    private final JLabel lblSummary = UITheme.muted(" ");

    public AttendancePage(String teacher) {
        super("تسجيل الحضور", "اختر الصف والتاريخ ثم حدد حالة كل طالب");
        this.teacher = teacher;

        spnDate.setEditor(new JSpinner.DateEditor(spnDate, "yyyy-MM-dd"));
        spnDate.setFont(UITheme.font(Font.PLAIN, 14));

        table.setAutoCreateRowSorter(false);
        JComboBox<AttendanceStatus> statusEditor = new JComboBox<>(AttendanceStatus.values());
        statusEditor.setFont(UITheme.font(Font.PLAIN, 14));
        table.getColumnModel().getColumn(2).setCellEditor(new DefaultCellEditor(statusEditor));

        JButton btnLoad = UITheme.button("عرض الطلاب", UITheme.PRIMARY);
        JButton btnAllPresent = UITheme.button("الكل حاضر", UITheme.ACCENT);
        JButton btnSave = UITheme.button("حفظ الحضور", UITheme.SUCCESS);

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.add(UITheme.row(UITheme.label("الصف:"), cmbClass, UITheme.label("التاريخ:"), spnDate, btnLoad),
                BorderLayout.LINE_START);
        toolbar.add(UITheme.row(btnAllPresent, btnSave), BorderLayout.LINE_END);

        body.add(toolbar, BorderLayout.NORTH);
        body.add(UITheme.scroll(table), BorderLayout.CENTER);
        body.add(lblSummary, BorderLayout.SOUTH);

        btnLoad.addActionListener(e -> loadStudents());
        btnAllPresent.addActionListener(e -> {
            for (int r = 0; r < model.getRowCount(); r++) model.setValueAt(AttendanceStatus.PRESENT, r, 2);
            updateSummary();
        });
        btnSave.addActionListener(e -> save());
        model.addTableModelListener(e -> updateSummary());
    }

    @Override
    public void onShow() {
        try {
            Object keep = cmbClass.getSelectedItem();
            cmbClass.removeAllItems();
            for (String c : studentService.getClassNames()) cmbClass.addItem(c);
            if (keep != null) cmbClass.setSelectedItem(keep);
        } catch (ServiceException e) {
            showError(e);
        }
    }

    private LocalDate selectedDate() {
        Date d = (Date) spnDate.getValue();
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private void loadStudents() {
        String cls = (String) cmbClass.getSelectedItem();
        if (cls == null) {
            UITheme.error(this, "لا توجد صفوف. أضف طلاباً أولاً");
            return;
        }
        try {
            List<Student> students = studentService.getByClass(cls);
            Map<String, AttendanceStatus> saved = attendanceService.getForDate(selectedDate());
            model.setRowCount(0);
            for (Student s : students) {
                AttendanceStatus st = saved.getOrDefault(s.getStudentId(), AttendanceStatus.PRESENT);
                model.addRow(new Object[]{s.getStudentId(), s.getFullName(), st});
            }
            updateSummary();
        } catch (ServiceException e) {
            showError(e);
        }
    }

    private void updateSummary() {
        int p = 0, a = 0, l = 0;
        for (int r = 0; r < model.getRowCount(); r++) {
            Object v = model.getValueAt(r, 2);
            if (v == AttendanceStatus.PRESENT) p++;
            else if (v == AttendanceStatus.ABSENT) a++;
            else if (v == AttendanceStatus.LATE) l++;
        }
        lblSummary.setText("حاضر: " + p + "    غائب: " + a + "    متأخر: " + l + "    المجموع: " + model.getRowCount());
    }

    private void save() {
        if (table.isEditing()) table.getCellEditor().stopCellEditing();
        if (model.getRowCount() == 0) {
            UITheme.error(this, "اعرض الطلاب أولاً");
            return;
        }
        LocalDate date = selectedDate();
        if (date.isAfter(LocalDate.now())) {
            UITheme.error(this, "لا يمكن تسجيل حضور لتاريخ مستقبلي");
            return;
        }
        List<AttendanceRecord> records = new ArrayList<>();
        for (int r = 0; r < model.getRowCount(); r++) {
            records.add(new AttendanceRecord((String) model.getValueAt(r, 0), date,
                    (AttendanceStatus) model.getValueAt(r, 2), teacher));
        }
        try {
            attendanceService.save(records);
            UITheme.info(this, "تم حفظ حضور " + records.size() + " طالب ليوم " + date);
        } catch (ValidationException | ServiceException e) {
            showError(e);
        }
    }
}
