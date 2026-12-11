package control.school.com.ui.certificate;

import control.school.com.model.academic.CertificateData;
import control.school.com.model.academic.Term;
import control.school.com.model.exception.ServiceException;
import control.school.com.model.user.Student;
import control.school.com.service.CertificateService;

/**
 * نوع الشهادة المطلوبة: شهادة فصل دراسي، أو الشهادة النهائية للعام (الفصلان معاً).
 */
public enum CertificateType {
    TERM("شهادة الفصل المختار"),
    ANNUAL("الشهادة النهائية للعام");

    private final String arabic;

    CertificateType(String arabic) {
        this.arabic = arabic;
    }

    @Override
    public String toString() {
        return arabic;
    }

    /**
     * يجهز شهادة طالب حسب النوع.
     *
     * @param student الطالب
     * @param term    الفصل المختار (للشهادة السنوية نأخذ منه السنة)
     */
    public CertificateData build(Student student, Term term) throws ServiceException {
        CertificateService s = new CertificateService();
        return this == ANNUAL ? s.getAnnualCertificate(student, term) : s.getCertificate(student, term);
    }

    /** يجهز شهادات صف كامل حسب النوع. */
    public java.util.List<CertificateData> buildClass(String className, Term term) throws ServiceException {
        CertificateService s = new CertificateService();
        return new java.util.ArrayList<>(this == ANNUAL ? s.getAnnualClassCertificates(className, term)
                : s.getClassCertificates(className, term));
    }
}
