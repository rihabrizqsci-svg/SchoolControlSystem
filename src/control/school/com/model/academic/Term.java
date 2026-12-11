package control.school.com.model.academic;

import java.time.LocalDate;

/**
 * فصل دراسي (الفصل الأول أو الفصل الثاني) داخل سنة دراسية.
 * <p>الدرجات والحضور والشهادات تُسجل لكل فصل على حدة.</p>
 *
 * @param id        رقم الفصل
 * @param yearId    رقم السنة الدراسية
 * @param yearName  اسم السنة الدراسية (مثل 2026/2027)
 * @param termNo    رقم الفصل: 1 أو 2
 * @param startDate بداية الفصل (اختياري)
 * @param endDate   نهاية الفصل (اختياري)
 * @param current   {@code true} إذا كان الفصل الحالي
 */
public record Term(int id, int yearId, String yearName, int termNo, LocalDate startDate, LocalDate endDate,
                   boolean current) {

    /** @param termNo رقم الفصل @return اسم الفصل بالعربي */
    public static String termName(int termNo) {
        return termNo == 1 ? "الفصل الأول" : termNo == 2 ? "الفصل الثاني" : "الفصل " + termNo;
    }

    /** @return اسم الفصل مثل "الفصل الأول" */
    public String name() {
        return termName(termNo);
    }

    /** @return الاسم الكامل مثل "الفصل الأول — 2026/2027" */
    public String fullName() {
        return name() + " — " + yearName;
    }

    /** @return {@code true} إذا كان التاريخ داخل مدة الفصل (إذا كانت المدة محددة) */
    public boolean contains(LocalDate date) {
        return startDate != null && endDate != null && !date.isBefore(startDate) && !date.isAfter(endDate);
    }

    @Override
    public String toString() {
        return fullName() + (current ? "  ★" : "");
    }
}
