package control.school.com.dao;

import java.sql.SQLException;

/**
 * واجهة (Interface) النسخ الاحتياطي لقاعدة البيانات.
 * <p>التنفيذ الفعلي على SQL Server في {@link control.school.com.dao.impl.BackupDAOImpl}.</p>
 */
// OOP: Interface — عقد طبقة الوصول للبيانات
public interface BackupDAO {

    /**
     * يأخذ نسخة احتياطية كاملة من قاعدة البيانات في مجلد النسخ الاحتياطي الافتراضي للسيرفر.
     *
     * @param fileName اسم الملف (مثل SchoolControlDB_2026-12-10_2230.bak)
     * @return المسار الكامل للملف على جهاز السيرفر
     */
    String backup(String fileName) throws SQLException;
}
