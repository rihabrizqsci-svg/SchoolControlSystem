package control.school.com.model.academic;

import control.school.com.model.user.Student;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * واجهة (Interface) لأي شهادة تُعرض وتُطبع وتُصدّر إلى Excel.
 * <p>يطبقها نوعان: {@link Certificate} (شهادة فصل دراسي) و {@link AnnualCertificate}
 * (الشهادة النهائية للعام = الفصلان معاً). المعاينة والطباعة والتصدير تتعامل مع الواجهة فقط
 * فتعمل مع النوعين دون تغيير (Polymorphism).</p>
 */
// OOP: Interface + Polymorphism — Certificate و AnnualCertificate يطبقانها
public interface CertificateData {

    /** @return الطالب */
    Student getStudent();

    /** @return اسم الفترة، مثل "الفصل الأول" أو "النتيجة النهائية للعام" */
    String getPeriodName();

    /** @return العام الدراسي، مثل 2026/2027 */
    String getAcademicYear();

    /** @return تاريخ الإصدار */
    LocalDate getIssueDate();

    /** @return أسماء أعمدة جدول المواد (الأول اسم المادة والأخير الحالة؛ \n لسطر ثانٍ) */
    String[] getColumns();

    /** @return صفوف جدول المواد كنصوص بنفس ترتيب الأعمدة */
    List<String[]> getRows();

    /** @return رقم العمود الذي فيه المجموع/المعدل (يُكتب بخط عريض) */
    int getTotalColumn();

    /** @return الدرجة النهائية لكل مادة (لكشف نتائج الصف) */
    Map<String, Double> getSubjectTotals();

    /** @return عدد المواد */
    int getSubjectCount();

    double getTotal();

    int getMaxTotal();

    /** @return النسبة المئوية من 0 إلى 100 */
    double getPercentage();

    String getBand();

    String getResultText();

    boolean isComplete();

    boolean isPassed();

    List<String> getFailedSubjects();

    int getRank();

    int getClassSize();

    /** يحدد ترتيب الطالب في صفه. */
    void setRank(int rank, int classSize);

    /** @return صيغة رقم للعرض: بدون كسور إذا كان صحيحاً */
    static String fmt(Double v) {
        if (v == null) return "—";
        return v == Math.rint(v) ? String.valueOf(v.longValue()) : String.format(java.util.Locale.ROOT, "%.1f", v);
    }
}
