package control.school.com.ui.common;

import control.school.com.model.exception.ServiceException;
import control.school.com.model.exception.ValidationException;
import control.school.com.model.user.User;
import control.school.com.service.UserService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;

/**
 * شاشة تغيير كلمة المرور لكل المستخدمين: كلمة المرور الحالية، والجديدة، وتأكيدها،
 * مع مؤشر لقوة كلمة المرور وخيار إظهار الأحرف.
 */
public class ChangePasswordDialog extends JDialog {

    private static final String[] STRENGTH_TEXT = {"", "ضعيفة", "متوسطة", "جيدة", "قوية"};
    private static final Color[] STRENGTH_COLOR = {UITheme.BORDER, UITheme.DANGER, UITheme.WARNING,
            UITheme.ACCENT, UITheme.SUCCESS};

    private final User user;
    private final JPasswordField txtCurrent = UITheme.passwordField(22);
    private final JPasswordField txtNew = UITheme.passwordField(22);
    private final JPasswordField txtConfirm = UITheme.passwordField(22);
    private final JProgressBar strengthBar = new JProgressBar(0, 4);
    private final JLabel lblStrength = UITheme.muted(" ");
    private final JLabel lblMatch = UITheme.muted(" ");

    public ChangePasswordDialog(Window owner, User user) {
        super(owner, "تغيير كلمة المرور", ModalityType.APPLICATION_MODAL);
        this.user = user;

        // رأس النافذة
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(UITheme.PRIMARY);
        header.setBorder(new EmptyBorder(16, 22, 16, 22));
        JLabel icon = new JLabel(Icons.white("key", 34));
        JPanel titles = new JPanel(new GridLayout(2, 1));
        titles.setOpaque(false);
        JLabel title = new JLabel("تغيير كلمة المرور");
        title.setFont(UITheme.font(Font.BOLD, 19));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("الحساب: " + user.getUsername());
        sub.setFont(UITheme.font(Font.PLAIN, 13));
        sub.setForeground(new Color(0xC9, 0xDB, 0xEC));
        titles.add(title);
        titles.add(sub);
        header.add(icon, BorderLayout.LINE_START);
        header.add(titles, BorderLayout.CENTER);

        // الحقول
        strengthBar.setPreferredSize(new Dimension(0, 8));
        strengthBar.setBorderPainted(false);
        strengthBar.setBackground(UITheme.BORDER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(18, 24, 6, 24));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        int y = 0;
        g.gridy = y++; g.insets = new Insets(0, 0, 4, 0);
        form.add(UITheme.label("كلمة المرور الحالية"), g);
        g.gridy = y++; g.insets = new Insets(0, 0, 14, 0);
        form.add(txtCurrent, g);
        g.gridy = y++; g.insets = new Insets(0, 0, 4, 0);
        form.add(UITheme.label("كلمة المرور الجديدة (" + UserService.MIN_PASSWORD_LENGTH + " أحرف على الأقل)"), g);
        g.gridy = y++;
        form.add(txtNew, g);
        g.gridy = y++; g.insets = new Insets(2, 0, 0, 0);
        form.add(strengthBar, g);
        g.gridy = y++; g.insets = new Insets(2, 0, 12, 0);
        form.add(lblStrength, g);
        g.gridy = y++; g.insets = new Insets(0, 0, 4, 0);
        form.add(UITheme.label("تأكيد كلمة المرور الجديدة"), g);
        g.gridy = y++;
        form.add(txtConfirm, g);
        g.gridy = y++; g.insets = new Insets(2, 0, 8, 0);
        form.add(lblMatch, g);

        JCheckBox show = new JCheckBox("إظهار كلمات المرور");
        show.setOpaque(false);
        show.setFont(UITheme.font(Font.PLAIN, 13));
        show.addActionListener(e -> {
            char echo = show.isSelected() ? (char) 0 : '•';
            for (JPasswordField f : new JPasswordField[]{txtCurrent, txtNew, txtConfirm}) f.setEchoChar(echo);
        });
        for (JPasswordField f : new JPasswordField[]{txtCurrent, txtNew, txtConfirm}) f.setEchoChar('•');
        g.gridy = y; g.insets = new Insets(0, 0, 0, 0);
        form.add(show, g);

        JButton btnSave = UITheme.button("حفظ كلمة المرور", UITheme.SUCCESS, "key");
        JButton btnCancel = UITheme.button("إلغاء", UITheme.MUTED);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 14));
        actions.setBackground(Color.WHITE);
        actions.add(btnSave);
        actions.add(btnCancel);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);
        root.add(header, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(actions, BorderLayout.SOUTH);
        setContentPane(root);
        UITheme.rtl(root);

        DocumentListener live = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { updateHints(); }
            @Override public void removeUpdate(DocumentEvent e) { updateHints(); }
            @Override public void changedUpdate(DocumentEvent e) { updateHints(); }
        };
        txtNew.getDocument().addDocumentListener(live);
        txtConfirm.getDocument().addDocumentListener(live);

        btnSave.addActionListener(e -> save());
        btnCancel.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(btnSave);
        setSize(440, 560);
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private void updateHints() {
        String pw = new String(txtNew.getPassword());
        int score = UserService.passwordStrength(pw);
        strengthBar.setValue(score);
        strengthBar.setForeground(STRENGTH_COLOR[score]);
        lblStrength.setText(pw.isEmpty() ? " " : "قوة كلمة المرور: " + STRENGTH_TEXT[Math.max(score, 1)]);

        String confirm = new String(txtConfirm.getPassword());
        if (confirm.isEmpty()) {
            lblMatch.setText(" ");
        } else if (confirm.equals(pw)) {
            lblMatch.setForeground(UITheme.SUCCESS);
            lblMatch.setText("✔ كلمتا المرور متطابقتان");
        } else {
            lblMatch.setForeground(UITheme.DANGER);
            lblMatch.setText("✘ كلمتا المرور غير متطابقتين");
        }
    }

    private void save() {
        try {
            new UserService().changePassword(user, new String(txtCurrent.getPassword()),
                    new String(txtNew.getPassword()), new String(txtConfirm.getPassword()));
            UITheme.info(this, "تم تغيير كلمة المرور بنجاح.\nاستخدم الكلمة الجديدة في الدخول القادم.");
            dispose();
        } catch (ValidationException ex) {
            UITheme.error(this, ex.getMessage());
        } catch (ServiceException ex) {
            UITheme.error(this, ex);
        }
    }
}
