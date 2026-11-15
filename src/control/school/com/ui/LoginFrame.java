package control.school.com.ui;

import control.school.com.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;

// شاشة تسجيل الدخول (Use Case 1: Login)
public class LoginFrame extends JFrame {

    private final JTextField txtUsername = UITheme.field(20);
    private final JPasswordField txtPassword = UITheme.passwordField(20);
    private final JButton btnLogin = UITheme.button("تسجيل الدخول", UITheme.PRIMARY);
    private final UserDAO userDAO = new UserDAO();

    public LoginFrame() {
        setTitle("تسجيل الدخول - School Control System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(820, 500);
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridLayout(1, 2));

        // الجزء الملون (الهوية)
        JPanel brand = new JPanel(new GridBagLayout());
        brand.setBackground(UITheme.PRIMARY);
        JPanel brandText = new JPanel(new GridLayout(0, 1, 0, 8));
        brandText.setOpaque(false);
        JLabel logo = new JLabel("SCS", SwingConstants.CENTER);
        logo.setFont(UITheme.font(Font.BOLD, 54));
        logo.setForeground(Color.WHITE);
        JLabel name = new JLabel("نظام الكنترول المدرسي", SwingConstants.CENTER);
        name.setFont(UITheme.font(Font.BOLD, 24));
        name.setForeground(Color.WHITE);
        JLabel desc = new JLabel("إدارة الامتحانات والدرجات والنتائج", SwingConstants.CENTER);
        desc.setFont(UITheme.font(Font.PLAIN, 14));
        desc.setForeground(new Color(0xC9, 0xDB, 0xEC));
        brandText.add(logo);
        brandText.add(name);
        brandText.add(desc);
        brand.add(brandText);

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
        form.add(UITheme.label("اسم المستخدم"), g);
        g.gridy = 3; g.insets = new Insets(0, 0, 14, 0);
        form.add(txtUsername, g);

        g.gridy = 4; g.insets = new Insets(0, 0, 6, 0);
        form.add(UITheme.label("كلمة المرور"), g);
        g.gridy = 5; g.insets = new Insets(0, 0, 22, 0);
        form.add(txtPassword, g);

        g.gridy = 6; g.insets = new Insets(0, 0, 0, 0);
        form.add(btnLogin, g);

        root.add(form);
        root.add(brand);
        setContentPane(root);
        UITheme.rtl(root);

        btnLogin.addActionListener(e -> doLogin());
        getRootPane().setDefaultButton(btnLogin); // Enter = دخول
    }

    private void doLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        try {
            User user = userDAO.login(username, password);
            user.showDashboard(); // Polymorphism: كل نوع يطبع رسالته
            openDashboard(user);
            dispose();
        } catch (AuthenticationException ex) {
            UITheme.error(this, ex.getMessage());
            txtPassword.setText("");
            txtPassword.requestFocus();
        } catch (SQLException ex) {
            UITheme.error(this, ex.getMessage());
        }
    }

    // فتح لوحة التحكم المناسبة حسب نوع المستخدم
    private void openDashboard(User user) {
        BaseDashboard dashboard;
        if (user instanceof Administrator) {
            dashboard = new AdminDashboard(user);
        } else if (user instanceof Teacher) {
            dashboard = new TeacherDashboard(user);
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
