package control.school.com.presentation;

import control.school.com.application.*;
import control.school.com.domain.*;


import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * إدارة الطلاب وأولياء الأمور (Use Case 4)
 */
public class StudentsPage extends BasePage {

    private final StudentService dao = new StudentService();
    private final JTextField txtSearch = UITheme.field(18);
    private final DefaultTableModel model = UITheme.readOnlyModel("رقم القيد", "الاسم الكامل", "اسم المستخدم", "الصف الدراسي", "التخصص");
    private final JTable table = UITheme.table(model);
    private List<Student> current = List.of();

    public StudentsPage() {
        super("الطلاب وأولياء الأمور", "إضافة وتعديل وحذف الطلاب وربطهم بأولياء أمورهم");

        JButton btnSearch = UITheme.button("بحث", UITheme.PRIMARY, "search");
        JButton btnAdd = UITheme.button("إضافة طالب", UITheme.SUCCESS, "add");
        JButton btnEdit = UITheme.button("تعديل", UITheme.ACCENT);
        JButton btnDelete = UITheme.button("حذف", UITheme.DANGER, "delete");

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.add(UITheme.row(UITheme.label("بحث:"), txtSearch, btnSearch), BorderLayout.LINE_START);
        toolbar.add(UITheme.row(btnAdd, btnEdit, btnDelete), BorderLayout.LINE_END);

        body.add(toolbar, BorderLayout.NORTH);
        body.add(UITheme.scroll(table), BorderLayout.CENTER);

        btnSearch.addActionListener(e -> load());
        txtSearch.addActionListener(e -> load());
        btnAdd.addActionListener(e -> openForm(null));
        btnEdit.addActionListener(e -> {
            Student s = selected();
            if (s != null) openForm(s);
        });
        btnDelete.addActionListener(e -> deleteSelected());
    }

    @Override
    public void onShow() {
        load();
    }

    private void load() {
        try {
            current = txtSearch.getText().isBlank() ? dao.search() : dao.search(txtSearch.getText());
            model.setRowCount(0);
            for (Student s : current) {
                model.addRow(new Object[]{s.getStudentId(), s.getFullName(), s.getUsername(), s.getGradeLevel(), s.getMajor()});
            }
        } catch (ServiceException e) {
            showError(e);
        }
    }

    private Student selected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UITheme.error(this, "الرجاء اختيار طالب من الجدول أولاً");
            return null;
        }
        return current.get(table.convertRowIndexToModel(row));
    }

    private void openForm(Student s) {
        Window owner = SwingUtilities.getWindowAncestor(this);
        StudentFormDialog dlg = new StudentFormDialog(owner, s);
        dlg.setVisible(true); // Modal: ينتظر حتى تُغلق النافذة
        if (dlg.isSaved()) load();
    }

    private void deleteSelected() {
        Student s = selected();
        if (s == null) return;
        if (!UITheme.confirm(this, "سيتم حذف الطالب " + s.getStudentId() + " وكل درجاته وحضوره. هل أنت متأكد؟")) return;
        try {
            dao.delete(s.getStudentId());
            load();
        } catch (ServiceException e) {
            showError(e);
        }
    }
}
