package control.school.com.model.academic;

/**
 * نتيجة مادة في العام الدراسي كله: مجموع الفصل الأول ومجموع الفصل الثاني والمعدل النهائي.
 * <p>المعدل النهائي = (الفصل الأول + الفصل الثاني) ÷ 2، والنجاح إذا كان المعدل 50 فأكثر.</p>
 */
public class AnnualResult {

    private final String subject;
    private final SubjectResult term1;   // قد تكون null
    private final SubjectResult term2;   // قد تكون null

    public AnnualResult(String subject, SubjectResult term1, SubjectResult term2) {
        this.subject = subject;
        this.term1 = term1;
        this.term2 = term2;
    }

    public String getSubject() {
        return subject;
    }

    /** @return مجموع الفصل الأول، أو {@code null} */
    public Double getTerm1() {
        return term1 == null ? null : term1.getTotal();
    }

    /** @return مجموع الفصل الثاني، أو {@code null} */
    public Double getTerm2() {
        return term2 == null ? null : term2.getTotal();
    }

    /** @return {@code true} إذا اكتملت درجات الفصلين */
    public boolean isComplete() {
        return term1 != null && term2 != null && term1.isComplete() && term2.isComplete();
    }

    /** @return المعدل النهائي (أو مجموع الفصل المتوفر إذا لم يكتمل الآخر) */
    public double getFinal() {
        if (term1 != null && term2 != null) return (term1.getTotal() + term2.getTotal()) / 2.0;
        return term1 != null ? term1.getTotal() : term2 != null ? term2.getTotal() : 0;
    }

    public boolean isPassed() {
        return isComplete() && getFinal() >= ResultCalculator.PASS_MARK;
    }

    public String getBand() {
        return ResultCalculator.gradeBand(getFinal());
    }
}
