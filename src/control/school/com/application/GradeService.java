package control.school.com.application;

import control.school.com.dataaccess.DbUtil;
import control.school.com.dataaccess.GradeDAO;
import control.school.com.domain.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * خدمة الدرجات: الإدخال (Use Case 12)، والاعتماد (Use Case 8)، وحساب النتائج.
 */
public class GradeService extends BaseService {

    private final GradeDAO gradeDAO = new GradeDAO();

    /** @return أسماء المواد */
    public List<String> getSubjects() throws ServiceException {
        return execute(gradeDAO::findSubjectNames);
    }

    /** @return درجات مادة ومكون معين: رقم القيد ← الدرجة */
    public Map<String, Double> getMarks(String subject, AssessmentComponent component) throws ServiceException {
        Map<String, Double> map = new HashMap<>();
        for (GradeRecord g : execute(() -> gradeDAO.findBySubject(subject))) {
            if (g.component() == component) map.put(g.studentId(), g.mark());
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
        Integer subjectId = execute(() -> gradeDAO.findSubjectId(subject));
        if (subjectId == null) {
            throw new ValidationException("المادة " + subject + " غير موجودة");
        }
        Map<String, Integer> studentPks = new HashMap<>();
        for (GradeRecord g : grades) {
            Integer pk = execute(() -> gradeDAO.findStudentPk(g.studentId()));
            if (pk == null) throw new ValidationException("الطالب " + g.studentId() + " غير موجود");
            studentPks.put(g.studentId(), pk);
        }
        execute(() -> DbUtil.inTransaction(conn -> {
            for (GradeRecord g : grades) {
                gradeDAO.upsert(conn, studentPks.get(g.studentId()), subjectId, g);
            }
            return null;
        }));
    }

    /** @return الدرجات غير المعتمدة ({@code null} = كل المواد) */
    public List<GradeRecord> getPending(String subject) throws ServiceException {
        return execute(() -> gradeDAO.findPending(subject));
    }

    /** يعتمد الدرجات المحددة. */
    public void approve(List<Integer> ids) throws ValidationException, ServiceException {
        if (ids.isEmpty()) throw new ValidationException("لا توجد درجات محددة للاعتماد");
        execute(() -> {
            gradeDAO.approve(ids);
            return null;
        });
    }

    /** @return نتيجة الطالب في كل مادة (من الدرجات المعتمدة فقط) */
    public List<SubjectResult> getResults(String studentCode) throws ServiceException {
        return ResultCalculator.calculate(execute(() -> gradeDAO.findApprovedByStudent(studentCode)));
    }
}
