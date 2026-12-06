package control.school.com.domain;

import java.util.EnumMap;
import java.util.Map;

/**
 * نتيجة طالب في مادة واحدة بعد جمع مكوناتها
 */
public class SubjectResult {
    private final String subject;
    private final Map<AssessmentComponent, Double> marks = new EnumMap<>(AssessmentComponent.class);

    public SubjectResult(String subject) {
        this.subject = subject;
    }

    public void putMark(AssessmentComponent component, double mark) {
        marks.put(component, mark);
    }

    public Double getMark(AssessmentComponent component) {
        return marks.get(component);
    }

    public String getSubject() {
        return subject;
    }

    public double getTotal() {
        double total = 0;
        for (double m : marks.values()) total += m;
        return total;
    }

    public boolean isComplete() {
        return marks.size() == AssessmentComponent.values().length;
    }

    public String getBand() {
        return ResultCalculator.gradeBand(this); // يستدعي النسخة المحمّلة (Overloading)
    }

    public boolean isPassed() {
        return ResultCalculator.isPassed(this);
    }
}
