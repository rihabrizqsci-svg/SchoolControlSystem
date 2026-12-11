package control.school.com.ui.common;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyEvent;

/**
 * نافذة رسائل حديثة بالعربي (بدلاً من JOptionPane): أيقونة ملونة، ونص يلتف على عدة أسطر
 * من اليمين لليسار دون أن يتقطع، وأزرار عربية.
 */
public class MessageDialog extends JDialog {

    /** نوع الرسالة: يحدد اللون والأيقونة والعنوان */
    public enum Type {
        INFO("تم", "success", new Color(0x10, 0xB9, 0x81)),
        ERROR("تنبيه", "error", new Color(0xE1, 0x1D, 0x48)),
        WARNING("تحذير", "warning", new Color(0xF5, 0x9E, 0x0B)),
        QUESTION("تأكيد", "question", new Color(0x3B, 0x82, 0xF6));

        private final String title;
        private final String icon;
        private final Color color;

        Type(String title, String icon, Color color) {
            this.title = title;
            this.icon = icon;
            this.color = color;
        }
    }

    private boolean confirmed;

    private MessageDialog(Component parent, String message, Type type) {
        super(parent == null ? null : SwingUtilities.getWindowAncestor(parent), type.title, ModalityType.APPLICATION_MODAL);

        JLabel icon = new JLabel(Icons.badge(type.icon, 52, type.color));
        icon.setVerticalAlignment(SwingConstants.TOP);

        JLabel title = new JLabel(type.title);
        title.setFont(UITheme.font(Font.BOLD, 18));
        title.setForeground(type.color.darker());

        // JTextArea يلف النص العربي على أسطر كاملة بدل قطعه
        JTextArea text = new JTextArea(message == null ? "" : message);
        text.setEditable(false);
        text.setFocusable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setOpaque(false);
        text.setFont(UITheme.font(Font.PLAIN, 15));
        text.setForeground(UITheme.TEXT);
        text.setBorder(null);
        text.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        text.setSize(new Dimension(380, Short.MAX_VALUE));   // لحساب الارتفاع المناسب
        text.setPreferredSize(new Dimension(380, text.getPreferredSize().height));

        JPanel texts = new JPanel(new BorderLayout(0, 6));
        texts.setOpaque(false);
        texts.add(title, BorderLayout.NORTH);
        texts.add(text, BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout(16, 0));
        content.setBackground(Color.WHITE);
        content.setBorder(new EmptyBorder(22, 22, 14, 22));
        content.add(icon, BorderLayout.LINE_START);
        content.add(texts, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 12));
        buttons.setBackground(new Color(0xF7, 0xF9, 0xFC));
        buttons.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER));
        JButton ok;
        if (type == Type.QUESTION) {
            ok = UITheme.button("نعم", type.color, "check");
            JButton no = UITheme.button("لا", UITheme.MUTED);
            no.addActionListener(e -> dispose());
            buttons.add(ok);
            buttons.add(no);
        } else {
            ok = UITheme.button("موافق", type.color, "check");
            buttons.add(ok);
        }
        ok.addActionListener(e -> {
            confirmed = true;
            dispose();
        });

        JPanel root = new JPanel(new BorderLayout());
        root.setBorder(BorderFactory.createMatteBorder(4, 0, 0, 0, type.color));
        root.add(content, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);
        UITheme.rtl(root);

        getRootPane().setDefaultButton(ok);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        setResizable(false);
        pack();
        setLocationRelativeTo(parent);
    }

    /** يعرض رسالة. */
    public static void show(Component parent, String message, Type type) {
        new MessageDialog(parent, message, type).setVisible(true);
    }

    /** @return {@code true} إذا ضغط المستخدم "نعم" */
    public static boolean ask(Component parent, String message) {
        MessageDialog d = new MessageDialog(parent, message, Type.QUESTION);
        d.setVisible(true);
        return d.confirmed;
    }
}
