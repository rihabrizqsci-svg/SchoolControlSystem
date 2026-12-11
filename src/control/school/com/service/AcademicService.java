package control.school.com.service;

import control.school.com.dao.AcademicDAO;
import control.school.com.dao.DAOFactory;
import control.school.com.model.academic.AcademicYear;
import control.school.com.model.academic.Term;
import control.school.com.model.exception.ServiceException;
import control.school.com.model.exception.ValidationException;

import java.time.LocalDate;
import java.util.List;

/**
 * خدمة السنوات والفصول الدراسية: إضافة سنة، وإضافة الفصل الأول والثاني،
 * وتحديد الفصل الحالي الذي تُرصد فيه الدرجات والحضور.
 */
public class AcademicService extends BaseService {

    private final AcademicDAO academicDAO = DAOFactory.getAcademicDAO();

    /** @return كل السنوات الدراسية */
    public List<AcademicYear> getYears() throws ServiceException {
        return execute(academicDAO::findYears);
    }

    /** @return فصول سنة */
    public List<Term> getTerms(int yearId) throws ServiceException {
        return execute(() -> academicDAO.findTerms(yearId));
    }

    /** @return كل الفصول (الأحدث أولاً) */
    public List<Term> getAllTerms() throws ServiceException {
        return execute(academicDAO::findAllTerms);
    }

    /** @return الفصل الحالي، أو {@code null} إذا لم يحدده المدير */
    public Term getCurrentTerm() throws ServiceException {
        return execute(academicDAO::findCurrentTerm);
    }

    /**
     * @return الفصل الحالي
     * @throws ValidationException إذا لم يحدد المدير فصلاً حالياً
     */
    public Term requireCurrentTerm() throws ValidationException, ServiceException {
        Term t = getCurrentTerm();
        if (t == null) {
            throw new ValidationException("لم يُحدَّد فصل دراسي حالي.\nيجب على المدير تحديده من صفحة \"السنوات والفصول الدراسية\".");
        }
        return t;
    }

    /**
     * الفصل الذي يقع فيه التاريخ (حسب تواريخ الفصول)، وإلا الفصل الحالي.
     *
     * @throws ValidationException إذا لم يوجد فصل مناسب
     */
    public Term termFor(LocalDate date) throws ValidationException, ServiceException {
        for (Term t : getAllTerms()) {
            if (t.contains(date)) return t;
        }
        return requireCurrentTerm();
    }

    /**
     * يضيف سنة دراسية بالصيغة 2026/2027.
     *
     * @throws ValidationException إذا كانت الصيغة خاطئة أو السنة موجودة
     */
    public void addYear(String name) throws ValidationException, ServiceException {
        String n = name == null ? "" : name.trim().replace(" ", "").replace("-", "/");
        if (!n.matches("\\d{4}/\\d{4}")) {
            throw new ValidationException("اكتب السنة الدراسية بهذه الصيغة: 2026/2027");
        }
        int first = Integer.parseInt(n.substring(0, 4)), second = Integer.parseInt(n.substring(5));
        if (second != first + 1) {
            throw new ValidationException("السنة الثانية يجب أن تلي الأولى مباشرة، مثل 2026/2027");
        }
        if (execute(() -> academicDAO.yearExists(n))) {
            throw new ValidationException("السنة الدراسية " + n + " موجودة مسبقاً");
        }
        execute(() -> academicDAO.insertYear(n));
        AuditService.log("إضافة سنة دراسية", n);
    }

    /**
     * يضيف الفصل الأول أو الثاني لسنة دراسية.
     *
     * @param year   السنة
     * @param termNo 1 أو 2
     * @param start  بداية الفصل
     * @param end    نهاية الفصل
     * @throws ValidationException إذا كان الفصل موجوداً أو التواريخ غير منطقية
     */
    public void addTerm(AcademicYear year, int termNo, LocalDate start, LocalDate end)
            throws ValidationException, ServiceException {
        if (year == null) throw new ValidationException("اختر السنة الدراسية أولاً");
        if (termNo != 1 && termNo != 2) throw new ValidationException("الفصل يجب أن يكون الأول أو الثاني");
        checkDates(start, end);
        for (Term t : getTerms(year.id())) {
            if (t.termNo() == termNo) {
                throw new ValidationException(Term.termName(termNo) + " موجود مسبقاً في السنة " + year.name());
            }
            if (termNo == 2 && t.termNo() == 1 && t.endDate() != null && start != null && !start.isAfter(t.endDate())) {
                throw new ValidationException("بداية الفصل الثاني يجب أن تكون بعد نهاية الفصل الأول (" + t.endDate() + ")");
            }
        }
        if (termNo == 2 && getTerms(year.id()).isEmpty()) {
            throw new ValidationException("أضف الفصل الأول قبل الفصل الثاني");
        }
        Term current = getCurrentTerm();
        int newTermId = execute(() -> academicDAO.insertTerm(year.id(), termNo, start, end));
        // الفصل الجديد يأخذ نسخة من توزيع درجات الفصل الحالي (ويمكن للمدير تعديلها)
        new GradeSchemeService().copyScheme(current, newTermId);
        AuditService.log("إضافة فصل", Term.termName(termNo) + " — " + year.name());
    }

    /** يعدّل تواريخ الفصل. */
    public void updateTermDates(Term term, LocalDate start, LocalDate end) throws ValidationException, ServiceException {
        checkDates(start, end);
        execute(() -> {
            academicDAO.updateTermDates(term.id(), start, end);
            return null;
        });
        AuditService.log("تعديل تواريخ فصل", term.fullName());
    }

    /** يجعل الفصل هو الفصل الحالي (تُرصد فيه الدرجات ويُسجل فيه الحضور). */
    public void setCurrent(Term term) throws ServiceException {
        execute(() -> {
            academicDAO.setCurrentTerm(term.id());
            return null;
        });
        AuditService.log("تعيين الفصل الحالي", term.fullName());
    }

    /**
     * يحذف فصلاً فارغاً.
     *
     * @throws ValidationException إذا كان فيه درجات أو حضور، أو كان الفصل الحالي
     */
    public void deleteTerm(Term term) throws ValidationException, ServiceException {
        if (term.current()) throw new ValidationException("لا يمكن حذف الفصل الحالي");
        int data = execute(() -> academicDAO.countTermData(term.id()));
        if (data > 0) {
            throw new ValidationException("لا يمكن حذف " + term.fullName() + " لأن فيه " + data + " سجل درجات/حضور");
        }
        new GradeSchemeService().deleteScheme(term.id());
        execute(() -> {
            academicDAO.deleteTerm(term.id());
            return null;
        });
        AuditService.log("حذف فصل", term.fullName());
    }

    /** يحذف سنة دراسية بلا فصول. */
    public void deleteYear(AcademicYear year) throws ValidationException, ServiceException {
        if (!getTerms(year.id()).isEmpty()) {
            throw new ValidationException("احذف فصول السنة " + year.name() + " أولاً");
        }
        execute(() -> {
            academicDAO.deleteYear(year.id());
            return null;
        });
        AuditService.log("حذف سنة دراسية", year.name());
    }

    private static void checkDates(LocalDate start, LocalDate end) throws ValidationException {
        if (start == null || end == null) throw new ValidationException("حدد تاريخ بداية الفصل ونهايته");
        if (!end.isAfter(start)) throw new ValidationException("تاريخ نهاية الفصل يجب أن يكون بعد بدايته");
    }
}
