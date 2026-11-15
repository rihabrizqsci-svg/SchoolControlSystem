package control.school.com.ui;

import control.school.com.UserDAO;
import control.school.com.ValidationException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

// إدارة المستخدمين والصلاحيات (Use Case 2)
public class UsersPage extends BasePage {

    private static final String[] ROLES = {"Administrator", "Teacher", "Guardian"};
    private static final String[] ROLES_AR = {"مدير", "معلم", "ولي أمر"};

    private final UserDAO dao = new UserDAO();
    private final JTextField txtUsername = UITheme.field(12);
    private final JPasswordField txtPassword = UITheme.passwordField(10);
    private final JTextField txtFullName = UITheme.field(16);
    private final JTextField txtDept = UITheme.field(12);
    private final JComboBox<String> cmbRole = UITheme.combo();
    private final DefaultTableModel model = UITheme.readOnlyModel("اسم المستخدم", "الاسم الكامل", "الصلاحية", "القسم");
    private final JTable table = UITheme.table(model);

    public UsersPage() {
        super("المستخدمون والصلاحيات", "إنشاء حسابات المدراء والمعلمين وأولياء الأمور (حسابات الطلاب من صفحة الطلاب)");

        for (String r : ROLES_AR) cmbRole.addItem(r);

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

        JButton btnAdd = UITheme.button("+ إضافة مستخدم", UITheme.SUCCESS);
        JButton btnDelete = UITheme.button("حذف المحدد", UITheme.DANGER);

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
            for (String[] u : dao.getAllUsers()) {
                model.addRow(new Object[]{u[0], u[1], toArabic(u[2]), u[3] == null ? "" : u[3]});
            }
        } catch (SQLException e) {
            dbError(e);
        }
    }

    private String toArabic(String role) {
        for (int i = 0; i < ROLES.length; i++) if (ROLES[i].equals(role)) return ROLES_AR[i];
        return role;
    }

    private void addUser() {
        try {
            String role = ROLES[cmbRole.getSelectedIndex()];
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
        } catch (SQLException e) {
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
        } catch (SQLException e) {
            dbError(e);
        }
    }
}
