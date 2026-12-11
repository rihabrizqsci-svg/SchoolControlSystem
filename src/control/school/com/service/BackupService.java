package control.school.com.service;

import control.school.com.dao.BackupDAO;
import control.school.com.dao.DAOFactory;
import control.school.com.model.exception.ServiceException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * خدمة النسخ الاحتياطي: تحفظ نسخة كاملة من قاعدة البيانات باسم فيه التاريخ والوقت،
 * حتى يمكن استرجاع البيانات إذا حدث خطأ أو تلف.
 */
public class BackupService extends BaseService {

    private final BackupDAO backupDAO = DAOFactory.getBackupDAO();

    /** @return المسار الكامل لملف النسخة الاحتياطية */
    public String backupNow() throws ServiceException {
        String name = "SchoolControlDB_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HHmm")) + ".bak";
        String path = execute(() -> backupDAO.backup(name));
        AuditService.log("نسخة احتياطية", path);
        return path;
    }
}
