package control.school.com.service;

import control.school.com.dao.DAOFactory;
import control.school.com.dao.GradeDAO;
import control.school.com.dao.StudentDAO;
import control.school.com.model.academic.AnnualCertificate;
import control.school.com.model.academic.AnnualResult;
import control.school.com.model.academic.Certificate;
import control.school.com.model.academic.CertificateData;
import control.school.com.model.academic.GradeScheme;
import control.school.com.model.academic.ResultCalculator;
import control.school.com.model.academic.SubjectResult;
import control.school.com.model.academic.Term;
import control.school.com.model.exception.ServiceException;
import control.school.com.model.user.Student;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * خدمة شهادات الطلاب: تجهيز شهادة طالب واحد أو شهادات صف كامل مع الترتيب، لفصل دراسي محدد.
 * <p>الشهادة تُبنى من الدرجات <b>المعتمدة</b> في ذلك الفصل فقط.</p>
 */
public class CertificateService extends BaseService {

    private final StudentDAO studentDAO = DAOFactory.getStudentDAO();
    private final GradeDAO gradeDAO = DAOFactory.getGradeDAO();
    private final GradeSchemeService schemeService = new GradeSchemeService();

    /** @return أسماء الصفوف */
    public List<String> getClassNames() throws ServiceException {
        return execute(studentDAO::findClassNames);
    }

    /**
     * يجهز شهادات كل طلاب الصف مرتبة حسب رقم القيد، مع حساب ترتيب كل طالب.
     *
     * @param className اسم الصف
     * @return الشهادات
     */
    public List<Certificate> getClassCertificates(String className, Term term) throws ServiceException {
        List<Certificate> list = new ArrayList<>();
        for (Student s : execute(() -> studentDAO.findByClass(className))) {
            list.add(build(s, term));
        }
        assignRanks(list);
        return list;
    }

    /**
     * يجهز شهادة طالب واحد (مع ترتيبه بين طلاب صفه).
     *
     * @param student الطالب
     * @return الشهادة
     */
    public Certificate getCertificate(Student student, Term term) throws ServiceException {
        if (student.getGradeLevel() != null && !student.getGradeLevel().isBlank()) {
            for (Certificate c : getClassCertificates(student.getGradeLevel(), term)) {
                if (c.getStudent().getStudentId().equals(student.getStudentId())) return c;
            }
        }
        return build(student, term);
    }

    private Certificate build(Student s, Term term) throws ServiceException {
        GradeScheme scheme = schemeService.getScheme(term.id());
        List<SubjectResult> results =
                ResultCalculator.calculate(execute(() -> gradeDAO.findApprovedByStudent(s.getStudentId(), term.id())), scheme);
        return new Certificate(s, results, term, scheme, LocalDate.now());
    }

    // الترتيب حسب النسبة (الأعلى أولاً)، والمتساويان يأخذان نفس الترتيب
    private static void assignRanks(List<? extends CertificateData> list) {
        List<CertificateData> ranked = new ArrayList<>();
        for (CertificateData c : list) {
            if (c.isComplete()) ranked.add(c);
        }
        ranked.sort(Comparator.comparingDouble(CertificateData::getPercentage).reversed());
        for (int i = 0; i < ranked.size(); i++) {
            CertificateData c = ranked.get(i);
            int rank = i + 1;
            if (i > 0 && Math.abs(ranked.get(i - 1).getPercentage() - c.getPercentage()) < 0.001) {
                rank = ranked.get(i - 1).getRank();
            }
            c.setRank(rank, ranked.size());
        }
    }

    // ===================== الشهادة النهائية للعام (الفصلان معاً) =====================

    /**
     * شهادات نهاية العام لكل طلاب الصف مع الترتيب.
     *
     * @param className اسم الصف
     * @param anyTerm   أي فصل من السنة المطلوبة (نأخذ منه السنة)
     */
    public List<AnnualCertificate> getAnnualClassCertificates(String className, Term anyTerm) throws ServiceException {
        Term[] terms = termsOfYear(anyTerm);
        List<AnnualCertificate> list = new ArrayList<>();
        for (Student s : execute(() -> studentDAO.findByClass(className))) {
            list.add(buildAnnual(s, anyTerm.yearName(), terms));
        }
        assignRanks(list);
        return list;
    }

    /** شهادة نهاية العام لطالب واحد (مع ترتيبه في صفه). */
    public AnnualCertificate getAnnualCertificate(Student student, Term anyTerm) throws ServiceException {
        if (student.getGradeLevel() != null && !student.getGradeLevel().isBlank()) {
            for (AnnualCertificate c : getAnnualClassCertificates(student.getGradeLevel(), anyTerm)) {
                if (c.getStudent().getStudentId().equals(student.getStudentId())) return c;
            }
        }
        return buildAnnual(student, anyTerm.yearName(), termsOfYear(anyTerm));
    }

    // الفصل الأول والثاني من نفس السنة (قد يكون أحدهما null)
    private Term[] termsOfYear(Term anyTerm) throws ServiceException {
        Term[] terms = new Term[2];
        for (Term t : new AcademicService().getTerms(anyTerm.yearId())) {
            if (t.termNo() == 1) terms[0] = t;
            if (t.termNo() == 2) terms[1] = t;
        }
        return terms;
    }

    private AnnualCertificate buildAnnual(Student s, String yearName, Term[] terms) throws ServiceException {
        java.util.Map<String, SubjectResult> t1 = bySubject(s, terms[0]), t2 = bySubject(s, terms[1]);
        java.util.Set<String> subjects = new java.util.TreeSet<>(t1.keySet());
        subjects.addAll(t2.keySet());
        List<AnnualResult> results = new ArrayList<>();
        for (String subject : subjects) results.add(new AnnualResult(subject, t1.get(subject), t2.get(subject)));
        return new AnnualCertificate(s, results, yearName, LocalDate.now());
    }

    private java.util.Map<String, SubjectResult> bySubject(Student s, Term term) throws ServiceException {
        java.util.Map<String, SubjectResult> map = new java.util.HashMap<>();
        if (term == null) return map;
        GradeScheme scheme = schemeService.getScheme(term.id());
        for (SubjectResult r : ResultCalculator.calculate(
                execute(() -> gradeDAO.findApprovedByStudent(s.getStudentId(), term.id())), scheme)) {
            map.put(r.getSubject(), r);
        }
        return map;
    }
}
