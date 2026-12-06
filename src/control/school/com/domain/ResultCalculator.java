package control.school.com.domain;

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

    // قاعدة النجاح: المجموع 50 فأكثر ودرجة النهائي لا تقل عن 40% من درجته
    public static boolean isPassed(SubjectResult r) {
        Double fin = r.getMark(AssessmentComponent.FINAL);
        boolean finalOk = fin != null && fin >= AssessmentComponent.FINAL.getMaxMark() * 0.4;
        return r.getTotal() >= PASS_MARK && finalOk;
    }

    // تجميع درجات الطالب حسب المادة
    public static List<SubjectResult> calculate(List<GradeRecord> grades) {
        Map<String, SubjectResult> bySubject = new LinkedHashMap<>();
        for (GradeRecord g : grades) {
            bySubject.computeIfAbsent(g.subject(), SubjectResult::new).putMark(g.component(), g.mark());
        }
        return new ArrayList<>(bySubject.values());
    }

    /**
     * يجمع درجات عدة طلاب: لكل رقم قيد قائمة نتائجه في المواد.
     *
     * @param grades درجات معتمدة لأي عدد من الطلاب
     * @return رقم القيد ← نتائج المواد
     */
    public static Map<String, List<SubjectResult>> calculateByStudent(List<GradeRecord> grades) {
        Map<String, List<GradeRecord>> byStudent = new LinkedHashMap<>();
        for (GradeRecord g : grades) {
            byStudent.computeIfAbsent(g.studentId(), k -> new ArrayList<>()).add(g);
        }
        Map<String, List<SubjectResult>> result = new LinkedHashMap<>();
        for (Map.Entry<String, List<GradeRecord>> e : byStudent.entrySet()) {
            result.put(e.getKey(), calculate(e.getValue()));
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
