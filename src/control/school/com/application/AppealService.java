package control.school.com.application;

import control.school.com.dataaccess.AppealDAO;
import control.school.com.domain.GradeAppeal;
import control.school.com.domain.ServiceException;
import control.school.com.domain.ValidationException;

import java.util.List;

/**
 * خدمة تظلمات الدرجات (Use Case 10).
 */
public class AppealService extends BaseService {

    private final AppealDAO appealDAO = new AppealDAO();

    /** يرسل تظلماً بعد التحقق منه. */
    public void submit(GradeAppeal appeal) throws ValidationException, ServiceException {
        appeal.validate();
        execute(() -> {
            appealDAO.insert(appeal);
            return null;
        });
    }

    /** @return كل التظلمات */
    public List<GradeAppeal> getAll() throws ServiceException {
        return execute(() -> appealDAO.find(null));
    }

    /** @return تظلمات طالب */
    public List<GradeAppeal> getForStudent(String studentCode) throws ServiceException {
        return execute(() -> appealDAO.find(studentCode));
    }

    /**
     * يسجل قرار الإدارة.
     *
     * @throws ValidationException إذا كان قد تم البت في التظلم مسبقاً
     */
    public void decide(GradeAppeal appeal, boolean accept, String note) throws ValidationException, ServiceException {
        if (!"Pending".equals(appeal.getStatus())) {
            throw new ValidationException("تم البت في هذا التظلم مسبقاً");
        }
        execute(() -> {
            appealDAO.decide(appeal.getId(), accept, note == null ? "" : note.trim());
            return null;
        });
    }
}
