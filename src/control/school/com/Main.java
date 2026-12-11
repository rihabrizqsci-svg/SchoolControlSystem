package control.school.com;

import control.school.com.dao.DatabaseConnection;
import control.school.com.model.user.Administrator;
import control.school.com.model.user.Guardian;
import control.school.com.model.user.Student;
import control.school.com.model.user.Teacher;
import control.school.com.model.user.User;
import control.school.com.ui.common.LoginFrame;
import control.school.com.ui.common.UITheme;

import javax.swing.SwingUtilities;

/**
 * نقطة بداية البرنامج: يجرب الاتصال بقاعدة البيانات ثم يفتح شاشة تسجيل الدخول.
 *
 * <p>تنظيم الحزم (Packages):</p>
 * <ol>
 *   <li>{@code ui} — الشاشات (Swing) مقسمة حسب المستخدم: admin / teacher / student / guardian / message / common</li>
 *   <li>{@code service} — الخدمات وحالات الاستخدام، و {@code service.report} للتقارير</li>
 *   <li>{@code model} — كائنات النظام: user / academic / message / enums / exception / interfaces / report</li>
 *   <li>{@code dao} — واجهات الوصول للبيانات (Interfaces)، و {@code dao.impl} تنفيذها على SQL Server</li>
 * </ol>
 */
public class Main {

    /**
     * @param args غير مستخدمة
     */
    public static void main(String[] args) {
        // نعومة الخطوط: نترك جافا تستخدم إعدادات ويندوز (ClearType) فتظهر الحروف العربية متصلة وواضحة
        System.setProperty("swing.aatext", "true");

        // معالجة الأخطاء: أي خطأ غير متوقع في أي مكان يظهر للمستخدم في رسالة واضحة بدل توقف البرنامج
        Thread.setDefaultUncaughtExceptionHandler(Main::handleUnexpectedError);

        // تجربة الاتصال بقاعدة بيانات SQL Server (Singleton)
        String dbError = null;
        try {
            DatabaseConnection.getInstance().getConnection();
        } catch (Exception e) {
            dbError = e.getMessage();
            System.out.println("Database error: " + dbError);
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
        String connectionError = dbError;
        SwingUtilities.invokeLater(() -> {
            try {
                UITheme.init();
                LoginFrame login = new LoginFrame();
                login.setVisible(true);
                if (connectionError != null) {
                    UITheme.error(login, "تعذر الاتصال بقاعدة البيانات SchoolControlDB.\n"
                            + "تأكد أن SQL Server يعمل، ثم أعد تشغيل البرنامج.\n\n" + connectionError);
                }
            } catch (Exception e) {
                handleUnexpectedError(Thread.currentThread(), e);
            }
        });
    }

    /**
     * يعرض أي خطأ غير متوقع في رسالة، ويكتب تفاصيله في الكونسول للمطوّر.
     *
     * @param thread الخيط الذي حدث فيه الخطأ
     * @param error  الخطأ
     */
    private static void handleUnexpectedError(Thread thread, Throwable error) {
        System.out.println("Unexpected error in " + thread.getName() + ":");
        error.printStackTrace();
        String message = "حدث خطأ غير متوقع:\n" + error.getClass().getSimpleName()
                + (error.getMessage() == null ? "" : "\n" + error.getMessage());
        Runnable show = () -> {
            try {
                UITheme.error(null, message);
            } catch (Exception ignored) {
                // إذا فشل عرض الرسالة نفسها نكتفي بما كُتب في الكونسول
            }
        };
        if (SwingUtilities.isEventDispatchThread()) show.run();
        else SwingUtilities.invokeLater(show);
    }
}
