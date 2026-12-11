package control.school.com.ui.admin;

import control.school.com.model.exception.ServiceException;
import control.school.com.model.exception.ValidationException;
import control.school.com.model.report.ImportRow;
import control.school.com.model.user.Student;
import control.school.com.service.StudentImportService;
import control.school.com.ui.common.Icons;
import control.school.com.ui.common.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * نافذة استيراد الطلاب من Excel: تنزيل النموذج، اختيار الملف، معاينة وفحص كل سطر، ثم الاستيراد.
 */
public class StudentImportDialog extends JDialog {

    private final StudentImportService service = new StudentImportService();
    private final DefaultTableModel model = UITheme.readOnlyModel("السطر", "رقم القيد", "الاسم الكامل", "اسم المستخدم",
            "الصف", "ولي الأمر", "الحالة", "ملاحظة");
    private final JTable table = UITheme.table(model);
    private final JLabel lblFile = UITheme.muted("لم يتم اختيار ملف");
    private final JLabel lblSummary = UITheme.label(" ");
    private final JButton btnImport = UITheme.button("استيراد الطلاب الجاهزين", UITheme.SUCCESS, "import");
    private List<ImportRow> rows = new ArrayList<>();
    private boolean imported;

    public StudentImportDialog(Window owner) {
        super(owner, "استيراد الطلاب من Excel", ModalityType.APPLICATION_MODAL);

        JLabel title = UITheme.title("استيراد الطلاب من ملف Excel");
        title.setIcon(Icons.badge("import", 44, UITheme.PALETTE[5]));
        title.setIconTextGap(12);
        JLabel steps = UITheme.muted("1) نزّل النموذج واملأه    2) اختر الملف    3) راجع الفحص    4) اضغط استيراد");

        JButton btnTemplate = UITheme.button("تنزيل نموذج Excel", UITheme.ACCENT, "template");
        JButton btnChoose = UITheme.button("اختيار ملف Excel", UITheme.PRIMARY, "excel");
        JButton btnClose = UITheme.button("إغلاق", UITheme.MUTED);
        btnImport.setEnabled(false);

        JPanel head = new JPanel(new BorderLayout(0, 8));
        head.setOpaque(false);
        head.add(title, BorderLayout.NORTH);
        head.add(steps, BorderLayout.CENTER);
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.add(UITheme.row(btnTemplate, btnChoose, lblFile), BorderLayout.LINE_START);
        head.add(bar, BorderLayout.SOUTH);

        table.setAutoCreateRowSorter(false);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(7).setPreferredWidth(260);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, s, f, row, col);
                setHorizontalAlignment(SwingConstants.CENTER);
                ImportRow.Status st = row < rows.size() ? rows.get(row).status() : null;
                if (!s) {
                    c.setBackground(st == ImportRow.Status.ERROR ? new Color(0xFD, 0xEC, 0xEC)
                            : st == ImportRow.Status.EXISTS ? new Color(0xFF, 0xF6, 0xE5) : new Color(0xEC, 0xF8, 0xEE));
                }
                c.setForeground(col == 6 && st == ImportRow.Status.ERROR ? UITheme.DANGER
                        : col == 6 && st == ImportRow.Status.READY ? UITheme.SUCCESS : UITheme.TEXT);
                return c;
            }
        });

        JPanel south = new JPanel(new BorderLayout());
        south.setOpaque(false);
        south.add(lblSummary, BorderLayout.LINE_START);
        south.add(UITheme.row(btnImport, btnClose), BorderLayout.LINE_END);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(UITheme.BG);
        root.setBorder(new EmptyBorder(18, 20, 16, 20));
        root.add(head, BorderLayout.NORTH);
        root.add(UITheme.scroll(table), BorderLayout.CENTER);
        root.add(south, BorderLayout.SOUTH);
        setContentPane(root);
        UITheme.rtl(root);

        btnTemplate.addActionListener(e -> saveTemplate());
        btnChoose.addActionListener(e -> choose());
        btnImport.addActionListener(e -> doImport());
        btnClose.addActionListener(e -> dispose());
        setSize(1000, 600);
        setLocationRelativeTo(owner);
    }

    private void saveTemplate() {
        JFileChooser ch = new JFileChooser();
        ch.setSelectedFile(new File("نموذج_استيراد_الطلاب.xlsx"));
        if (ch.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File f = ch.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".xlsx")) f = new File(f.getParentFile(), f.getName() + ".xlsx");
        try {
            service.writeTemplate(f.toPath());
            if (UITheme.confirm(this, "تم حفظ النموذج:\n" + f.getAbsolutePath() + "\n\nهل تريد فتحه في Excel الآن؟")
                    && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(f);
            }
        } catch (Exception ex) {
            UITheme.error(this, "تعذر حفظ النموذج:\n" + ex.getMessage());
        }
    }

    private void choose() {
        JFileChooser ch = new JFileChooser();
        ch.setFileFilter(new FileNameExtensionFilter("ملف Excel (*.xlsx)", "xlsx"));
        if (ch.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File f = ch.getSelectedFile();
        lblFile.setText(f.getName());
        try {
            rows = service.preview(f.toPath());
            model.setRowCount(0);
            int ready = 0, exists = 0, errors = 0;
            for (ImportRow r : rows) {
                Student s = r.student();
                model.addRow(new Object[]{r.rowNo(), s.getStudentId(), s.getFullName(), s.getUsername(), s.getGradeLevel(),
                        r.guardian().isEmpty() ? "—" : r.guardian(), r.status().toString(), r.message()});
                if (r.status() == ImportRow.Status.READY) ready++;
                else if (r.status() == ImportRow.Status.EXISTS) exists++;
                else errors++;
            }
            lblSummary.setText("جاهز: " + ready + "    موجود مسبقاً: " + exists + "    أخطاء: " + errors);
            btnImport.setEnabled(ready > 0);
            btnImport.setText("استيراد " + ready + " طالب");
        } catch (ValidationException ex) {
            UITheme.error(this, ex.getMessage());
        } catch (ServiceException ex) {
            UITheme.error(this, ex);
        }
    }

    private void doImport() {
        if (!UITheme.confirm(this, "استيراد الطلاب الجاهزين الآن؟\n(السطور التي فيها أخطاء أو الموجودة مسبقاً لن تُستورد)")) return;
        try {
            int n = service.importReady(rows);
            imported = n > 0;
            UITheme.info(this, "تم استيراد " + n + " طالب بنجاح");
            dispose();
        } catch (ValidationException ex) {
            UITheme.error(this, ex.getMessage());
        } catch (ServiceException ex) {
            UITheme.error(this, ex);
        }
    }

    /** @return {@code true} إذا أُضيف طلاب */
    public boolean isImported() {
        return imported;
    }
}
