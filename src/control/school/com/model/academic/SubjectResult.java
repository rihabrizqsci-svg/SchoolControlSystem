package control.school.com.model.academic;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * نتيجة طالب في مادة واحدة بعد جمع مكوناتها حسب توزيع درجات الفصل.
 */
// OOP: Encapsulation — الدرجات مخزنة داخل الكلاس ولا تُعدّل إلا عبر putMark
public class SubjectResult {

    private final String subject;
    private final GradeScheme scheme;                          // توزيع درجات الفصل
    private final Map<String, Double> marks = new LinkedHashMap<>(); // اسم المكون ← الدرجة

    public SubjectResult(String subject, GradeScheme scheme) {
        this.subject = subject;
        this.scheme = scheme;
    }

    public void putMark(GradeComponent component, double mark) {
        marks.put(component.getName(), mark);
    }

    /** @return درجة المكون، أو {@code null} إذا لم تُرصد */
    public Double getMark(GradeComponent component) {
        return component == null ? null : marks.get(component.getName());
    }

    public String getSubject() {
        return subject;
    }

    /** @return مكونات الفصل الذي تتبع له هذه النتيجة */
    public List<GradeComponent> getComponents() {
        return scheme.getComponents();
    }

    public GradeScheme getScheme() {
        return scheme;
    }

    public double getTotal() {
        double total = 0;
        for (double m : marks.values()) total += m;
        return total;
    }

    /** @return {@code true} إذا رُصدت درجات كل مكونات الفصل */
    public boolean isComplete() {
        for (GradeComponent c : scheme.getComponents()) {
            if (!marks.containsKey(c.getName())) return false;
        }
        return true;
    }

    public String getBand() {
        return ResultCalculator.gradeBand(this); // يستدعي النسخة المحمّلة (Overloading)
    }

    public boolean isPassed() {
        return ResultCalculator.isPassed(this);
    }
}
