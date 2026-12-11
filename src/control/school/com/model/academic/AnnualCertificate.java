package control.school.com.model.academic;

import control.school.com.model.user.Student;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * الشهادة النهائية للعام الدراسي: تجمع الفصل الأول والفصل الثاني لكل مادة، والمعدل النهائي.
 */
// OOP: Interface — AnnualCertificate يطبق الواجهة CertificateData مثل Certificate
public class AnnualCertificate implements CertificateData {

    private final Student student;
    private final List<AnnualResult> results;
    private final String academicYear;
    private final LocalDate issueDate;
    private int rank;
    private int classSize;

    public AnnualCertificate(Student student, List<AnnualResult> results, String academicYear, LocalDate issueDate) {
        this.student = student;
        this.results = new ArrayList<>(results);
        this.academicYear = academicYear;
        this.issueDate = issueDate;
    }

    /** @return نتائج المواد (نسخة) */
    public List<AnnualResult> getResults() {
        return new ArrayList<>(results);
    }

    @Override public Student getStudent() { return student; }
    @Override public String getPeriodName() { return "النتيجة النهائية للعام"; }
    @Override public String getAcademicYear() { return academicYear; }
    @Override public LocalDate getIssueDate() { return issueDate; }
    @Override public int getRank() { return rank; }
    @Override public int getClassSize() { return classSize; }

    @Override
    public void setRank(int rank, int classSize) {
        this.rank = rank;
        this.classSize = classSize;
    }

    @Override
    public String[] getColumns() {
        return new String[]{"المادة", "الفصل الأول\n(100)", "الفصل الثاني\n(100)", "المعدل النهائي\n(100)", "التقدير", "الحالة"};
    }

    @Override
    public List<String[]> getRows() {
        List<String[]> rows = new ArrayList<>();
        for (AnnualResult r : results) {
            String status = !r.isComplete() ? "غير مكتملة" : (r.isPassed() ? "ناجح" : "راسب");
            rows.add(new String[]{r.getSubject(), CertificateData.fmt(r.getTerm1()), CertificateData.fmt(r.getTerm2()),
                    CertificateData.fmt(r.getFinal()), r.getBand(), status});
        }
        return rows;
    }

    @Override
    public int getTotalColumn() {
        return 3;
    }

    @Override
    public Map<String, Double> getSubjectTotals() {
        Map<String, Double> map = new LinkedHashMap<>();
        for (AnnualResult r : results) map.put(r.getSubject(), r.getFinal());
        return map;
    }

    @Override
    public int getSubjectCount() {
        return results.size();
    }

    @Override
    public double getTotal() {
        double t = 0;
        for (AnnualResult r : results) t += r.getFinal();
        return t;
    }

    @Override
    public int getMaxTotal() {
        return results.size() * 100;
    }

    @Override
    public double getPercentage() {
        return results.isEmpty() ? 0 : getTotal() * 100.0 / getMaxTotal();
    }

    @Override
    public boolean isComplete() {
        if (results.isEmpty()) return false;
        for (AnnualResult r : results) if (!r.isComplete()) return false;
        return true;
    }

    @Override
    public boolean isPassed() {
        if (!isComplete()) return false;
        for (AnnualResult r : results) if (!r.isPassed()) return false;
        return true;
    }

    @Override
    public String getBand() {
        return results.isEmpty() ? "—" : ResultCalculator.gradeBand(getPercentage());
    }

    @Override
    public String getResultText() {
        if (results.isEmpty()) return "لا توجد درجات معتمدة";
        if (!isComplete()) return "غير مكتملة";
        return isPassed() ? "ناجح" : "راسب";
    }

    @Override
    public List<String> getFailedSubjects() {
        List<String> list = new ArrayList<>();
        for (AnnualResult r : results) if (r.isComplete() && !r.isPassed()) list.add(r.getSubject());
        return list;
    }
}
