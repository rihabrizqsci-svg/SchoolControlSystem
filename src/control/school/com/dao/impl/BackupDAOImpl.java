package control.school.com.dao.impl;

import control.school.com.dao.BackupDAO;
import control.school.com.dao.DbUtil;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * تنفيذ {@link BackupDAO} على SQL Server بالأمر {@code BACKUP DATABASE}.
 */
public class BackupDAOImpl implements BackupDAO {

    @Override
    public String backup(String fileName) throws SQLException {
        String folder = "", db;
        try (Statement st = DbUtil.connection().createStatement();
             ResultSet rs = st.executeQuery("SELECT DB_NAME(), CAST(SERVERPROPERTY('InstanceDefaultBackupPath') AS NVARCHAR(400))")) {
            rs.next();
            db = rs.getString(1);
            if (rs.getString(2) != null) folder = rs.getString(2);
        }
        if (!folder.isEmpty() && !folder.endsWith("\\")) folder += "\\";
        String path = folder + fileName.replace("'", "");
        try (Statement st = DbUtil.connection().createStatement()) {
            st.execute("BACKUP DATABASE [" + db.replace("]", "") + "] TO DISK = N'" + path + "' WITH INIT");
            // استهلاك كل الرسائل حتى ينتهي النسخ قبل الرجوع
            while (st.getMoreResults() || st.getUpdateCount() != -1) { /* انتظار */ }
        }
        return path;
    }
}
