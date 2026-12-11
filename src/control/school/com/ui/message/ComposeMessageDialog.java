package control.school.com.ui.message;

import control.school.com.model.exception.ServiceException;
import control.school.com.model.exception.ValidationException;
import control.school.com.model.message.Contact;
import control.school.com.model.message.Message;
import control.school.com.model.user.Guardian;
import control.school.com.model.user.Student;
import control.school.com.model.user.Teacher;
import control.school.com.model.user.User;
import control.school.com.service.MessageService;
import control.school.com.service.StudentService;
import control.school.com.ui.common.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.List;

/**
 * نافذة كتابة رسالة جديدة أو الرد على رسالة:
 * <ul>
 *   <li>المعلم يختار ولي الأمر (ومعه اسم الطالب).</li>
 *   <li>ولي الأمر يختار ابنه ثم المعلم.</li>
 *   <li>في وضع الرد يكون المستقبل والعنوان محددين مسبقاً.</li>
 * </ul>
 */
public class ComposeMessageDialog extends JDialog {

    private static final int MAX_LENGTH = 2000;

    private final User user;
    private final Message original;   // null = رسالة جديدة
    private final MessageService service = new MessageService();
    private final JComboBox<Contact> cmbTo = UITheme.combo();
    private final JComboBox<Student> cmbChild = UITheme.combo();
    private final JTextField txtTitle = UITheme.field(30);
    private final JTextArea txtBody = new JTextArea(8, 30);
    private final JLabel lblCount = UITheme.muted("0 / " + MAX_LENGTH);
    private boolean sent = false;

    /**
     * رسالة جديدة.
     *
     * @param owner     النافذة الأم
     * @param user      المرسل (معلم أو ولي أمر)
     * @param studentId الطالب المختار مسبقاً (لولي الأمر)، أو {@code null}
     */
    public ComposeMessageDialog(Window owner, User user, String studentId) {
        this(owner, user, null, studentId);
    }

    /**
     * رد على رسالة.
     *
     * @param owner    النافذة الأم
     * @param user     المرسل
     * @param original الرسالة التي نرد عليها
     */
    // OOP: Overloading (Constructor) — مُشيد لرسالة جديدة، ومُشيد للرد
    public ComposeMessageDialog(Window owner, User user, Message original) {
        this(owner, user, original, original.getStudentId());
    }

    private ComposeMessageDialog(Window owner, User user, Message original, String studentId) {
        super(owner, original == null ? "رسالة جديدة" : "الرد على رسالة", ModalityType.APPLICATION_MODAL);
        this.user = user;
        this.original = original;

        txtBody.setLineWrap(true);
        txtBody.setWrapStyleWord(true);
        UITheme.styleInput(txtBody);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(18, 22, 8, 22));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.fill = GridBagConstraints.HORIZONTAL;
        int row = 0;

        if (original == null) {
            if (user instanceof Guardian) {
                addRow(form, g, row++, "بخصوص الابن", cmbChild);
            }
            addRow(form, g, row++, user instanceof Teacher ? "إلى ولي الأمر" : "إلى المعلم", cmbTo);
            loadLists(studentId);
        } else {
            JLabel to = UITheme.label(original.getSenderName() + "  (" + original.getSender() + ")");
            to.setFont(UITheme.font(Font.BOLD, 14));
            addRow(form, g, row++, "إلى", to);
            if (original.getStudentId() != null) {
                addRow(form, g, row++, "بخصوص الطالب", UITheme.label(original.getStudentName()));
            }
            txtTitle.setText(original.getTitle().startsWith("رد: ") ? original.getTitle() : "رد: " + original.getTitle());
            txtTitle.setEditable(false);
        }
        addRow(form, g, row++, "العنوان", txtTitle);

        g.gridy = row++;
        g.gridx = 0;
        g.weightx = 0;
        g.anchor = GridBagConstraints.FIRST_LINE_START;
        form.add(UITheme.label("نص الرسالة"), g);
        g.gridx = 1;
        g.weightx = 1;
        g.weighty = 1;
        g.fill = GridBagConstraints.BOTH;
        form.add(UITheme.scroll(txtBody), g);
        g.gridy = row++;
        g.weighty = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        form.add(lblCount, g);

