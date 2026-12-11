package control.school.com.model.enums;

/**
 * التوزيع الافتراضي لدرجة المادة (المجموع = 100).
 * <p>يُستخدم فقط عند إنشاء توزيع جديد لفصل لم يحدد له المدير توزيعاً، وللتعرف على
 * الأسماء القديمة المخزنة في جدول الدرجات (COURSEWORK / MIDTERM / FINAL).
 * أما التوزيع الفعلي لكل فصل فيحدده المدير من صفحة "توزيع الدرجات"
 * ({@link control.school.com.model.academic.GradeScheme}).</p>
 */
public enum AssessmentComponent {
    COURSEWORK("أعمال السنة", 20),
    MIDTERM("الامتحان النصفي", 30),
    FINAL("الامتحان النهائي", 50);

    private final String arabic;
    private final int maxMark;

    AssessmentComponent(String arabic, int maxMark) {
        this.arabic = arabic;
        this.maxMark = maxMark;
    }

    public String getArabic() {
        return arabic;
    }

    public int getMaxMark() {
        return maxMark;
    }

    /**
     * يحول القيمة القديمة المخزنة في عمود assessment_name إلى مكون.
     *
     * @return المكون، أو {@code null} إذا لم تُعرف
     */
    public static AssessmentComponent fromDb(String value) {
        if (value == null) return null;
        String v = value.trim();
        for (AssessmentComponent c : values()) {
            if (c.name().equalsIgnoreCase(v) || c.arabic.equals(v)) return c;
        }
        String low = v.toLowerCase();
        if (low.contains("mid")) return MIDTERM;
        if (low.contains("final")) return FINAL;
        if (low.contains("course") || low.contains("work")) return COURSEWORK;
        return null;
    }

    @Override
    public String toString() {
        return arabic + " (" + maxMark + ")";
    }
}
