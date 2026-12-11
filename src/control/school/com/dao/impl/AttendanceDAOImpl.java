package control.school.com.dao.impl;

import control.school.com.dao.AttendanceDAO;
import control.school.com.dao.DbUtil;
import control.school.com.model.academic.AttendanceRecord;
import control.school.com.model.enums.AttendanceStatus;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * تنفيذ {@link AttendanceDAO} على SQL Server — جدول {@code Attendance(id, studentId, attDate, status, teacher)}.
 */
public class AttendanceDAOImpl implements AttendanceDAO {

    /** @return حضور يوم معين: رقم القيد ← الحالة */
    @Override
    public Map<String, AttendanceStatus> findByDate(LocalDate date) throws SQLException {
        Map<String, AttendanceStatus> map = new HashMap<>();
        try (PreparedStatement ps = DbUtil.connection().prepareStatement("SELECT studentId, status FROM Attendance WHERE attDate = ?")) {
            ps.setDate(1, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) map.put(rs.getString(1), AttendanceStatus.valueOf(rs.getString(2)));
            }
        }
        return map;
    }

    /** يحفظ حضور مجموعة طلاب (يستبدل أي تسجيل سابق لنفس اليوم) في معاملة واحدة. */
    @Override
    public void saveAll(List<AttendanceRecord> records, int termId) throws SQLException {
        DbUtil.inTransaction(conn -> {
            for (AttendanceRecord r : records) {
                DbUtil.update(conn, "DELETE FROM Attendance WHERE studentId = ? AND attDate = ?",
                        r.studentId(), Date.valueOf(r.date()));
                DbUtil.update(conn, "INSERT INTO Attendance (studentId, attDate, status, teacher, term_id) VALUES (?, ?, ?, ?, ?)",
                        r.studentId(), Date.valueOf(r.date()), r.status().name(), r.teacher(), termId);
            }
            return null;
        });
    }

    private static String term(Integer termId) {
        return termId == null ? "" : " AND term_id = " + termId.intValue();
    }

    private List<AttendanceRecord> query(String where, Object... params) throws SQLException {
        List<AttendanceRecord> list = new ArrayList<>();
        try (PreparedStatement ps = DbUtil.connection().prepareStatement(
                "SELECT studentId, attDate, status, teacher FROM Attendance " + where)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new AttendanceRecord(rs.getString(1), rs.getDate(2).toLocalDate(),
                            AttendanceStatus.valueOf(rs.getString(3)), rs.getString(4)));
                }
            }
        }
        return list;
    }

    /** @return سجل حضور طالب (الأحدث أولاً) */
    @Override
    public List<AttendanceRecord> findByStudent(String studentCode, Integer termId) throws SQLException {
        return query("WHERE studentId = ?" + term(termId) + " ORDER BY attDate DESC", studentCode);
    }

    /** @return كل سجلات الحضور (للتقارير والإحصائيات) */
    @Override
    public List<AttendanceRecord> findAll(Integer termId) throws SQLException {
        return query((termId == null ? "" : "WHERE term_id = " + termId.intValue()) + " ORDER BY studentId, attDate");
    }
}
