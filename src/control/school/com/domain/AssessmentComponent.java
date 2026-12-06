package control.school.com.domain;

/**
 * مكونات درجة المادة (Assessment Component) ودرجتها القصوى، المجموع = 100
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

    // تحويل القيمة المخزنة في عمود assessment_name إلى مكون (يرجع null إذا لم تُعرف)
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
