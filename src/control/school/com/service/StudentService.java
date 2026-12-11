package control.school.com.service;

import control.school.com.dao.DAOFactory;
import control.school.com.dao.StudentDAO;
import control.school.com.model.exception.ServiceException;
import control.school.com.model.exception.ValidationException;
import control.school.com.model.user.Student;
import control.school.com.service.security.PasswordHasher;

import java.util.List;
import java.util.Map;

/**
 * خدمة إدارة الطلاب وأولياء الأمور (Use Case 4).
 */
public class StudentService extends BaseService {

    private final StudentDAO studentDAO = DAOFactory.getStudentDAO();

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

    /** @return كل روابط أولياء الأمور: رقم القيد ← ولي الأمر */
    public Map<String, String> getGuardianLinks() throws ServiceException {
        return execute(studentDAO::findGuardianLinks);
    }

    /**
     * يحدد أبناء ولي الأمر بالضبط: الطلاب المختارون يُربطون به (وينتقلون من ولي أمرهم السابق إن وُجد)،
     * وأي طالب كان مرتبطاً به ولم يُختر يُلغى ربطه.
     *
     * @param guardianUsername ولي الأمر
     * @param studentCodes     أرقام قيد أبنائه
     */
    public void setChildren(String guardianUsername, List<String> studentCodes) throws ServiceException {
        execute(() -> {
            for (Map.Entry<String, String> e : studentDAO.findGuardianLinks().entrySet()) {
                if (guardianUsername.equals(e.getValue()) && !studentCodes.contains(e.getKey())) {
                    studentDAO.linkGuardian(e.getKey(), "");
                }
            }
            for (String code : studentCodes) studentDAO.linkGuardian(code, guardianUsername);
            return null;
        });
        AuditService.log("تحديد أبناء ولي أمر", guardianUsername + ": " + String.join("، ", studentCodes));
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
        // كلمة المرور تُحفظ مشفرة (وإذا لم تتغير عند التعديل تبقى كما هي)
        if (!PasswordHasher.isHashed(student.getPassword())) {
            student.setPassword(PasswordHasher.hash(student.getPassword()));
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
        AuditService.log(isNew ? "إضافة طالب" : "تعديل طالب", student.getStudentId() + " — " + student.getFullName());
    }

    /** يحذف الطالب وكل بياناته. */
    public void delete(String studentCode) throws ServiceException {
        execute(() -> {
            studentDAO.delete(studentCode);
            return null;
        });
        AuditService.log("حذف طالب", studentCode);
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
