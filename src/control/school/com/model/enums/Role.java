package control.school.com.model.enums;

import control.school.com.model.user.Administrator;

/**
 * أدوار المستخدمين في النظام.
 * <p>تُخزن في قاعدة البيانات بالاسم الإنجليزي ({@link #getDbValue()}) وتُعرض بالعربي ({@link #getArabic()}).</p>
 */
public enum Role {
    ADMINISTRATOR("Administrator", "مدير"),
    TEACHER("Teacher", "معلم"),
    STUDENT("Student", "طالب"),
    GUARDIAN("Guardian", "ولي أمر");

    private final String dbValue;
    private final String arabic;

    Role(String dbValue, String arabic) {
        this.dbValue = dbValue;
        this.arabic = arabic;
    }

    /** @return القيمة المخزنة في عمود {@code role} */
    public String getDbValue() {
        return dbValue;
    }

    /** @return اسم الدور بالعربي */
    public String getArabic() {
        return arabic;
    }

    /**
     * يحول قيمة عمود {@code role} إلى دور، مهما كانت طريقة كتابتها
     * (مثل admin أو Administrator أو مدير).
     *
     * @param value القيمة المخزنة
     * @return الدور المطابق، أو {@code null} إذا لم تُعرف القيمة
     */
    public static Role fromDb(String value) {
        String r = value == null ? "" : value.trim().toLowerCase();
        if (r.contains("admin") || r.contains("مدير")) return ADMINISTRATOR;
        if (r.contains("teach") || r.contains("معلم")) return TEACHER;
        if (r.contains("guard") || r.contains("parent") || r.contains("ولي")) return GUARDIAN;
        if (r.contains("stud") || r.contains("طالب")) return STUDENT;
        return null;
    }

    @Override
    public String toString() {
        return arabic;
    }
}
