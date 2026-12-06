package control.school.com.presentation;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;

/**
 * ألوان وخطوط ودوال مساعدة موحدة لكل الشاشات
 */
public final class UITheme {

    public static final Color PRIMARY = new Color(0x1F, 0x4E, 0x79);
    public static final Color PRIMARY_DARK = new Color(0x15, 0x36, 0x55);
    public static final Color SIDEBAR_HOVER = new Color(0x24, 0x5A, 0x8A);
    public static final Color ACCENT = new Color(0x2E, 0x86, 0xC1);
    public static final Color SUCCESS = new Color(0x2E, 0x7D, 0x32);
    public static final Color WARNING = new Color(0xEF, 0x8F, 0x00);
    public static final Color DANGER = new Color(0xC6, 0x28, 0x28);
    public static final Color BG = new Color(0xF3, 0xF5, 0xF8);
    public static final Color CARD = Color.WHITE;
    public static final Color BORDER = new Color(0xDC, 0xE1, 0xE7);
    public static final Color TEXT = new Color(0x1F, 0x29, 0x33);
    public static final Color MUTED = new Color(0x6B, 0x77, 0x85);
    public static final Color ROW_ALT = new Color(0xF7, 0xF9, 0xFC);

    public static final String FONT_NAME = pickFont();

    /** اسم النظام */
    public static final String APP_NAME = "نظام الكنترول المدرسي";
    /** رقم الإصدار */
    public static final String APP_VERSION = "الإصدار 3.0";
    /** حقوق التصميم والتطوير */
    public static final String DEVELOPER = "تصميم وتطوير: م. رحاب النويصري";

    private UITheme() {
    }

