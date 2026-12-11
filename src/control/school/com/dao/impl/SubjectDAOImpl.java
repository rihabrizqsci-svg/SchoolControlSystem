package control.school.com.dao.impl;

import control.school.com.dao.DbUtil;
import control.school.com.dao.SubjectDAO;
import control.school.com.model.academic.Subject;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * تنفيذ {@link SubjectDAO} على SQL Server — جدول
 * {@code Subjects(subject_id, subject_name, department, teacher_username)}.
 */
public class SubjectDAOImpl implements SubjectDAO {

    private static final String SELECT = "SELECT subject_id, subject_name, teacher_username FROM Subjects ";

    private List<Subject> query(String where, Object... params) throws SQLException {
        List<Subject> list = new ArrayList<>();
        try (PreparedStatement ps = DbUtil.connection().prepareStatement(SELECT + where)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Subject(rs.getInt(1), rs.getString(2), rs.getString(3)));
                }
            }
        }
        return list;
    }

    @Override
    public List<Subject> findAll() throws SQLException {
        return query("ORDER BY subject_name");
    }

    @Override
    public List<String> findSubjectNames() throws SQLException {
        List<String> names = new ArrayList<>();
        for (Subject s : findAll()) names.add(s.name());
        return names;
    }

    @Override
    public List<String> findSubjectsOfTeacher(String teacherUsername) throws SQLException {
        List<String> names = new ArrayList<>();
        for (Subject s : query("WHERE teacher_username = ? ORDER BY subject_name", teacherUsername)) names.add(s.name());
        return names;
    }

    @Override
    public Integer findSubjectId(String subjectName) throws SQLException {
        Subject s = findByName(subjectName);
        return s == null ? null : s.id();
    }

    @Override
    public Subject findByName(String subjectName) throws SQLException {
        List<Subject> list = query("WHERE subject_name = ?", subjectName);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public int insert(String subjectName) throws SQLException {
        return DbUtil.insertReturningId(DbUtil.connection(), "Subjects", "subject_id",
                new String[]{"subject_name", "department"}, new Object[]{subjectName, "عام"});
    }

    @Override
    public void assignTeacher(int subjectId, String teacherUsername) throws SQLException {
        DbUtil.update(DbUtil.connection(), "UPDATE Subjects SET teacher_username = ? WHERE subject_id = ?",
                teacherUsername, subjectId);
    }

    @Override
    public void unassignAll(String teacherUsername) throws SQLException {
        DbUtil.update(DbUtil.connection(), "UPDATE Subjects SET teacher_username = NULL WHERE teacher_username = ?",
                teacherUsername);
    }

    @Override
    public int count() throws SQLException {
        return DbUtil.scalarInt("SELECT COUNT(*) FROM Subjects");
    }
}