        if (original != null) {
            JTextArea quoted = new JTextArea(original.getSenderName() + " كتب:\n" + original.getBody());
            quoted.setEditable(false);
            quoted.setLineWrap(true);
            quoted.setWrapStyleWord(true);
            quoted.setBackground(UITheme.BG);
            quoted.setForeground(UITheme.MUTED);
            quoted.setFont(UITheme.font(Font.PLAIN, 13));
            quoted.setBorder(new EmptyBorder(8, 10, 8, 10));
            g.gridy = row;
            g.gridx = 0;
            g.gridwidth = 2;
            form.add(quoted, g);
        }

        JButton btnSend = UITheme.button(original == null ? "إرسال" : "إرسال الرد", UITheme.SUCCESS, "send");
        JButton btnCancel = UITheme.button("إلغاء", UITheme.MUTED);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 12));
        actions.setBackground(Color.WHITE);
        actions.add(btnSend);
        actions.add(btnCancel);

        JPanel root = new JPanel(new BorderLayout());
        root.add(form, BorderLayout.CENTER);
        root.add(actions, BorderLayout.SOUTH);
        setContentPane(root);
        UITheme.rtl(root);

        txtBody.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { updateCount(); }
            @Override public void removeUpdate(DocumentEvent e) { updateCount(); }
            @Override public void changedUpdate(DocumentEvent e) { updateCount(); }
        });
        btnSend.addActionListener(e -> send());
        btnCancel.addActionListener(e -> dispose());
        setSize(620, original == null ? 470 : 560);
        setLocationRelativeTo(owner);
    }

    private void addRow(JPanel p, GridBagConstraints g, int row, String label, JComponent field) {
        g.gridy = row;
        g.gridx = 0;
        g.weightx = 0;
        p.add(UITheme.label(label), g);
        g.gridx = 1;
        g.weightx = 1;
        p.add(field, g);
    }

    private void loadLists(String studentId) {
        try {
            if (user instanceof Guardian) {
                List<Student> children = new StudentService().getChildren(user.getUsername());
                for (Student s : children) {
                    cmbChild.addItem(s);
                    if (s.getStudentId().equals(studentId)) cmbChild.setSelectedItem(s);
                }
                cmbChild.setRenderer(new DefaultListCellRenderer() {
                    @Override
                    public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                                  boolean isSelected, boolean cellHasFocus) {
                        super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                        if (value instanceof Student s) setText(s.getFullName() + " — " + s.getGradeLevel());
                        setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
                        return this;
                    }
                });
            }
            for (Contact c : service.getContacts(user)) {
                cmbTo.addItem(c);
                // المعلم: اختيار ولي أمر الطالب المحدد مسبقاً (مثلاً من تقرير الغياب)
                if (studentId != null && studentId.equals(c.studentId())) cmbTo.setSelectedItem(c);
            }
            if (cmbTo.getItemCount() == 0) {
                UITheme.info(this, user instanceof Teacher
                        ? "لا يوجد أولياء أمور مرتبطون بالطلاب بعد."
                        : "لا يوجد معلمون مسجلون بعد.");
            }
        } catch (ServiceException e) {
            UITheme.error(this, e);
        }
    }

    private void updateCount() {
        int n = txtBody.getText().length();
        lblCount.setText(n + " / " + MAX_LENGTH);
        lblCount.setForeground(n > MAX_LENGTH ? UITheme.DANGER : UITheme.MUTED);
    }

    private void send() {
        try {
            if (original != null) {
                service.reply(user, original, txtBody.getText());
            } else {
                Contact to = (Contact) cmbTo.getSelectedItem();
                String studentId = to == null ? null : to.studentId();
                if (user instanceof Guardian) {
                    Student child = (Student) cmbChild.getSelectedItem();
                    studentId = child == null ? null : child.getStudentId();
                }
                Message m = new Message(user.getUsername(), to == null ? null : to.username(), studentId,
                        txtTitle.getText(), txtBody.getText(), null);
                service.send(user, m);
            }
            sent = true;
            UITheme.info(this, "تم إرسال الرسالة بنجاح");
            dispose();
        } catch (ValidationException ex) {
            UITheme.error(this, ex.getMessage());
        } catch (ServiceException ex) {
            UITheme.error(this, ex);
        }
    }

    /** يملأ عنوان الرسالة ونصها مسبقاً (يمكن تعديلهما قبل الإرسال). */
    public void setDraft(String title, String body) {
        txtTitle.setText(title);
        txtBody.setText(body);
    }

    /** @return {@code true} إذا أُرسلت الرسالة */
    public boolean isSent() {
        return sent;
    }
}
