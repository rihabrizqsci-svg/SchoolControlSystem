package control.school.com;

import control.school.com.ui.LoginFrame;
import control.school.com.ui.UITheme;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        try {
            // سطر تجربة الاتصال بقاعدة بيانات SQL Server
            DatabaseConnection.getConnection().close();
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }

        // مثال Polymorphism على الكونسول
        User admin = new Administrator("admin_user", "admin123", 1);
        User teacher = new Teacher("teacher_user", "teach123", "Computer Science");
        User student = new Student("student_user", "stud123", "ST-2026-001");
        User guardian = new Guardian("guardian_user", "guard123", "Guardian Name");
        for (User u : new User[]{admin, teacher, student, guardian}) {
            u.showDashboard();
        }

        // تشغيل الواجهة الرسومية: شاشة تسجيل الدخول
        SwingUtilities.invokeLater(() -> {
            UITheme.init();
            new LoginFrame().setVisible(true);
        });
    }
}
