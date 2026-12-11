package control.school.com.model.academic;

import control.school.com.model.user.Student;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * شهادة نتيجة طالب في فصل دراسي: بياناته، ونتيجته في كل مادة، والمجموع والنسبة والتقدير العام،
 * وترتيبه في الصف.
 * <p>كل الحسابات داخل الكلاس نفسه (Encapsulation) اعتماداً على {@link ResultCalculator}.</p>
 */
// OOP: Interface — Certificate يطبق الواجهة CertificateData
public class Certificate implements CertificateData {

    private final Student student;
    private final List<SubjectResult> results;
    private final Term term;
    private final GradeScheme scheme;   // توزيع درجات الفصل (أعمدة الشهادة)
    private final LocalDate issueDate;
    private int rank;        // الترتيب في الصف (0 = غير محسوب)
    private int classSize;   // عدد طلاب الصف

    public Certificate(Student student, List<SubjectResult> results, Term term, GradeScheme scheme, LocalDate issueDate) {
        this.student = student;
        this.results = new ArrayList<>(results);
        this.term = term;
        this.scheme = scheme;
        this.issueDate = issueDate;
    }

    /** @return مجموع درجات كل المواد */
    @Override
    public double getTotal() {
        double total = 0;
        for (SubjectResult r : results) total += r.getTotal();
        return total;
    }

    /** @return المجموع الأقصى (100 لكل مادة) */
    @Override
    public int getMaxTotal() {
        return results.size() * 100;
    }

    /** @return النسبة المئوية (0 إلى 100) */
    @Override
    public double getPercentage() {
        return results.isEmpty() ? 0 : getTotal() * 100.0 / getMaxTotal();
    }

    /** @return {@code true} إذا كانت كل المواد مكتملة الدرجات */
    @Override
    public boolean isComplete() {
        if (results.isEmpty()) return false;
        for (SubjectResult r : results) {
            if (!r.isComplete()) return false;
        }
        return true;
    }

    /** @return {@code true} إذا نجح الطالب في كل المواد */
    @Override
    public boolean isPassed() {
        return isComplete() && ResultCalculator.overallPassed(results);
    }

    /** @return التقدير العام حسب النسبة */
    @Override
    public String getBand() {
        return results.isEmpty() ? "—" : ResultCalculator.gradeBand(getPercentage());
    }

    /** @return النتيجة النهائية كنص */
    @Override
    public String getResultText() {
        if (results.isEmpty()) return "لا توجد درجات معتمدة";
        if (!isComplete()) return "غير مكتملة";
        return isPassed() ? "ناجح" : "راسب";
    }

    /** @return أسماء المواد التي رسب فيها الطالب */
    @Override
    public List<String> getFailedSubjects() {
        List<String> list = new ArrayList<>();
        for (SubjectResult r : results) {
            if (r.isComplete() && !r.isPassed()) list.add(r.getSubject());
        }
        return list;
    }

    @Override public Student getStudent() { return student; }
    public List<SubjectResult> getResults() { return new ArrayList<>(results); }
    public Term getTerm() { return term; }
    @Override public String getAcademicYear() { return term.yearName(); }
    public String getTermName() { return term.name(); }
    @Override public String getPeriodName() { return term.name(); }
    @Override public LocalDate getIssueDate() { return issueDate; }
    @Override public int getRank() { return rank; }
    @Override public int getClassSize() { return classSize; }

    @Override
    public void setRank(int rank, int classSize) {
        this.rank = rank;
        this.classSize = classSize;
    }

    // الأعمدة تُبنى من توزيع درجات الفصل: المادة، ثم كل مكون، ثم المجموع والتقدير والحالة
    @Override
    public String[] getColumns() {
        List<String> cols = new ArrayList<>();
        cols.add("المادة");
        for (GradeComponent c : scheme.getComponents()) cols.add(c.getName() + "\n(" + c.getMaxMarkText() + ")");
        cols.add("المجموع\n(100)");
        cols.add("التقدير");
        cols.add("الحالة");
        return cols.toArray(new String[0]);
    }

    @Override
    public List<String[]> getRows() {
        List<String[]> rows = new ArrayList<>();
        for (SubjectResult r : results) {
            String status = !r.isComplete() ? "غير مكتملة" : (r.isPassed() ? "ناجح" : "راسب");
            List<String> row = new ArrayList<>();
            row.add(r.getSubject());
            for (GradeComponent c : scheme.getComponents()) row.add(CertificateData.fmt(r.getMark(c)));
            row.add(CertificateData.fmt(r.getTotal()));
            row.add(r.getBand());
            row.add(status);
            rows.add(row.toArray(new String[0]));
        }
        return rows;
    }

    @Override
    public int getTotalColumn() {
        return scheme.size() + 1; // بعد عمود المادة وأعمدة المكونات
    }

    @Override
    public java.util.Map<String, Double> getSubjectTotals() {
        java.util.Map<String, Double> map = new java.util.LinkedHashMap<>();
        for (SubjectResult r : results) map.put(r.getSubject(), r.getTotal());
        return map;
    }

    @Override
    public int getSubjectCount() {
        return results.size();
    }
}
