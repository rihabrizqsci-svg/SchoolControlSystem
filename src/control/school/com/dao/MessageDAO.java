package control.school.com.dao;

import control.school.com.model.message.Contact;
import control.school.com.model.message.Message;

import java.sql.SQLException;
import java.util.List;

/**
 * واجهة (Interface) الوصول إلى جدول الرسائل {@code Messages} بين المعلمين وأولياء الأمور.
 * <p>التنفيذ الفعلي على SQL Server في {@link control.school.com.dao.impl.MessageDAOImpl}.</p>
 */
// OOP: Interface — عقد طبقة الوصول للبيانات
public interface MessageDAO {

    /** يحفظ رسالة جديدة. */
    void insert(Message message) throws SQLException;

    /** @return الرسائل الواردة للمستخدم (الأحدث أولاً) */
    List<Message> findInbox(String username) throws SQLException;

    /** @return الرسائل المرسلة من المستخدم (الأحدث أولاً) */
    List<Message> findSent(String username) throws SQLException;

    /** @return الرسالة بالرقم، أو {@code null} */
    Message findById(int id) throws SQLException;

    /** يعلّم الرسالة كمقروءة. */
    void markRead(int id) throws SQLException;

    /** @return عدد الرسائل الواردة غير المقروءة */
    int countUnread(String username) throws SQLException;

    /** @return أولياء الأمور وأبناؤهم (جهات المراسلة للمعلم) */
    List<Contact> findGuardianContacts() throws SQLException;
}
