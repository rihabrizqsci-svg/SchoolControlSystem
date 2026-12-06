package control.school.com.application;

import control.school.com.dataaccess.StudentDAO;
import control.school.com.domain.ServiceException;
import control.school.com.domain.Student;
import control.school.com.domain.ValidationException;

import java.util.List;

/**
 * خدمة إدارة الطلاب وأولياء الأمور (Use Case 4).
 */
public class StudentService extends BaseService {

    private final StudentDAO studentDAO = new StudentDAO();

    /** @return الطلاب المطابقون لكلمة البحث */
    // OOP: Overloading (Method) — search بكلمة بحث، و search() بدون معاملات
    public List<Student> search(String keyword) throws ServiceException {
        return execute(() -> studentDAO.search(keyword));
    }

    /** @return كل الطلاب (نسخة محمّلة Overloaded بدون معاملات) */
    public List<Student> search() throws ServiceException {
        return search("");
    }

    /** @return طلاب صف معين */
    public List<Student> getByClass(String className) throws ServiceException {
        return execute(() -> studentDAO.findByClass(className));
    }

    /** @return أسماء الصفوف */
    public List<String> getClassNames() throws ServiceException {
        return execute(studentDAO::findClassNames);
    }

    /** @return أبناء ولي الأمر */
    public List<Student> getChildren(String guardianUsername) throws ServiceException {
        return execute(() -> studentDAO.findChildrenOf(guardianUsername));
    }

    /** @return ولي الأمر المرتبط بالطالب */
    public String getGuardianOf(String studentCode) throws ServiceException {
        return execute(() -> studentDAO.findGuardianOf(studentCode));
    }

    /**
     * يحفظ الطالب (إضافة أو تعديل) ويربطه بولي الأمر.
     *
     * @param student          الطالب
     * @param isNew            {@code true} للإضافة و {@code false} للتعديل
     * @param guardianUsername ولي الأمر (أو فارغ)
     * @throws ValidationException إذا كانت الحقول الإجبارية ناقصة
     */
    public void save(Student student, boolean isNew, String guardianUsername)
            throws ValidationException, ServiceException {
        if (isBlank(student.getStudentId()) || isBlank(student.getFullName())
                || isBlank(student.getUsername()) || isBlank(student.getPassword())) {
            throw new ValidationException("الرجاء تعبئة الحقول الإجبارية (*)");
        }
        execute(() -> {
            if (isNew) {
                studentDAO.insert(student);
            } else {
                studentDAO.update(student);
            }
            studentDAO.linkGuardian(student.getStudentId(), guardianUsername);
            return null;
        });
    }

    /** يحذف الطالب وكل بياناته. */
    public void delete(String studentCode) throws ServiceException {
        execute(() -> {
            studentDAO.delete(studentCode);
            return null;
        });
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
