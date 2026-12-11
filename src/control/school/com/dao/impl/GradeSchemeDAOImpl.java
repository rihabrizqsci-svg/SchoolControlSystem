package control.school.com.dao.impl;

import control.school.com.dao.DbUtil;
import control.school.com.dao.GradeSchemeDAO;
import control.school.com.model.academic.GradeComponent;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * تنفيذ {@link GradeSchemeDAO} على SQL Server:
 * <pre>
 * GradeComponents(id, term_id, name, max_mark, is_final, sort_order)
 * </pre>
 */
public class GradeSchemeDAOImpl implements GradeSchemeDAO {

    @Override
    public List<GradeComponent> findByTerm(int termId) throws SQLException {
        List<GradeComponent> list = new ArrayList<>();
        String sql = "SELECT id, term_id, name, max_mark, is_final, sort_order FROM GradeComponents "
                + "WHERE term_id = ? ORDER BY sort_order, id";
        // try-with-resources: يغلق PreparedStatement و ResultSet تلقائياً حتى لو حدث خطأ
        try (PreparedStatement ps = DbUtil.connection().prepareStatement(sql)) {
            ps.setInt(1, termId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new GradeComponent(rs.getInt("id"), rs.getInt("term_id"), rs.getString("name"),
                            rs.getDouble("max_mark"), rs.getBoolean("is_final"), rs.getInt("sort_order")));
                }
            }
        }
        return list;
    }

    @Override
    public void insert(Connection conn, GradeComponent c) throws SQLException {
        int id = DbUtil.insertReturningId(conn, "GradeComponents", "id",
                new String[]{"term_id", "name", "max_mark", "is_final", "sort_order"},
                new Object[]{c.getTermId(), c.getName(), c.getMaxMark(), c.isFinalExam(), c.getSortOrder()});
        c.setId(id);
    }

    @Override
    public void update(Connection conn, GradeComponent c) throws SQLException {
        DbUtil.update(conn, "UPDATE GradeComponents SET name = ?, max_mark = ?, is_final = ?, sort_order = ? WHERE id = ?",
                c.getName(), c.getMaxMark(), c.isFinalExam(), c.getSortOrder(), c.getId());
    }

    @Override
    public void delete(Connection conn, int componentId) throws SQLException {
        DbUtil.update(conn, "DELETE FROM GradeComponents WHERE id = ?", componentId);
    }

    @Override
    public void deleteByTerm(int termId) throws SQLException {
        DbUtil.update(DbUtil.connection(), "DELETE FROM GradeComponents WHERE term_id = ?", termId);
    }

    @Override
    public int countGrades(int termId, String componentName) throws SQLException {
        return DbUtil.scalarInt("SELECT COUNT(*) FROM Grades WHERE term_id = ? AND assessment_name = ?", termId, componentName);
    }

    @Override
    public double maxScore(int termId, String componentName) throws SQLException {
        String sql = "SELECT ISNULL(MAX(score), 0) FROM Grades WHERE term_id = ? AND assessment_name = ?";
        try (PreparedStatement ps = DbUtil.connection().prepareStatement(sql)) {
            ps.setInt(1, termId);
            ps.setString(2, componentName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0;
            }
        }
    }

    @Override
    public void renameInGrades(Connection conn, int termId, String oldName, String newName) throws SQLException {
        DbUtil.update(conn, "UPDATE Grades SET assessment_name = ? WHERE term_id = ? AND assessment_name = ?",
                newName, termId, oldName);
    }
}
