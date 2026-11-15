package control.school.com;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// منطق حساب النتائج: تقديرات (Grade Bands) وقواعد النجاح (Success Rules)
public class ResultCalculator {

    public static final double PASS_MARK = 50;

    // تقديرات الدرجات حسب المجموع من 100
    public static String gradeBand(double total) {
        if (total >= 85) return "ممتاز";
        if (total >= 75) return "جيد جداً";
        if (total >= 65) return "جيد";
        if (total >= PASS_MARK) return "مقبول";
        return "ضعيف";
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

    public static boolean overallPassed(List<SubjectResult> results) {
        if (results.isEmpty()) return false;
        for (SubjectResult r : results) {
            if (!r.isPassed()) return false;
        }
        return true;
    }
}
