package control.school.com.ui.admin;

import control.school.com.model.academic.Subject;
import control.school.com.model.exception.ServiceException;
import control.school.com.model.exception.ValidationException;
import control.school.com.service.TeacherService;
import control.school.com.ui.common.BasePage;
import control.school.com.ui.common.Icons;
import control.school.com.ui.common.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * صفحة المعلمين والمواد (للمدير): إضافة معلم جديد مع مادته الخاصة،
 * وتغيير مادة معلم، وحذفه، وعرض كل مادة ومعلمها.
 * <p>القاعدة: كل مادة لها معلم واحد، والمعلم يرصد درجات مادته فقط.</p>
 */
public class TeachersPage extends BasePage {

    private final TeacherService service = new TeacherService();
    private final JTextField txtFullName = UITheme.field(14);
    private final JTextField txtUsername = UITheme.field(10);
    private final JPasswordField txtPassword = UITheme.passwordField(10);
    private final JComboBox<String> cmbSubject = UITheme.combo();
    private final DefaultTableModel teachersModel = UITheme.readOnlyModel("اسم المستخدم", "اسم المعلم", "مادته");
    private final JTable teachersTable = UITheme.table(teachersModel);
    private final DefaultTableModel subjectsModel = UITheme.readOnlyModel("المادة", "المعلم المسؤول");
    private final JTable subjectsTable = UITheme.table(subjectsModel);

    public TeachersPage() {
        super("المعلمون والمواد", "أضف المعلم واختر مادته الخاصة (أو اكتب اسم مادة جديدة)  —  كل مادة لها معلم واحد");

        cmbSubject.setEditable(true); // اختيار مادة موجودة أو كتابة مادة جديدة
        UITheme.styleInput((JComponent) cmbSubject.getEditor().getEditorComponent());

        JPanel form = UITheme.card(new GridLayout(2, 4, 10, 6));
        form.add(UITheme.label("اسم المعلم الكامل *"));
        form.add(UITheme.label("اسم المستخدم *"));
        form.add(UITheme.label("كلمة المرور *"));
        form.add(UITheme.label("المادة الخاصة به *"));
        form.add(txtFullName);
        form.add(txtUsername);
        form.add(txtPassword);
        form.add(cmbSubject);

        JButton btnAdd = UITheme.button("إضافة معلم", UITheme.SUCCESS, "add");
        JButton btnChange = UITheme.button("تغيير مادة المعلم المحدد", UITheme.ACCENT, "teacher");
        JButton btnDelete = UITheme.button("حذف المعلم المحدد", UITheme.DANGER, "delete");

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);
        top.add(form, BorderLayout.CENTER);
        top.add(UITheme.row(btnAdd, btnChange, btnDelete), BorderLayout.SOUTH);

        JPanel teachersBox = new JPanel(new BorderLayout(0, 6));
        teachersBox.setOpaque(false);
        JPanel teachersHead = new JPanel(new BorderLayout());
        teachersHead.setOpaque(false);
        teachersHead.add(UITheme.label("المعلمون"), BorderLayout.LINE_START);
        JLabel searchLbl = UITheme.label("بحث:");
        searchLbl.setIcon(Icons.get("search", 16, UITheme.PRIMARY));
        teachersHead.add(UITheme.row(searchLbl, UITheme.searchField(teachersTable)), BorderLayout.LINE_END);
        teachersBox.add(teachersHead, BorderLayout.NORTH);
        teachersBox.add(UITheme.scroll(teachersTable), BorderLayout.CENTER);

        JPanel subjectsBox = new JPanel(new BorderLayout(0, 6));
        subjectsBox.setOpaque(false);
        subjectsBox.add(UITheme.label("المواد ومعلموها"), BorderLayout.NORTH);
        subjectsBox.add(UITheme.scroll(subjectsTable), BorderLayout.CENTER);
        subjectsBox.setPreferredSize(new Dimension(330, 0));

        JPanel tables = new JPanel(new BorderLayout(14, 0));
        tables.setOpaque(false);
        tables.add(teachersBox, BorderLayout.CENTER);
        tables.add(subjectsBox, BorderLayout.LINE_END);

        body.add(top, BorderLayout.NORTH);
        body.add(tables, BorderLayout.CENTER);

        btnAdd.addActionListener(e -> addTeacher());
        btnChange.addActionListener(e -> changeSubject());
        btnDelete.addActionListener(e -> deleteTeacher());
        // عند اختيار معلم تظهر مادته في القائمة
        teachersTable.getSelectionModel().addListSelectionListener(e -> {
            int row = teachersTable.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0) {
                String subjects = (String) teachersModel.getValueAt(teachersTable.convertRowIndexToModel(row), 2);
                if (!subjects.startsWith("—")) cmbSubject.setSelectedItem(subjects.split("، ")[0]);
            }
        });
    }

    @Override
    public void onShow() {
        load();
    }

    private void load() {
        try {
            teachersModel.setRowCount(0);
            for (TeacherService.TeacherRow t : service.getTeachers()) {
                teachersModel.addRow(new Object[]{t.username(), t.fullName(), t.subjectsText()});
            }
            List<Subject> subjects = service.getSubjects();
            subjectsModel.setRowCount(0);
            Object keep = cmbSubject.getSelectedItem();
            cmbSubject.removeAllItems();
            for (Subject s : subjects) {
                subjectsModel.addRow(new Object[]{s.name(), s.isAssigned() ? s.teacherUsername() : "— غير مسندة —"});
                cmbSubject.addItem(s.name());
            }
            cmbSubject.setSelectedItem(keep);
        } catch (ServiceException e) {
            showError(e);
        }
    }

    private String subject() {
        Object v = cmbSubject.getEditor().getItem();
        return v == null ? "" : v.toString().trim();
    }

    private String selectedTeacher() {
        int row = teachersTable.getSelectedRow();
        if (row < 0) {
            UITheme.error(this, "اختر معلماً من الجدول أولاً");
            return null;
        }
        return (String) teachersModel.getValueAt(teachersTable.convertRowIndexToModel(row), 0);
    }

    private void addTeacher() {
        try {
            service.addTeacher(txtFullName.getText(), txtUsername.getText(),
                    new String(txtPassword.getPassword()), subject());
            UITheme.info(this, "تمت إضافة المعلم " + txtFullName.getText().trim() + " وإسناد مادة " + subject() + " له");
            txtFullName.setText("");
            txtUsername.setText("");
            txtPassword.setText("");
            load();
        } catch (ValidationException e) {
            UITheme.error(this, e.getMessage());
        } catch (ServiceException e) {
            showError(e);
        }
    }

    private void changeSubject() {
        String teacher = selectedTeacher();
        if (teacher == null) return;
        if (!UITheme.confirm(this, "إسناد مادة " + subject() + " للمعلم " + teacher + " بدلاً من مادته الحالية؟")) return;
        try {
            service.changeSubject(teacher, subject());
            load();
            UITheme.info(this, "تم تغيير مادة المعلم");
        } catch (ValidationException e) {
            UITheme.error(this, e.getMessage());
        } catch (ServiceException e) {
            showError(e);
        }
    }

    private void deleteTeacher() {
        String teacher = selectedTeacher();
        if (teacher == null) return;
        if (!UITheme.confirm(this, "حذف المعلم " + teacher + "؟\nستبقى مادته ودرجاتها، وتصبح المادة غير مسندة.")) return;
        try {
            service.deleteTeacher(teacher);
            load();
        } catch (ValidationException e) {
            UITheme.error(this, e.getMessage());
        } catch (ServiceException e) {
            showError(e);
        }
    }
}
