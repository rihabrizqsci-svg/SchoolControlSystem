package control.school.com.ui.common;

import control.school.com.model.enums.Role;
import control.school.com.model.exception.AuthenticationException;
import control.school.com.model.exception.ServiceException;
import control.school.com.model.user.Administrator;
import control.school.com.model.user.Guardian;
import control.school.com.model.user.Student;
import control.school.com.model.user.Teacher;
import control.school.com.model.user.User;
import control.school.com.model.user.UserAccount;
import control.school.com.service.AuthService;
import control.school.com.service.UserService;
import control.school.com.ui.admin.AdminDashboard;
import control.school.com.ui.guardian.GuardianDashboard;
import control.school.com.ui.student.StudentDashboard;
import control.school.com.ui.teacher.TeacherDashboard;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * شاشة تسجيل الدخول (Use Case 1: Login)
 */
public class LoginFrame extends JFrame {

    private final JPanel rolesBar = new JPanel(new GridLayout(1, 5, 6, 0));
    private Role selectedRole;   // null = كل المستخدمين
    private final JComboBox<UserAccount> cmbUser = UITheme.combo();
    private final JPasswordField txtPassword = UITheme.passwordField(20);
    private final JCheckBox chkShow = new JCheckBox("إظهار كلمة المرور");
    private List<UserAccount> allUsers = new ArrayList<>();
    private final JButton btnLogin = UITheme.button("تسجيل الدخول", UITheme.PRIMARY, "login");
    private final AuthService authService = new AuthService();

    public LoginFrame() {
        setTitle("تسجيل الدخول - School Control System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(840, 560);
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridLayout(1, 2));

        // الجزء الملون (الهوية)
        JPanel brand = new JPanel(new GridBagLayout());
        brand.setBackground(UITheme.PRIMARY);
        JPanel brandText = new JPanel();
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        brandText.setOpaque(false);
        // شعار المدرسة داخل دائرة بيضاء
        JLabel logo = new JLabel(Icons.onCircle(UITheme.SCHOOL_LOGO, 150, Color.WHITE), SwingConstants.CENTER);

        JLabel name = new JLabel("نظام الكنترول المدرسي", SwingConstants.CENTER);
        name.setFont(UITheme.font(Font.BOLD, 24));
        name.setForeground(Color.WHITE);
        JLabel desc = new JLabel("إدارة الامتحانات والدرجات والنتائج", SwingConstants.CENTER);
        desc.setFont(UITheme.font(Font.PLAIN, 14));
        desc.setForeground(new Color(0xC9, 0xDB, 0xEC));
        for (JComponent c : new JComponent[]{logo, name, desc}) c.setAlignmentX(Component.CENTER_ALIGNMENT);
        brandText.add(logo);
        brandText.add(Box.createVerticalStrut(16));
        brandText.add(name);
        brandText.add(Box.createVerticalStrut(6));
        brandText.add(desc);
        brand.add(brandText);

        // حقوق التصميم والتطوير أسفل الجزء الملون
        JLabel credit = UITheme.credit(Color.WHITE);
        credit.setFont(UITheme.font(Font.BOLD, 13));
        JLabel uni = new JLabel(UITheme.SCHOOL_NAME + " · 2026", SwingConstants.CENTER);
        uni.setFont(UITheme.font(Font.PLAIN, 11));
        uni.setForeground(new Color(0xC9, 0xDB, 0xEC));
        JLabel supervisor = UITheme.supervisor(Color.WHITE);
        supervisor.setFont(UITheme.font(Font.BOLD, 13));
        JPanel bottom = new JPanel(new GridLayout(3, 1, 0, 2));
        bottom.setOpaque(false);
        bottom.add(credit);
        bottom.add(supervisor);
        bottom.add(uni);
        GridBagConstraints bc = new GridBagConstraints();
        bc.gridy = 1;
        bc.insets = new Insets(40, 0, 0, 0);
        brand.add(bottom, bc);

        // نموذج الدخول
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(30, 40, 30, 40));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        g.anchor = GridBagConstraints.LINE_START;

        JLabel welcome = UITheme.title("مرحباً بك");
        g.gridy = 0; g.insets = new Insets(0, 0, 4, 0);
        form.add(welcome, g);
        g.gridy = 1; g.insets = new Insets(0, 0, 22, 0);
        form.add(UITheme.muted("أدخل بيانات حسابك للمتابعة"), g);

        g.gridy = 2; g.insets = new Insets(0, 0, 6, 0);
        JLabel lblRole = UITheme.label("نوع المستخدم");
        lblRole.setIcon(Icons.get("users", 18, UITheme.PRIMARY));
        form.add(lblRole, g);
        g.gridy = 3; g.insets = new Insets(0, 0, 12, 0);
        form.add(rolesBar, g);

        g.gridy = 4; g.insets = new Insets(0, 0, 6, 0);
        JLabel lblUser = UITheme.label("اسم المستخدم (اختر من القائمة)");
        lblUser.setIcon(Icons.get("user", 18, UITheme.PRIMARY));
        form.add(lblUser, g);
        g.gridy = 5; g.insets = new Insets(0, 0, 12, 0);
        form.add(cmbUser, g);

        g.gridy = 6; g.insets = new Insets(0, 0, 6, 0);
        JLabel lblPass = UITheme.label("كلمة المرور");
        lblPass.setIcon(Icons.get("password", 18, UITheme.PRIMARY));
        form.add(lblPass, g);
        g.gridy = 7; g.insets = new Insets(0, 0, 4, 0);
        form.add(txtPassword, g);
        g.gridy = 8; g.insets = new Insets(0, 0, 16, 0);
        chkShow.setOpaque(false);
        chkShow.setFont(UITheme.font(Font.PLAIN, 13));
        form.add(chkShow, g);

