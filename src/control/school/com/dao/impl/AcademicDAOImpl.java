package control.school.com.dao.impl;

import control.school.com.dao.AcademicDAO;
import control.school.com.dao.DbUtil;
import control.school.com.model.academic.AcademicYear;
import control.school.com.model.academic.Term;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * تنفيذ {@link AcademicDAO} على SQL Server — جدولا
 * {@code AcademicYears(id, name, isCurrent)} و {@code SchoolTerms(id, yearId, termNo, startDate, endDate, isCurrent)}.
 */
public class AcademicDAOImpl implements AcademicDAO {

    private static final String SELECT_TERMS =
            "SELECT t.id, t.yearId, y.name, t.termNo, t.startDate, t.endDate, t.isCurrent "
                    + "FROM SchoolTerms t JOIN AcademicYears y ON y.id = t.yearId ";

    private List<Term> terms(String where, Object... params) throws SQLException {
        List<Term> list = new ArrayList<>();
        try (PreparedStatement ps = DbUtil.connection().prepareStatement(SELECT_TERMS + where)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date s = rs.getDate(5), e = rs.getDate(6);
                    list.add(new Term(rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getInt(4),
                            s == null ? null : s.toLocalDate(), e == null ? null : e.toLocalDate(), rs.getBoolean(7)));
                }
            }
        }
        return list;
    }

    @Override
    public List<AcademicYear> findYears() throws SQLException {
        List<AcademicYear> list = new ArrayList<>();
        try (PreparedStatement ps = DbUtil.connection().prepareStatement(
                "SELECT id, name, isCurrent FROM AcademicYears ORDER BY name DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(new AcademicYear(rs.getInt(1), rs.getString(2), rs.getBoolean(3)));
        }
        return list;
    }

    @Override
    public boolean yearExists(String name) throws SQLException {
        return DbUtil.scalarInt("SELECT COUNT(*) FROM AcademicYears WHERE name = ?", name) > 0;
    }

    @Override
    public int insertYear(String name) throws SQLException {
        return DbUtil.insertReturningId(DbUtil.connection(), "AcademicYears", "id",
                new String[]{"name", "isCurrent"}, new Object[]{name, false});
    }

    @Override
    public void deleteYear(int yearId) throws SQLException {
        DbUtil.update(DbUtil.connection(), "DELETE FROM AcademicYears WHERE id = ?", yearId);
    }

    @Override
    public List<Term> findTerms(int yearId) throws SQLException {
        return terms("WHERE t.yearId = ? ORDER BY t.termNo", yearId);
    }

    @Override
    public List<Term> findAllTerms() throws SQLException {
        return terms("ORDER BY y.name DESC, t.termNo DESC");
    }

    @Override
    public Term findCurrentTerm() throws SQLException {
        List<Term> list = terms("WHERE t.isCurrent = 1");
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public int insertTerm(int yearId, int termNo, LocalDate start, LocalDate end) throws SQLException {
        return DbUtil.insertReturningId(DbUtil.connection(), "SchoolTerms", "id",
                new String[]{"yearId", "termNo", "startDate", "endDate", "isCurrent"},
                new Object[]{yearId, termNo, start == null ? null : Date.valueOf(start),
                        end == null ? null : Date.valueOf(end), false});
    }

    @Override
    public void updateTermDates(int termId, LocalDate start, LocalDate end) throws SQLException {
        DbUtil.update(DbUtil.connection(), "UPDATE SchoolTerms SET startDate = ?, endDate = ? WHERE id = ?",
                start == null ? null : Date.valueOf(start), end == null ? null : Date.valueOf(end), termId);
    }

    @Override
    public void setCurrentTerm(int termId) throws SQLException {
        DbUtil.inTransaction(conn -> {
            DbUtil.update(conn, "UPDATE SchoolTerms SET isCurrent = CASE WHEN id = ? THEN 1 ELSE 0 END", termId);
            DbUtil.update(conn, "UPDATE AcademicYears SET isCurrent = CASE WHEN id = "
                    + "(SELECT yearId FROM SchoolTerms WHERE id = ?) THEN 1 ELSE 0 END", termId);
            return null;
        });
    }

    @Override
    public int countTermData(int termId) throws SQLException {
        return DbUtil.scalarInt("SELECT (SELECT COUNT(*) FROM Grades WHERE term_id = ?) "
                + "+ (SELECT COUNT(*) FROM Attendance WHERE term_id = ?)", termId, termId);
    }

    @Override
    public void deleteTerm(int termId) throws SQLException {
        DbUtil.update(DbUtil.connection(), "DELETE FROM SchoolTerms WHERE id = ?", termId);
    }
}
