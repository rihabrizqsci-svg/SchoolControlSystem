package control.school.com.model.enums;

/**
 * حالات الحضور: تُخزن في قاعدة البيانات بالاسم الإنجليزي وتُعرض بالعربي
 */
public enum AttendanceStatus {
    PRESENT("حاضر"),
    ABSENT("غائب"),
    LATE("متأخر");

    private final String arabic;

    AttendanceStatus(String arabic) {
        this.arabic = arabic;
    }

    public String getArabic() {
        return arabic;
    }

    @Override
    public String toString() {
        return arabic;
    }
}
