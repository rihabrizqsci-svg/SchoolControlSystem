package control.school.com.dao.impl;

import control.school.com.dao.AuditDAO;
import control.school.com.dao.DbUtil;
import control.school.com.model.report.AuditEntry;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * تنفيذ {@link AuditDAO} على SQL Server — جدول {@code AuditLog(id, at, username, action, details)}.
 */
public class AuditDAOImpl implements AuditDAO {

    @Override
    public void insert(String username, String action, String details) throws SQLException {
        DbUtil.update(DbUtil.connection(), "INSERT INTO AuditLog (username, action, details) VALUES (?, ?, ?)",
                username, action, details == null ? "" : (details.length() > 500 ? details.substring(0, 500) : details));
    }

    @Override
    public List<AuditEntry> find(String keyword, LocalDate from, LocalDate to) throws SQLException {
        String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        List<AuditEntry> list = new ArrayList<>();
        try (PreparedStatement ps = DbUtil.connection().prepareStatement(
                "SELECT TOP 1000 id, at, username, action, details FROM AuditLog "
                        + "WHERE CAST(at AS DATE) BETWEEN ? AND ? "
                        + "AND (username LIKE ? OR action LIKE ? OR details LIKE ?) ORDER BY at DESC, id DESC")) {
            ps.setDate(1, Date.valueOf(from));
            ps.setDate(2, Date.valueOf(to));
            ps.setString(3, like);
            ps.setString(4, like);
            ps.setString(5, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new AuditEntry(rs.getInt(1), rs.getTimestamp(2).toLocalDateTime(), rs.getString(3),
                            rs.getString(4), rs.getString(5)));
                }
            }
        }
        return list;
    }
}
