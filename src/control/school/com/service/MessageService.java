package control.school.com.service;

import control.school.com.dao.DAOFactory;
import control.school.com.dao.MessageDAO;
import control.school.com.dao.StudentDAO;
import control.school.com.dao.SubjectDAO;
import control.school.com.dao.UserDAO;
import control.school.com.model.enums.Role;
import control.school.com.model.exception.ServiceException;
import control.school.com.model.exception.ValidationException;
import control.school.com.model.interfaces.Communicable;
import control.school.com.model.message.Contact;
import control.school.com.model.message.Message;
import control.school.com.model.user.Guardian;
import control.school.com.model.user.Teacher;
import control.school.com.model.user.User;
import control.school.com.model.user.UserAccount;

import java.util.ArrayList;
import java.util.List;

/**
 * خدمة المراسلة بين المعلم وولي الأمر داخل التطبيق: إرسال رسالة، والرد عليها،
 * وصندوق الوارد والمرسل.
 */
public class MessageService extends BaseService {

    private final MessageDAO messageDAO = DAOFactory.getMessageDAO();
    private final UserDAO userDAO = DAOFactory.getUserDAO();
    private final SubjectDAO subjectDAO = DAOFactory.getSubjectDAO();
    private final StudentDAO studentDAO = DAOFactory.getStudentDAO();

    /**
     * يرسل رسالة بعد التحقق من صلاحية المرسل والمستقبل ومن نص الرسالة.
     *
     * @param sender  المرسل (يجب أن يطبق الواجهة {@link Communicable})
     * @param message الرسالة
     * @throws ValidationException إذا كان المرسل لا يراسل هذا المستقبل أو الرسالة ناقصة
     */
    public void send(User sender, Message message) throws ValidationException, ServiceException {
        // OOP: Interface + Polymorphism — نتعامل مع المرسل كـ Communicable دون معرفة نوعه
        if (!(sender instanceof Communicable communicable)) {
            throw new ValidationException("هذا الحساب لا يملك صلاحية المراسلة");
        }
        message.validate();
        UserAccount receiver = execute(() -> userDAO.findByUsername(message.getReceiver()));
        if (receiver == null) {
            throw new ValidationException("المستقبل غير موجود");
        }
        if (!communicable.canMessage(receiver.role())) {
            throw new ValidationException("لا يمكنك مراسلة " + receiver.role().getArabic());
        }
        checkStudentPrivacy(sender, message);
        execute(() -> {
            messageDAO.insert(message);
            return null;
        });
        AuditService.log("إرسال رسالة", "إلى " + message.getReceiver() + " — " + message.getTitle());
    }

    /**
     * الخصوصية: ولي الأمر يراسل فقط بخصوص أبنائه، والمعلم يراسل فقط ولي الأمر الحقيقي للطالب.
     */
    private void checkStudentPrivacy(User sender, Message message) throws ValidationException, ServiceException {
        String studentId = message.getStudentId();
        if (studentId == null || studentId.isBlank()) {
            throw new ValidationException("حدد الطالب الذي تخصه الرسالة");
        }
        String guardianOfStudent = execute(() -> studentDAO.findGuardianOf(studentId));
        String guardian = sender instanceof Guardian ? sender.getUsername() : message.getReceiver();
        if (!guardian.equals(guardianOfStudent)) {
            throw new ValidationException(sender instanceof Guardian
                    ? "هذا الطالب ليس من أبنائك المسجلين"
                    : "ولي الأمر المختار ليس ولي أمر هذا الطالب");
        }
    }

    /**
     * يرد على رسالة واردة: يرسل رسالة جديدة لمرسلها مرتبطة بها.
     */
    public void reply(User sender, Message original, String body) throws ValidationException, ServiceException {
        if (!sender.getUsername().equals(original.getReceiver())) {
            throw new ValidationException("لا يمكنك الرد على رسالة لم تُرسل إليك");
        }
        String title = original.getTitle().startsWith("رد: ") ? original.getTitle() : "رد: " + original.getTitle();
        send(sender, new Message(sender.getUsername(), original.getSender(), original.getStudentId(),
                title, body, original.getId()));
    }

    /** @return الرسائل الواردة */
    public List<Message> getInbox(String username) throws ServiceException {
        return execute(() -> messageDAO.findInbox(username));
    }

    /** @return الرسائل المرسلة */
    public List<Message> getSent(String username) throws ServiceException {
        return execute(() -> messageDAO.findSent(username));
    }

    /**
     * @param user المستخدم الحالي (لا تُعرض الرسالة الأصلية إلا إذا كان طرفاً فيها)
     * @return الرسالة الأصلية التي تم الرد عليها، أو {@code null}
     */
    public Message getOriginal(User user, Message reply) throws ServiceException {
        if (!reply.isReply()) return null;
        Message m = execute(() -> messageDAO.findById(reply.getReplyTo()));
        boolean party = m != null && (user.getUsername().equals(m.getSender()) || user.getUsername().equals(m.getReceiver()));
        return party ? m : null;
    }

    /** يعلّم الرسالة كمقروءة. */
    public void markRead(Message m) throws ServiceException {
        if (m.isRead()) return;
        execute(() -> {
            messageDAO.markRead(m.getId());
            return null;
        });
        m.setRead(true);
    }

    /** @return عدد الرسائل غير المقروءة */
    public int countUnread(String username) throws ServiceException {
        return execute(() -> messageDAO.countUnread(username));
    }

    /**
     * جهات المراسلة حسب نوع المستخدم:
     * المعلم يرى أولياء أمور الطلاب، وولي الأمر يرى المعلمين مع موادهم.
     */
    public List<Contact> getContacts(User user) throws ServiceException {
        if (user instanceof Teacher) {
            return execute(messageDAO::findGuardianContacts);
        }
        return execute(() -> {
            List<Contact> list = new ArrayList<>();
            for (UserAccount t : userDAO.findByRole(Role.TEACHER)) {
                List<String> subjects = subjectDAO.findSubjectsOfTeacher(t.username());
                String name = t.fullName() == null ? t.username() : t.fullName();
                String display = name + (subjects.isEmpty() ? "" : " — " + String.join("، ", subjects));
                list.add(new Contact(t.username(), display, null, null));
            }
            return list;
        });
    }
}
