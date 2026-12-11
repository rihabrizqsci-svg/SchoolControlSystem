package control.school.com.model.academic;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * منطق حساب النتائج: تقديرات (Grade Bands) وقواعد النجاح (Success Rules)
 */
public class ResultCalculator {

    public static final double PASS_MARK = 50;

    // تقديرات الدرجات حسب المجموع من 100
    // OOP: Overloading (Method) — gradeBand بمعامل double، ونسخة ثانية بمعامل SubjectResult
    public static String gradeBand(double total) {
        if (total >= 85) return "ممتاز";
        if (total >= 75) return "جيد جداً";
        if (total >= 65) return "جيد";
        if (total >= PASS_MARK) return "مقبول";
        return "ضعيف";
    }

    /**
     * نسخة محمّلة (Overloaded) من {@link #gradeBand(double)} تقبل نتيجة مادة كاملة.
     *
     * @param result نتيجة الطالب في مادة
     * @return التقدير
     */
    // OOP: Overloading (Method) — نفس الاسم gradeBand لكن بمعامل من نوع مختلف
    public static String gradeBand(SubjectResult result) {
        return gradeBand(result.getTotal());
    }

    /** نسبة درجة الامتحان النهائي المطلوبة للنجاح (40%) */
    public static final double FINAL_MIN_RATIO = 0.4;

    // قاعدة النجاح: المجموع 50 فأكثر، ودرجة النهائي (إن وُجد في توزيع الفصل) لا تقل عن 40% من درجته
    public static boolean isPassed(SubjectResult r) {
        GradeComponent finalExam = r.getScheme().getFinal();
        boolean finalOk = true;
        if (finalExam != null) {
            Double fin = r.getMark(finalExam);
            finalOk = fin != null && fin >= finalExam.getMaxMark() * FINAL_MIN_RATIO;
        }
        return r.getTotal() >= PASS_MARK && finalOk;
    }

    /**
     * تجميع درجات الطالب حسب المادة.
     *
     * @param grades درجات طالب واحد
     * @param scheme توزيع درجات الفصل
     * @return نتيجة كل مادة
     */
    public static List<SubjectResult> calculate(List<GradeRecord> grades, GradeScheme scheme) {
        Map<String, SubjectResult> bySubject = new LinkedHashMap<>();
        for (GradeRecord g : grades) {
            bySubject.computeIfAbsent(g.subject(), name -> new SubjectResult(name, scheme)).putMark(g.component(), g.mark());
        }
        return new ArrayList<>(bySubject.values());
    }

    /**
     * يجمع درجات عدة طلاب: لكل رقم قيد قائمة نتائجه في المواد.
     *
     * @param grades درجات معتمدة لأي عدد من الطلاب
     * @param scheme توزيع درجات الفصل
     * @return رقم القيد ← نتائج المواد
     */
    public static Map<String, List<SubjectResult>> calculateByStudent(List<GradeRecord> grades, GradeScheme scheme) {
        Map<String, List<GradeRecord>> byStudent = new LinkedHashMap<>();
        for (GradeRecord g : grades) {
            byStudent.computeIfAbsent(g.studentId(), k -> new ArrayList<>()).add(g);
        }
        Map<String, List<SubjectResult>> result = new LinkedHashMap<>();
        for (Map.Entry<String, List<GradeRecord>> e : byStudent.entrySet()) {
            result.put(e.getKey(), calculate(e.getValue(), scheme));
        }
        return result;
    }

    /**
     * @param results نتائج الطالب في المواد
     * @return {@code true} إذا كانت كل المواد مكتملة وناجح فيها
     */
    public static boolean overallPassed(List<SubjectResult> results) {
        if (results.isEmpty()) return false;
        for (SubjectResult r : results) {
            if (!r.isPassed()) return false;
        }
        return true;
    }
}
