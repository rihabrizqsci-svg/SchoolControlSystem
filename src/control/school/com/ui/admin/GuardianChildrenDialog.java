package control.school.com.ui.admin;

import control.school.com.model.exception.ServiceException;
import control.school.com.model.user.Student;
import control.school.com.service.StudentService;
import control.school.com.ui.common.Icons;
import control.school.com.ui.common.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * نافذة "أبناء ولي الأمر" للمدير: تحديد الطلاب المرتبطين بولي أمر معين.
 * <p>ولي الأمر يرى في حسابه هؤلاء الأبناء فقط، ولا يستطيع رؤية أي طالب آخر أو رسائله.</p>
 */
public class GuardianChildrenDialog extends JDialog {

    private final String guardian;
    private final StudentService service = new StudentService();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ابن له", "رقم القيد", "اسم الطالب", "الصف", "ولي الأمر الحالي"}, 0) {
        @Override
        public Class<?> getColumnClass(int c) {
            return c == 0 ? Boolean.class : String.class;
        }

        @Override
        public boolean isCellEditable(int r, int c) {
            return c == 0;
        }
    };
    private final JTable table = new JTable(model);
    private final JLabel lblCount = UITheme.label(" ");
    private boolean saved;

    public GuardianChildrenDialog(Window owner, String guardian, String guardianName) {
        super(owner, "أبناء ولي الأمر: " + guardianName, ModalityType.APPLICATION_MODAL);
        this.guardian = guardian;

        UITheme.styleTable(table);
        table.setAutoCreateRowSorter(true);
        table.getColumnModel().getColumn(0).setMaxWidth(80);

        JLabel title = UITheme.title("أبناء " + guardianName);
        title.setIcon(Icons.get("family", 30, UITheme.PRIMARY));
        title.setIconTextGap(12);
        JLabel hint = UITheme.muted("علّم على أبناء ولي الأمر فقط. الطالب له ولي أمر واحد؛ "
                + "إذا علّمت طالباً مرتبطاً بولي أمر آخر سينتقل إلى هذا الولي.");
        JPanel head = new JPanel(new GridLayout(2, 1, 0, 4));
        head.setOpaque(false);
        head.add(title);
        head.add(hint);

        JButton btnSave = UITheme.button("حفظ", UITheme.SUCCESS, "save");
        JButton btnCancel = UITheme.button("إلغاء", UITheme.MUTED);
        JPanel south = new JPanel(new BorderLayout());
        south.setOpaque(false);
        south.add(lblCount, BorderLayout.LINE_START);
        south.add(UITheme.row(btnSave, btnCancel), BorderLayout.LINE_END);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(UITheme.BG);
        root.setBorder(new EmptyBorder(18, 20, 16, 20));
        root.add(head, BorderLayout.NORTH);
        root.add(UITheme.scroll(table), BorderLayout.CENTER);
        root.add(south, BorderLayout.SOUTH);
        setContentPane(root);
        UITheme.rtl(root);

        load();
        model.addTableModelListener(e -> updateCount());
        btnSave.addActionListener(e -> save());
        btnCancel.addActionListener(e -> dispose());
        setSize(820, 560);
        setLocationRelativeTo(owner);
    }

    private void load() {
        try {
            Map<String, String> links = service.getGuardianLinks();
            for (Student s : service.search()) {
                String g = links.getOrDefault(s.getStudentId(), "");
                model.addRow(new Object[]{guardian.equals(g), s.getStudentId(), s.getFullName(), s.getGradeLevel(),
                        g.isEmpty() ? "—" : g});
            }
            updateCount();
        } catch (ServiceException e) {
            UITheme.error(this, e);
        }
    }

    private void updateCount() {
        int n = 0;
        for (int r = 0; r < model.getRowCount(); r++) if (Boolean.TRUE.equals(model.getValueAt(r, 0))) n++;
        lblCount.setText("عدد الأبناء المحددين: " + n);
    }

    private void save() {
        if (table.isEditing()) table.getCellEditor().stopCellEditing();
        List<String> codes = new ArrayList<>();
        List<String> moved = new ArrayList<>();
        for (int r = 0; r < model.getRowCount(); r++) {
            if (Boolean.TRUE.equals(model.getValueAt(r, 0))) {
                codes.add((String) model.getValueAt(r, 1));
                String current = (String) model.getValueAt(r, 4);
                if (!"—".equals(current) && !guardian.equals(current)) moved.add(model.getValueAt(r, 2) + " (من " + current + ")");
            }
        }
        if (!moved.isEmpty() && !UITheme.confirm(this, "سيتم نقل هؤلاء الطلاب من ولي أمرهم الحالي:\n"
                + String.join("\n", moved) + "\n\nمتابعة؟")) return;
        try {
            service.setChildren(guardian, codes);
            saved = true;
            UITheme.info(this, "تم حفظ أبناء ولي الأمر (" + codes.size() + ")");
            dispose();
        } catch (ServiceException e) {
            UITheme.error(this, e);
        }
    }

    /** @return {@code true} إذا حُفظت التغييرات */
    public boolean isSaved() {
        return saved;
    }
}
