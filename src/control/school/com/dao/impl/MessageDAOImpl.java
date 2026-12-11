package control.school.com.dao.impl;

import control.school.com.dao.DbUtil;
import control.school.com.dao.MessageDAO;
import control.school.com.model.message.Contact;
import control.school.com.model.message.Message;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * تنفيذ {@link MessageDAO} على SQL Server — جدول
 * {@code Messages(id, sender, receiver, studentId, title, body, sentAt, isRead, replyTo)}.
 */
public class MessageDAOImpl implements MessageDAO {

    private static final String SELECT =
            "SELECT m.id, m.sender, m.receiver, m.studentId, m.title, m.body, m.replyTo, m.sentAt, m.isRead, "
                    + "us.full_name AS senderName, ur.full_name AS receiverName, s.full_name AS studentName "
                    + "FROM Messages m "
                    + "LEFT JOIN Users us ON us.username = m.sender "
                    + "LEFT JOIN Users ur ON ur.username = m.receiver "
                    + "LEFT JOIN Students s ON s.student_code = m.studentId ";

    private Message map(ResultSet rs) throws SQLException {
        Timestamp at = rs.getTimestamp("sentAt");
        Message m = new Message(rs.getInt("id"), rs.getString("sender"), rs.getString("receiver"),
                rs.getString("studentId"), rs.getString("title"), rs.getString("body"),
                (Integer) rs.getObject("replyTo"), at == null ? null : at.toLocalDateTime(), rs.getBoolean("isRead"));
        m.setSenderName(rs.getString("senderName"));
        m.setReceiverName(rs.getString("receiverName"));
        m.setStudentName(rs.getString("studentName"));
        return m;
    }

    private List<Message> query(String where, Object... params) throws SQLException {
        List<Message> list = new ArrayList<>();
        try (PreparedStatement ps = DbUtil.connection().prepareStatement(SELECT + where)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    @Override
    public void insert(Message m) throws SQLException {
        DbUtil.update(DbUtil.connection(),
                "INSERT INTO Messages (sender, receiver, studentId, title, body, replyTo) VALUES (?, ?, ?, ?, ?, ?)",
                m.getSender(), m.getReceiver(), m.getStudentId(), m.getTitle(), m.getBody(), m.getReplyTo());
    }

    @Override
    public List<Message> findInbox(String username) throws SQLException {
        return query("WHERE m.receiver = ? ORDER BY m.sentAt DESC, m.id DESC", username);
    }

    @Override
    public List<Message> findSent(String username) throws SQLException {
        return query("WHERE m.sender = ? ORDER BY m.sentAt DESC, m.id DESC", username);
    }

    @Override
    public Message findById(int id) throws SQLException {
        List<Message> list = query("WHERE m.id = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public void markRead(int id) throws SQLException {
        DbUtil.update(DbUtil.connection(), "UPDATE Messages SET isRead = 1 WHERE id = ?", id);
    }

    @Override
    public int countUnread(String username) throws SQLException {
        return DbUtil.scalarInt("SELECT COUNT(*) FROM Messages WHERE receiver = ? AND isRead = 0", username);
    }

    @Override
    public List<Contact> findGuardianContacts() throws SQLException {
        List<Contact> list = new ArrayList<>();
        try (PreparedStatement ps = DbUtil.connection().prepareStatement(
                "SELECT g.guardianUsername, ISNULL(u.full_name, g.guardianUsername), s.student_code, s.full_name, s.class_name "
                        + "FROM GuardianStudents g "
                        + "JOIN Students s ON s.student_code = g.studentId "
                        + "LEFT JOIN Users u ON u.username = g.guardianUsername "
                        + "ORDER BY s.class_name, s.full_name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String display = "ولي أمر الطالب: " + rs.getString(4) + " (" + rs.getString(5) + ") — " + rs.getString(2);
                list.add(new Contact(rs.getString(1), display, rs.getString(3), rs.getString(4)));
            }
        }
        return list;
    }
}
