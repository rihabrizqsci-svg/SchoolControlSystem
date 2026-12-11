package control.school.com.service;

import control.school.com.model.user.User;

/**
 * الجلسة الحالية: المستخدم الذي سجل الدخول (يُستخدم في سجل العمليات).
 */
public final class Session {

    private static User current;

    private Session() {
    }

    /** يبدأ الجلسة بعد تسجيل الدخول. */
    static void start(User user) {
        current = user;
    }

    /** ينهي الجلسة عند تسجيل الخروج. */
    public static void end() {
        AuditService.log("تسجيل خروج", "");
        current = null;
    }

    /** @return المستخدم الحالي، أو {@code null} */
    public static User getUser() {
        return current;
    }

    /** @return اسم المستخدم الحالي، أو "النظام" */
    public static String username() {
        return current == null ? "النظام" : current.getUsername();
    }
}