        g.gridy = 9; g.insets = new Insets(0, 0, 0, 0);
        form.add(btnLogin, g);

        root.add(form);
        root.add(brand);
        setContentPane(root);
        UITheme.rtl(root);

        // عرض الاسم الكامل والدور بجانب اسم المستخدم في القائمة
        cmbUser.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof UserAccount u) {
                    String name = u.fullName() == null || u.fullName().isBlank() ? "" : "  —  " + u.fullName();
                    setText(u.username() + name);
                    setIcon(Icons.get(u.role() == Role.TEACHER ? "teacher" : u.role() == Role.GUARDIAN ? "family"
                            : u.role() == Role.STUDENT ? "students" : "admin", 16, UITheme.PRIMARY));
                }
                setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
                return this;
            }
        });
        buildRoleChips();
        cmbUser.addActionListener(e -> txtPassword.requestFocusInWindow());
        chkShow.addActionListener(e -> txtPassword.setEchoChar(chkShow.isSelected() ? (char) 0 : '•'));
        txtPassword.setEchoChar('•');
        loadUsers();

        btnLogin.addActionListener(e -> doLogin());
        getRootPane().setDefaultButton(btnLogin); // Enter = دخول
    }

    // أزرار نوع المستخدم بأيقونات (الكل / مدير / معلم / طالب / ولي أمر)
    private void buildRoleChips() {
        rolesBar.setOpaque(false);
        ButtonGroup group = new ButtonGroup();
        Object[][] chips = {{null, "الكل", "users"}, {Role.ADMINISTRATOR, "مدير", "admin"},
                {Role.TEACHER, "معلم", "teacher"}, {Role.STUDENT, "طالب", "students"}, {Role.GUARDIAN, "ولي أمر", "family"}};
        java.util.List<JToggleButton> all = new ArrayList<>();
        for (Object[] c : chips) {
            JToggleButton b = new JToggleButton((String) c[1]);
            b.setUI(new javax.swing.plaf.basic.BasicToggleButtonUI());
            b.setFont(UITheme.font(Font.BOLD, 12));
            b.setFocusPainted(false);
            b.setVerticalTextPosition(SwingConstants.BOTTOM);
            b.setHorizontalTextPosition(SwingConstants.CENTER);
            b.setIconTextGap(4);
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.putClientProperty("icon", c[2]);
            b.addActionListener(e -> {
                selectedRole = (Role) c[0];
                for (JToggleButton x : all) styleChip(x);
                filterUsers();
            });
            group.add(b);
            all.add(b);
            rolesBar.add(b);
        }
        all.get(0).setSelected(true);
        for (JToggleButton x : all) styleChip(x);
    }

    private static void styleChip(JToggleButton b) {
        boolean on = b.isSelected();
        b.setBackground(on ? UITheme.PRIMARY : Color.WHITE);
        b.setForeground(on ? Color.WHITE : UITheme.TEXT);
        b.setIcon(on ? Icons.white((String) b.getClientProperty("icon"), 22)
                : Icons.get((String) b.getClientProperty("icon"), 22, UITheme.PRIMARY));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(on ? UITheme.PRIMARY : UITheme.BORDER, 1, true),
                new EmptyBorder(7, 2, 6, 2)));
    }

    // تحميل أسماء المستخدمين من جدول Users
    private void loadUsers() {
        try {
            allUsers = new UserService().getLoginList();
        } catch (ServiceException e) {
            allUsers = new ArrayList<>();
            SwingUtilities.invokeLater(() -> UITheme.error(this, "تعذر تحميل قائمة المستخدمين:\n" + e.getMessage()));
        }
        filterUsers();
    }

    // إظهار مستخدمي النوع المختار فقط
    private void filterUsers() {
        Role selected = selectedRole;
        cmbUser.removeAllItems();
        for (UserAccount u : allUsers) {
            if (selected == null || u.role() == selected) cmbUser.addItem(u);
        }
    }

    private void doLogin() {
        UserAccount selected = (UserAccount) cmbUser.getSelectedItem();
        if (selected == null) {
            UITheme.error(this, "الرجاء اختيار اسم المستخدم من القائمة");
            return;
        }
        String username = selected.username();
        String password = new String(txtPassword.getPassword());
        try {
            User user = authService.login(username, password);
            user.showDashboard(); // Polymorphism: كل نوع يطبع رسالته
            openDashboard(user);
            dispose();
        } catch (AuthenticationException ex) {
            UITheme.error(this, ex.getMessage());
            txtPassword.setText("");
            txtPassword.requestFocus();
        } catch (ServiceException ex) {
            UITheme.error(this, ex.getMessage());
        }
    }

    // فتح لوحة التحكم المناسبة حسب نوع المستخدم
    private void openDashboard(User user) {
        BaseDashboard dashboard;
        if (user instanceof Administrator) {
            dashboard = new AdminDashboard(user);
        } else if (user instanceof Teacher t) {
            dashboard = new TeacherDashboard(t);
        } else if (user instanceof Student s) {
            dashboard = new StudentDashboard(s);
        } else if (user instanceof Guardian) {
            dashboard = new GuardianDashboard(user);
        } else {
            throw new IllegalStateException("نوع مستخدم غير مدعوم");
        }
        dashboard.setVisible(true);
    }
}
