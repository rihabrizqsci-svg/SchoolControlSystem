package control.school.com.presentation;

import control.school.com.application.*;
import control.school.com.domain.*;


import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * شاشة تسجيل الدخول (Use Case 1: Login)
 */
public class LoginFrame extends JFrame {

    private final JTextField txtUsername = UITheme.field(20);
    private final JPasswordField txtPassword = UITheme.passwordField(20);
    private final JButton btnLogin = UITheme.button("تسجيل الدخول", UITheme.PRIMARY, "login");
    private final AuthService authService = new AuthService();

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
        JPanel brandText = new JPanel();
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        brandText.setOpaque(false);
        // شعار الجامعة داخل دائرة بيضاء
        JLabel logo = new JLabel(Icons.onCircle("omu_logo", 150, Color.WHITE), SwingConstants.CENTER);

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
        JLabel uni = new JLabel("جامعة عمر المختار · 2026", SwingConstants.CENTER);
        uni.setFont(UITheme.font(Font.PLAIN, 11));
        uni.setForeground(new Color(0xC9, 0xDB, 0xEC));
        JPanel bottom = new JPanel(new GridLayout(2, 1, 0, 2));
        bottom.setOpaque(false);
        bottom.add(credit);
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
        JLabel lblUser = UITheme.label("اسم المستخدم");
        lblUser.setIcon(Icons.get("user", 18));
        form.add(lblUser, g);
        g.gridy = 3; g.insets = new Insets(0, 0, 14, 0);
        form.add(txtUsername, g);

        g.gridy = 4; g.insets = new Insets(0, 0, 6, 0);
        JLabel lblPass = UITheme.label("كلمة المرور");
        lblPass.setIcon(Icons.get("password", 18));
        form.add(lblPass, g);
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
