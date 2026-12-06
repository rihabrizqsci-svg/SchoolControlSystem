package control.school.com;

import control.school.com.dataaccess.DatabaseConnection;
import control.school.com.domain.*;
import control.school.com.presentation.LoginFrame;
import control.school.com.presentation.UITheme;

import javax.swing.SwingUtilities;

/**
 * نقطة بداية البرنامج: يجرب الاتصال بقاعدة البيانات ثم يفتح شاشة تسجيل الدخول.
 *
 * <p>معمارية الطبقات الأربع:</p>
 * <ol>
 *   <li>{@code presentation} — الشاشات (Swing)</li>
 *   <li>{@code application} — الخدمات وحالات الاستخدام والتقارير</li>
 *   <li>{@code domain} — كائنات النظام وقواعد العمل</li>
 *   <li>{@code dataaccess} — الاتصال بقاعدة البيانات و DAOs</li>
 * </ol>
 */
public class Main {

    /**
     * @param args غير مستخدمة
     */
    public static void main(String[] args) {
        try {
            // تجربة الاتصال بقاعدة بيانات SQL Server (Singleton)
            DatabaseConnection.getInstance().getConnection();
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        // إغلاق الاتصال المشترك عند الخروج من البرنامج
        Runtime.getRuntime().addShutdownHook(new Thread(() -> DatabaseConnection.getInstance().close()));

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
