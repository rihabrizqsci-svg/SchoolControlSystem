package control.school.com.ui.message;

import control.school.com.model.exception.ServiceException;
import control.school.com.model.interfaces.Communicable;
import control.school.com.model.message.Message;
import control.school.com.model.user.Teacher;
import control.school.com.model.user.User;
import control.school.com.service.MessageService;
import control.school.com.ui.common.BaseDashboard;
import control.school.com.ui.common.BasePage;
import control.school.com.ui.common.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * صفحة الرسائل المشتركة بين المعلم وولي الأمر:
 * صندوق الوارد والمرسل، وقراءة الرسالة، وكتابة رسالة جديدة، والرد.
 * <p>تظهر فقط للمستخدمين الذين يطبقون الواجهة {@link Communicable}.</p>
 */
public class MessagesPage extends BasePage {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd  HH:mm");

    private final User user;
    private final MessageService service = new MessageService();
    private final JToggleButton btnInbox = tab("الوارد");
    private final JToggleButton btnSent = tab("المرسل");
    private final DefaultTableModel model = UITheme.readOnlyModel("الحالة", "من / إلى", "بخصوص الطالب", "العنوان", "التاريخ");
    private final JTable table = UITheme.table(model);
    private final JLabel lblTitle = UITheme.title(" ");
    private final JLabel lblMeta = UITheme.muted(" ");
    private final JTextArea txtBody = new JTextArea();
    private final JTextArea txtOriginal = new JTextArea();
    private final JScrollPane originalScroll = new JScrollPane(txtOriginal);
    private final JButton btnReply = UITheme.button("رد", UITheme.ACCENT, "reply");
    private List<Message> current = List.of();

