package control.school.com.application;

import control.school.com.dataaccess.AttendanceDAO;
import control.school.com.domain.AttendanceRecord;
import control.school.com.domain.AttendanceStatus;
import control.school.com.domain.ServiceException;
import control.school.com.domain.ValidationException;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * خدمة الحضور (Use Case 11) وعرض سجل الحضور (Use Case 15).
 */
public class AttendanceService extends BaseService {

    private final AttendanceDAO attendanceDAO = new AttendanceDAO();

    /** @return حضور يوم معين */
    public Map<String, AttendanceStatus> getForDate(LocalDate date) throws ServiceException {
        return execute(() -> attendanceDAO.findByDate(date));
    }

    /**
     * يحفظ حضور يوم.
     *
     * @throws ValidationException إذا كانت القائمة فارغة أو التاريخ في المستقبل
     */
    public void save(List<AttendanceRecord> records) throws ValidationException, ServiceException {
        if (records.isEmpty()) {
            throw new ValidationException("اعرض الطلاب أولاً");
        }
        if (records.get(0).date().isAfter(LocalDate.now())) {
            throw new ValidationException("لا يمكن تسجيل حضور لتاريخ مستقبلي");
        }
        execute(() -> {
            attendanceDAO.saveAll(records);
            return null;
        });
    }

    /** @return سجل حضور الطالب */
    public List<AttendanceRecord> getHistory(String studentCode) throws ServiceException {
        return execute(() -> attendanceDAO.findByStudent(studentCode));
    }
}
