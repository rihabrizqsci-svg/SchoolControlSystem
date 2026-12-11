package control.school.com.service;

import control.school.com.dao.DAOFactory;
import control.school.com.dao.DbUtil;
import control.school.com.dao.GradeDAO;
import control.school.com.dao.SubjectDAO;
import control.school.com.model.academic.GradeComponent;
import control.school.com.model.academic.GradeRecord;
import control.school.com.model.academic.GradeScheme;
import control.school.com.model.academic.ResultCalculator;
import control.school.com.model.academic.Subject;
import control.school.com.model.academic.SubjectResult;
import control.school.com.model.academic.Term;
import control.school.com.model.exception.ServiceException;
import control.school.com.model.exception.ValidationException;
import control.school.com.model.interfaces.Validatable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * خدمة الدرجات: الإدخال (Use Case 12)، والاعتماد (Use Case 8)، وحساب النتائج.
 */
public class GradeService extends BaseService {

    private final GradeDAO gradeDAO = DAOFactory.getGradeDAO();
    private final SubjectDAO subjectDAO = DAOFactory.getSubjectDAO();
    private final AcademicService academicService = new AcademicService();
    private final GradeSchemeService schemeService = new GradeSchemeService();

    // الفصل الحالي (أو null إذا لم يُحدد)
    private Integer currentTermId() throws ServiceException {
        Term t = academicService.getCurrentTerm();
        return t == null ? null : t.id();
    }

    /** @return أسماء كل المواد */
    public List<String> getSubjects() throws ServiceException {
        return execute(subjectDAO::findSubjectNames);
    }

    /**
     * @param teacherUsername اسم مستخدم المعلم
     * @return المواد المسندة لهذا المعلم فقط
     */
    // OOP: Overloading (Method) — getSubjects() لكل المواد، و getSubjects(teacher) لمواد معلم واحد
    public List<String> getSubjects(String teacherUsername) throws ServiceException {
        return execute(() -> subjectDAO.findSubjectsOfTeacher(teacherUsername));
    }

    /** @return درجات مادة ومكون معين: رقم القيد ← الدرجة */
    public Map<String, Double> getMarks(String subject, GradeComponent component, int termId) throws ServiceException {
        Map<String, Double> map = new HashMap<>();
        for (GradeRecord g : execute(() -> gradeDAO.findBySubject(subject, termId))) {
            if (g.component().equals(component)) map.put(g.studentId(), g.mark());
        }
        return map;
    }

    /**
     * يتحقق من الدرجات ثم يحفظها كلها في معاملة واحدة.
     *
     * @param grades الدرجات
     * @throws ValidationException إذا كانت درجة خارج المدى أو المادة/الطالب غير موجود
     */
    public void saveGrades(List<GradeRecord> grades) throws ValidationException, ServiceException {
        if (grades.isEmpty()) {
            throw new ValidationException("لم يتم إدخال أي درجة");
        }
        for (GradeRecord g : grades) {
            g.validate(); // الواجهة Validatable
        }
        String subject = grades.get(0).subject();
        Subject s = execute(() -> subjectDAO.findByName(subject));
        if (s == null) {
            throw new ValidationException("المادة " + subject + " غير موجودة");
        }
        // كل معلم يرصد درجات مادته فقط
        String teacher = grades.get(0).teacher();
        if (!teacher.equals(s.teacherUsername())) {
            throw new ValidationException("المادة " + subject + " ليست مسندة لك، لا يمكنك رصد درجاتها");
        }
        int subjectId = s.id();
        int termId = academicService.requireCurrentTerm().id(); // الدرجات تُرصد في الفصل الحالي فقط
        GradeComponent component = grades.get(0).component();
        if (component.getTermId() != termId) {
            throw new ValidationException("مكون الدرجة \"" + component.getName() + "\" ليس من توزيع الفصل الحالي، أعد فتح الصفحة");
        }
        Map<String, Integer> studentPks = new HashMap<>();
        for (GradeRecord g : grades) {
            Integer pk = execute(() -> gradeDAO.findStudentPk(g.studentId()));
            if (pk == null) throw new ValidationException("الطالب " + g.studentId() + " غير موجود");
            studentPks.put(g.studentId(), pk);
        }
        execute(() -> DbUtil.inTransaction(conn -> {
            for (GradeRecord g : grades) {
                gradeDAO.upsert(conn, studentPks.get(g.studentId()), subjectId, termId, g);
            }
            return null;
        }));
        AuditService.log("رصد درجات", subject + " — " + grades.get(0).component().getName() + " — " + grades.size() + " طالب");
    }

    /** @return الدرجات غير المعتمدة ({@code null} = كل المواد) */
    public List<GradeRecord> getPending(String subject) throws ServiceException {
        Integer termId = currentTermId();
        return execute(() -> gradeDAO.findPending(subject, termId));
    }

    /** يعتمد الدرجات المحددة. */
    public void approve(List<Integer> ids) throws ValidationException, ServiceException {
        if (ids.isEmpty()) throw new ValidationException("لا توجد درجات محددة للاعتماد");
        execute(() -> {
            gradeDAO.approve(ids);
            return null;
        });
        AuditService.log("اعتماد درجات", ids.size() + " درجة");
    }

    /** @return نتيجة الطالب في كل مادة (من الدرجات المعتمدة فقط) */
    public List<SubjectResult> getResults(String studentCode) throws ServiceException {
        return getResults(studentCode, currentTermId());
    }

    /**
     * @param termId الفصل ({@code null} = كل الفصول)
     * @return نتيجة الطالب في كل مادة في فصل محدد
     */
    // OOP: Overloading (Method) — getResults للفصل الحالي، و getResults لفصل محدد
    public List<SubjectResult> getResults(String studentCode, Integer termId) throws ServiceException {
        GradeScheme scheme = schemeService.getScheme(termId);
        return ResultCalculator.calculate(execute(() -> gradeDAO.findApprovedByStudent(studentCode, termId)), scheme);
    }

    /**
     * @param termId الفصل ({@code null} = الفصل الحالي)
     * @return توزيع درجات الفصل (مكونات الدرجة)
     */
    public GradeScheme getScheme(Integer termId) throws ServiceException {
        return schemeService.getScheme(termId);
    }
}
