package control.school.com.presentation;

import control.school.com.application.*;
import control.school.com.domain.*;


import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * إدارة المستخدمين والصلاحيات (Use Case 2)
 */
public class UsersPage extends BasePage {

    /** الأدوار التي تُضاف من هذه الصفحة (الطلاب يُضافون من صفحة الطلاب) */
    private static final Role[] ROLES = {Role.ADMINISTRATOR, Role.TEACHER, Role.GUARDIAN};

    private final UserService dao = new UserService();
    private final JTextField txtUsername = UITheme.field(12);
    private final JPasswordField txtPassword = UITheme.passwordField(10);
    private final JTextField txtFullName = UITheme.field(16);
    private final JTextField txtDept = UITheme.field(12);
    private final JComboBox<Role> cmbRole = UITheme.combo();
    private final DefaultTableModel model = UITheme.readOnlyModel("اسم المستخدم", "الاسم الكامل", "الصلاحية", "القسم");
    private final JTable table = UITheme.table(model);

    public UsersPage() {
        super("المستخدمون والصلاحيات", "إنشاء حسابات المدراء والمعلمين وأولياء الأمور (حسابات الطلاب من صفحة الطلاب)");

        for (Role r : ROLES) cmbRole.addItem(r);

        JPanel form = UITheme.card(new GridLayout(2, 5, 10, 6));
        form.add(UITheme.label("اسم المستخدم"));
        form.add(UITheme.label("كلمة المرور"));
        form.add(UITheme.label("الاسم الكامل"));
        form.add(UITheme.label("الصلاحية"));
        form.add(UITheme.label("القسم (للمعلم)"));
        form.add(txtUsername);
        form.add(txtPassword);
        form.add(txtFullName);
        form.add(cmbRole);
        form.add(txtDept);

        JButton btnAdd = UITheme.button("إضافة مستخدم", UITheme.SUCCESS, "add");
        JButton btnDelete = UITheme.button("حذف المحدد", UITheme.DANGER, "delete");

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);
        top.add(form, BorderLayout.CENTER);
        top.add(UITheme.row(btnAdd, btnDelete), BorderLayout.SOUTH);

        body.add(top, BorderLayout.NORTH);
        body.add(UITheme.scroll(table), BorderLayout.CENTER);

        btnAdd.addActionListener(e -> addUser());
        btnDelete.addActionListener(e -> deleteUser());
    }

    @Override
    public void onShow() {
        load();
    }

    private void load() {
        try {
            model.setRowCount(0);
            for (UserAccount u : dao.getAllUsers()) {
                model.addRow(new Object[]{u.username(), u.fullName() == null ? "" : u.fullName(),
                        u.role() == null ? "—" : u.role().getArabic(), u.department() == null ? "" : u.department()});
            }
        } catch (ServiceException e) {
            showError(e);
        }
    }

    private void addUser() {
        try {
            Role role = (Role) cmbRole.getSelectedItem();
            dao.addUser(txtUsername.getText(), new String(txtPassword.getPassword()),
                    txtFullName.getText(), role, txtDept.getText().trim());
            txtUsername.setText("");
            txtPassword.setText("");
            txtFullName.setText("");
            txtDept.setText("");
            load();
            UITheme.info(this, "تمت إضافة المستخدم بنجاح");
        } catch (ValidationException e) {
            UITheme.error(this, e.getMessage());
        } catch (ServiceException e) {
            UITheme.error(this, "تعذر الإضافة (ربما اسم المستخدم مستخدم مسبقاً):\n" + e.getMessage());
        }
    }

    private void deleteUser() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UITheme.error(this, "اختر مستخدماً من الجدول");
            return;
        }
        String username = (String) model.getValueAt(table.convertRowIndexToModel(row), 0);
        if (!UITheme.confirm(this, "حذف المستخدم " + username + "؟")) return;
        try {
            dao.deleteUser(username);
            load();
        } catch (ValidationException e) {
            UITheme.error(this, e.getMessage());
        } catch (ServiceException e) {
            showError(e);
        }
    }
}