    // اختيار خط يدعم العربية (Segoe UI أو Tahoma على ويندوز)
    private static String pickFont() {
        String[] preferred = {"Segoe UI", "Tahoma", "Arial", "DejaVu Sans"};
        String[] available = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String p : preferred) {
            for (String a : available) {
                if (a.equalsIgnoreCase(p) && new Font(a, Font.PLAIN, 12).canDisplay('ع')) {
                    return a;
                }
            }
        }
        return Font.DIALOG;
    }

    public static Font font(int style, int size) {
        return new Font(FONT_NAME, style, size);
    }

    // يُستدعى مرة واحدة عند بداية البرنامج
    public static void init() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("Look and feel not applied: " + e.getMessage());
        }
        Font base = font(Font.PLAIN, 14);
        String[] keys = {"Label.font", "Button.font", "TextField.font", "PasswordField.font", "TextArea.font",
                "ComboBox.font", "Table.font", "TableHeader.font", "OptionPane.messageFont",
                "OptionPane.buttonFont", "Spinner.font", "TabbedPane.font", "CheckBox.font", "List.font"};
        for (String k : keys) {
            UIManager.put(k, base);
        }
    }

    public static void rtl(Component c) {
        c.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
    }

    // زر ملون (BasicButtonUI حتى يظهر اللون على ويندوز)
    public static JButton button(String text, Color bg) {
        JButton b = new JButton(text);
        b.setUI(new BasicButtonUI());
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFont(font(Font.BOLD, 14));
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(8, 18, 8, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /**
     * نسخة محمّلة (Overloaded) من {@link #button(String, Color)} تضيف أيقونة بيضاء بجانب النص.
     *
     * @param text     النص
     * @param bg       لون الخلفية
     * @param iconName اسم الأيقونة في مجلد icons
     * @return الزر
     */
    // OOP: Overloading (Method) — button بدون أيقونة، و button مع أيقونة
    public static JButton button(String text, Color bg, String iconName) {
        JButton b = button(text, bg);
        b.setIcon(Icons.white(iconName, 18));
        b.setIconTextGap(8);
        return b;
    }

    /** @return سطر حقوق التصميم والتطوير */
    public static JLabel credit(Color color) {
        JLabel l = new JLabel(DEVELOPER, SwingConstants.CENTER);
        l.setFont(font(Font.PLAIN, 12));
        l.setForeground(color);
        return l;
    }

    public static JLabel title(String text) {
        JLabel l = new JLabel(text);
        l.setFont(font(Font.BOLD, 22));
        l.setForeground(TEXT);
        return l;
    }

    public static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(font(Font.PLAIN, 14));
        l.setForeground(TEXT);
        return l;
    }

    public static JLabel muted(String text) {
        JLabel l = new JLabel(text);
        l.setFont(font(Font.PLAIN, 13));
        l.setForeground(MUTED);
        return l;
    }

    public static JTextField field(int columns) {
        JTextField f = new JTextField(columns);
        styleInput(f);
        return f;
    }

    public static JPasswordField passwordField(int columns) {
        JPasswordField f = new JPasswordField(columns);
        styleInput(f);
        return f;
    }

    public static void styleInput(JComponent c) {
        c.setFont(font(Font.PLAIN, 14));
        c.setBorder(BorderFactory.createCompoundBorder(new LineBorder(BORDER, 1, true), new EmptyBorder(6, 8, 6, 8)));
    }

    public static <T> JComboBox<T> combo() {
        JComboBox<T> c = new JComboBox<>();
        c.setFont(font(Font.PLAIN, 14));
        c.setBackground(Color.WHITE);
        c.setPreferredSize(new Dimension(180, 32));
        return c;
    }

    // بطاقة بيضاء بحدود خفيفة
    public static JPanel card(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBackground(CARD);
        p.setBorder(BorderFactory.createCompoundBorder(new LineBorder(BORDER, 1, true), new EmptyBorder(14, 16, 14, 16)));
        return p;
    }

    // نموذج جدول للقراءة فقط
    public static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static JTable table(DefaultTableModel model) {
        JTable t = new JTable(model);
        styleTable(t);
        return t;
    }

    public static void styleTable(JTable t) {
        t.setFont(font(Font.PLAIN, 14));
        t.setRowHeight(32);
        t.setShowVerticalLines(false);
        t.setGridColor(BORDER);
        t.setSelectionBackground(new Color(0xD6, 0xE8, 0xF7));
        t.setSelectionForeground(TEXT);
        t.setFillsViewportHeight(true);
        t.setAutoCreateRowSorter(true);
        t.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(0, 36));
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
        headerRenderer.setBackground(PRIMARY);
        headerRenderer.setForeground(Color.WHITE);
        headerRenderer.setFont(font(Font.BOLD, 14));
        headerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        headerRenderer.setOpaque(true);
        headerRenderer.setBorder(new EmptyBorder(8, 6, 8, 6));
        h.setDefaultRenderer(headerRenderer);

        DefaultTableCellRenderer cell = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) c.setBackground(row % 2 == 0 ? Color.WHITE : ROW_ALT);
                setHorizontalAlignment(SwingConstants.CENTER);
                return c;
            }
        };
        t.setDefaultRenderer(Object.class, cell);
    }

    public static JScrollPane scroll(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(new LineBorder(BORDER, 1));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    // صف أفقي من العناصر (يُستخدم لشريط البحث والأزرار)
    public static JPanel row(Component... items) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        p.setOpaque(false);
        for (Component c : items) p.add(c);
        return p;
    }

    public static void info(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "تم", JOptionPane.INFORMATION_MESSAGE);
    }

    // OOP: Overloading (Method) — error برسالة نصية، ونسخة ثانية تستقبل الاستثناء نفسه
    public static void error(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "خطأ", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * نسخة محمّلة (Overloaded) تعرض رسالة الاستثناء.
     *
     * @param parent النافذة الأم
     * @param e      الاستثناء
     */
    public static void error(Component parent, Exception e) {
        error(parent, e.getMessage());
    }

    public static boolean confirm(Component parent, String msg) {
        return JOptionPane.showConfirmDialog(parent, msg, "تأكيد", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}