    public MessagesPage(User user) {
        super("الرسائل", user instanceof Teacher
                ? "مراسلة أولياء أمور الطلاب واستقبال ردودهم"
                : "مراسلة معلمي أبنائك واستقبال رسائلهم");
        this.user = user;

        ButtonGroup group = new ButtonGroup();
        group.add(btnInbox);
        group.add(btnSent);
        btnInbox.setSelected(true);
        styleTabs();

        JButton btnNew = UITheme.button("رسالة جديدة", UITheme.SUCCESS, "message");
        JButton btnRefresh = UITheme.button("تحديث", UITheme.PRIMARY, "refresh");
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.add(UITheme.row(btnInbox, btnSent), BorderLayout.LINE_START);
        toolbar.add(UITheme.row(btnNew, btnReply, btnRefresh), BorderLayout.LINE_END);

        table.setAutoCreateRowSorter(false);
        table.getColumnModel().getColumn(0).setMaxWidth(90);
        table.getColumnModel().getColumn(4).setPreferredWidth(140);

        // لوحة قراءة الرسالة
        for (JTextArea a : new JTextArea[]{txtBody, txtOriginal}) {
            a.setEditable(false);
            a.setLineWrap(true);
            a.setWrapStyleWord(true);
            a.setBorder(new EmptyBorder(10, 12, 10, 12));
        }
        txtBody.setFont(UITheme.font(Font.PLAIN, 15));
        txtOriginal.setFont(UITheme.font(Font.PLAIN, 13));
        txtOriginal.setForeground(UITheme.MUTED);
        txtOriginal.setBackground(UITheme.BG);
        lblTitle.setFont(UITheme.font(Font.BOLD, 17));

        JPanel heads = new JPanel(new GridLayout(2, 1, 0, 2));
        heads.setOpaque(false);
        heads.add(lblTitle);
        heads.add(lblMeta);
        JScrollPane bodyScroll = new JScrollPane(txtBody);
        bodyScroll.setBorder(null);
        originalScroll.setBorder(null);
        originalScroll.setPreferredSize(new Dimension(0, 90));
        originalScroll.setVisible(false);
        JPanel texts = new JPanel(new BorderLayout(0, 6));
        texts.setOpaque(false);
        texts.add(bodyScroll, BorderLayout.CENTER);
        texts.add(originalScroll, BorderLayout.SOUTH);
        JPanel reader = UITheme.card(new BorderLayout(0, 8));
        reader.add(heads, BorderLayout.NORTH);
        reader.add(texts, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, UITheme.scroll(table), reader);
        split.setResizeWeight(0.55);
        split.setBorder(null);
        split.setOpaque(false);

        body.add(toolbar, BorderLayout.NORTH);
        body.add(split, BorderLayout.CENTER);

        btnInbox.addActionListener(e -> load());
        btnSent.addActionListener(e -> load());
        btnRefresh.addActionListener(e -> load());
        btnNew.addActionListener(e -> compose());
        btnReply.addActionListener(e -> reply());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showSelected();
        });
        clearReader();
    }

    private static JToggleButton tab(String text) {
        JToggleButton b = new JToggleButton(text);
        b.setUI(new javax.swing.plaf.basic.BasicToggleButtonUI());
        b.setFont(UITheme.font(Font.BOLD, 14));
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(8, 22, 8, 22));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void styleTabs() {
        for (JToggleButton b : new JToggleButton[]{btnInbox, btnSent}) {
            b.setBackground(b.isSelected() ? UITheme.PRIMARY : Color.WHITE);
            b.setForeground(b.isSelected() ? Color.WHITE : UITheme.TEXT);
        }
    }

    private boolean inbox() {
        return btnInbox.isSelected();
    }

    @Override
    public void onShow() {
        load();
    }

    private void load() {
        styleTabs();
        try {
            current = inbox() ? service.getInbox(user.getUsername()) : service.getSent(user.getUsername());
            model.setRowCount(0);
            for (Message m : current) {
                String status = inbox() ? (m.isRead() ? "مقروءة" : "● جديدة") : (m.isRead() ? "قُرئت" : "لم تُقرأ");
                model.addRow(new Object[]{status, inbox() ? m.getSenderName() : m.getReceiverName(),
                        m.getStudentName(), m.getTitle(), m.getSentAt() == null ? "" : m.getSentAt().format(TIME)});
            }
            btnReply.setEnabled(inbox());
            clearReader();
            updateBadge();
        } catch (ServiceException e) {
            showError(e);
        }
    }

    private void updateBadge() throws ServiceException {
        int unread = service.countUnread(user.getUsername());
        BaseDashboard dashboard = (BaseDashboard) SwingUtilities.getAncestorOfClass(BaseDashboard.class, this);
        if (dashboard != null) dashboard.setBadge(this, unread);
    }

    private void clearReader() {
        lblTitle.setText(current.isEmpty() ? "لا توجد رسائل" : "اختر رسالة لعرضها");
        lblMeta.setText(" ");
        txtBody.setText("");
        originalScroll.setVisible(false);
    }

    private Message selected() {
        int row = table.getSelectedRow();
        return row < 0 || row >= current.size() ? null : current.get(row);
    }

    private void showSelected() {
        Message m = selected();
        if (m == null) return;
        lblTitle.setText(m.getTitle());
        String who = inbox() ? "من: " + m.getSenderName() : "إلى: " + m.getReceiverName();
        String student = m.getStudentId() == null ? "" : "    |    بخصوص الطالب: " + m.getStudentName();
        String time = m.getSentAt() == null ? "" : "    |    " + m.getSentAt().format(TIME);
        lblMeta.setText(who + student + time);
        txtBody.setText(m.getBody());
        txtBody.setCaretPosition(0);
        try {
            Message original = service.getOriginal(user, m);
            originalScroll.setVisible(original != null);
            originalScroll.getParent().revalidate();
            if (original != null) {
                txtOriginal.setText("رداً على رسالة " + original.getSenderName() + " بعنوان \"" + original.getTitle()
                        + "\":\n" + original.getBody());
                txtOriginal.setCaretPosition(0);
            }
            if (inbox() && !m.isRead()) {
                service.markRead(m);
                model.setValueAt("مقروءة", table.getSelectedRow(), 0);
                updateBadge();
            }
        } catch (ServiceException e) {
            showError(e);
        }
    }

    private void compose() {
        ComposeMessageDialog dlg = new ComposeMessageDialog(SwingUtilities.getWindowAncestor(this), user, (String) null);
        dlg.setVisible(true);
        if (dlg.isSent()) {
            btnSent.setSelected(true);
            load();
        }
    }

    private void reply() {
        Message m = selected();
        if (m == null) {
            UITheme.error(this, "اختر رسالة من صندوق الوارد للرد عليها");
            return;
        }
        ComposeMessageDialog dlg = new ComposeMessageDialog(SwingUtilities.getWindowAncestor(this), user, m);
        dlg.setVisible(true);
        if (dlg.isSent()) UITheme.info(this, "يمكنك رؤية ردك في صندوق \"المرسل\"");
    }
}
