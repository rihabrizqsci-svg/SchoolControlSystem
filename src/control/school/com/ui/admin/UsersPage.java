package control.school.com.ui.admin;

import control.school.com.model.enums.Role;
import control.school.com.model.exception.ServiceException;
import control.school.com.model.exception.ValidationException;
import control.school.com.model.user.UserAccount;
import control.school.com.service.StudentService;
import control.school.com.service.UserService;
import control.school.com.ui.common.BasePage;
import control.school.com.ui.common.Icons;
import control.school.com.ui.common.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * إدارة المستخدمين والصلاحيات (Use Case 2)
 */
public class UsersPage extends BasePage {

    /** الأدوار التي تُضاف من هذه الصفحة (الطلاب من صفحة الطلاب، والمعلمون من صفحة المعلمين) */
    private static final Role[] ROLES = {Role.GUARDIAN, Role.ADMINISTRATOR};

    private final UserService dao = new UserService();
    private final JTextField txtUsername = UITheme.field(12);
    private final JPasswordField txtPassword = UITheme.passwordField(10);
    private final JTextField txtFullName = UITheme.field(16);
    private final JComboBox<Role> cmbRole = UITheme.combo();
    private final DefaultTableModel model = UITheme.readOnlyModel("اسم المستخدم", "الاسم الكامل", "الصلاحية", "القسم / المادة / الأبناء");
    private final JTable table = UITheme.table(model);

    public UsersPage() {
        super("المستخدمون والصلاحيات", "حسابات أولياء الأمور والمدراء، وإعادة تعيين كلمة مرور أي مستخدم");

        for (Role r : ROLES) cmbRole.addItem(r);

        JPanel form = UITheme.card(new GridLayout(2, 4, 10, 6));
        form.add(UITheme.label("اسم المستخدم"));
        form.add(UITheme.label("كلمة المرور"));
        form.add(UITheme.label("الاسم الكامل"));
        form.add(UITheme.label("الصلاحية"));
        form.add(txtUsername);
        form.add(txtPassword);
        form.add(txtFullName);
        form.add(cmbRole);

        JButton btnAdd = UITheme.button("إضافة مستخدم", UITheme.SUCCESS, "add");
        JButton btnReset = UITheme.button("إعادة تعيين كلمة المرور", UITheme.ACCENT, "key");
        JButton btnDelete = UITheme.button("حذف المحدد", UITheme.DANGER, "delete");
        JButton btnChildren = UITheme.button("أبناء ولي الأمر", UITheme.PRIMARY, "family");

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);
        top.add(form, BorderLayout.CENTER);
        JLabel note = UITheme.muted("المعلمون يُضافون من صفحة \"المعلمون والمواد\" لاختيار مادة كل معلم، والطلاب من صفحة الطلاب.");
        JPanel actions = new JPanel(new BorderLayout(0, 6));
        actions.setOpaque(false);
        actions.add(UITheme.row(btnAdd, btnChildren, btnReset, btnDelete), BorderLayout.NORTH);
        actions.add(note, BorderLayout.SOUTH);
        top.add(actions, BorderLayout.SOUTH);

        body.add(top, BorderLayout.NORTH);
        JTextField search = UITheme.searchField(table);
        JLabel searchLbl = UITheme.label("بحث:");
        searchLbl.setIcon(Icons.get("search", 16, UITheme.PRIMARY));
        JPanel tableBox = new JPanel(new BorderLayout(0, 8));
        tableBox.setOpaque(false);
        tableBox.add(UITheme.row(searchLbl, search), BorderLayout.NORTH);
        tableBox.add(UITheme.scroll(table), BorderLayout.CENTER);
        body.add(tableBox, BorderLayout.CENTER);

        btnAdd.addActionListener(e -> addUser());
        btnDelete.addActionListener(e -> deleteUser());
        btnReset.addActionListener(e -> resetPassword());
        btnChildren.addActionListener(e -> manageChildren());
    }

    @Override
    public void onShow() {
        load();
    }

    private void load() {
        try {
            model.setRowCount(0);
            java.util.Map<String, Integer> children = new java.util.HashMap<>();
            for (String g : new StudentService().getGuardianLinks().values()) children.merge(g, 1, Integer::sum);
            for (UserAccount u : dao.getAllUsers()) {
                String extra = u.role() == Role.GUARDIAN ? children.getOrDefault(u.username(), 0) + " أبناء"
                        : u.department() == null ? "" : u.department();
                model.addRow(new Object[]{u.username(), u.fullName() == null ? "" : u.fullName(),
                        u.role() == null ? "—" : u.role().getArabic(), extra});
            }
        } catch (ServiceException e) {
            showError(e);
        }
    }

    private void addUser() {
        try {
            Role role = (Role) cmbRole.getSelectedItem();
            dao.addUser(txtUsername.getText(), new String(txtPassword.getPassword()),
                    txtFullName.getText(), role, null);
            txtUsername.setText("");
            txtPassword.setText("");
            txtFullName.setText("");
            load();
            UITheme.info(this, "تمت إضافة المستخدم بنجاح");
        } catch (ValidationException e) {
            UITheme.error(this, e.getMessage());
        } catch (ServiceException e) {
            UITheme.error(this, "تعذر الإضافة (ربما اسم المستخدم مستخدم مسبقاً):\n" + e.getMessage());
        }
    }

    // المدير يحدد أبناء ولي الأمر المختار
    private void manageChildren() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UITheme.error(this, "اختر ولي أمر من الجدول");
            return;
        }
        int m = table.convertRowIndexToModel(row);
        if (!Role.GUARDIAN.getArabic().equals(model.getValueAt(m, 2))) {
            UITheme.error(this, "المستخدم المختار ليس ولي أمر");
            return;
        }
        String username = (String) model.getValueAt(m, 0);
        String name = String.valueOf(model.getValueAt(m, 1));
        GuardianChildrenDialog dlg = new GuardianChildrenDialog(SwingUtilities.getWindowAncestor(this), username,
                name.isBlank() ? username : name);
        dlg.setVisible(true);
        if (dlg.isSaved()) load();
    }

    // المدير يعيد تعيين كلمة مرور المستخدم المحدد (مثلاً إذا نسيها)
    private void resetPassword() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UITheme.error(this, "اختر مستخدماً من الجدول");
            return;
        }
        String username = (String) model.getValueAt(table.convertRowIndexToModel(row), 0);
        JPasswordField pw = UITheme.passwordField(16);
        JPasswordField confirm = UITheme.passwordField(16);
        JPanel p = new JPanel(new GridLayout(4, 1, 0, 4));
        p.add(UITheme.label("كلمة المرور الجديدة للمستخدم " + username + ":"));
        p.add(pw);
        p.add(UITheme.label("تأكيد كلمة المرور:"));
        p.add(confirm);
        UITheme.rtl(p);
        int r = JOptionPane.showConfirmDialog(this, p, "إعادة تعيين كلمة المرور", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return;
        try {
            dao.resetPassword(username, new String(pw.getPassword()), new String(confirm.getPassword()));
            UITheme.info(this, "تم تعيين كلمة المرور الجديدة للمستخدم " + username);
        } catch (ValidationException e) {
            UITheme.error(this, e.getMessage());
        } catch (ServiceException e) {
            showError(e);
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
