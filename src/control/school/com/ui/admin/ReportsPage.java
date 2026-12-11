package control.school.com.ui.admin;

import control.school.com.model.exception.ServiceException;
import control.school.com.model.report.ReportTable;
import control.school.com.service.report.Report;
import control.school.com.service.report.ReportService;
import control.school.com.ui.common.BasePage;
import control.school.com.ui.common.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.print.PrinterException;
import java.io.File;
import java.io.IOException;
import java.text.MessageFormat;
import java.time.format.DateTimeFormatter;

/**
 * شاشة التقارير: يختار المستخدم التقرير، فيُعرض في جدول ويمكن طباعته أو تصديره إلى Excel (CSV).
 * <p>الشاشة لا تعرف تفاصيل أي تقرير؛ تتعامل معه عبر الواجهة {@link Report} فقط (نمط Strategy).</p>
 */
public class ReportsPage extends BasePage {

    private final ReportService reportService = new ReportService();
    private final JComboBox<Report> cmbReport = UITheme.combo();
    private final JLabel lblDescription = UITheme.muted(" ");
    private final JLabel lblSummary = new JLabel(" ");
    private final JLabel lblGenerated = UITheme.muted(" ");
    private DefaultTableModel model = UITheme.readOnlyModel();
    private final JTable table = UITheme.table(model);
    private ReportTable current;

    /** ينشئ شاشة التقارير. */
    public ReportsPage() {
        super("التقارير", "اختر التقرير ثم اضغط عرض، ويمكنك طباعته أو تصديره إلى Excel");

        for (Report r : reportService.getAvailableReports()) cmbReport.addItem(r);
        cmbReport.setPreferredSize(new Dimension(240, 32));

        JButton btnShow = UITheme.button("عرض التقرير", UITheme.PRIMARY, "reports");
        JButton btnPrint = UITheme.button("طباعة", UITheme.ACCENT, "print");
        JButton btnExport = UITheme.button("تصدير إلى Excel", UITheme.SUCCESS, "excel");

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.add(UITheme.row(UITheme.label("التقرير:"), cmbReport, btnShow), BorderLayout.LINE_START);
        toolbar.add(UITheme.row(btnPrint, btnExport), BorderLayout.LINE_END);

        JPanel top = new JPanel(new BorderLayout(0, 6));
        top.setOpaque(false);
        top.add(toolbar, BorderLayout.NORTH);
        top.add(lblDescription, BorderLayout.SOUTH);

        lblSummary.setFont(UITheme.font(Font.BOLD, 15));
        lblSummary.setForeground(UITheme.PRIMARY);
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(lblSummary, BorderLayout.LINE_START);
        footer.add(lblGenerated, BorderLayout.LINE_END);

        body.add(top, BorderLayout.NORTH);
        body.add(UITheme.scroll(table), BorderLayout.CENTER);
        body.add(footer, BorderLayout.SOUTH);

        cmbReport.addActionListener(e -> updateDescription());
        btnShow.addActionListener(e -> generate());
        btnPrint.addActionListener(e -> print());
        btnExport.addActionListener(e -> export());
        updateDescription();
    }

    private void updateDescription() {
        Report r = (Report) cmbReport.getSelectedItem();
        lblDescription.setText(r == null ? " " : r.getDescription());
    }

    @Override
    public void onShow() {
        if (current == null) generate();
    }

    private void generate() {
        Report report = (Report) cmbReport.getSelectedItem();
        if (report == null) return;
        try {
            show(report.generate());
        } catch (ServiceException e) {
            showError(e);
        }
    }

    /**
     * يعرض جدول التقرير.
     *
     * @param t التقرير
     */
    void show(ReportTable t) {
        current = t;
        model = UITheme.readOnlyModel(t.columns());
        for (Object[] row : t.rows()) model.addRow(row);
        table.setModel(model);
        lblSummary.setText(t.rows().isEmpty() ? "لا توجد بيانات لهذا التقرير" : t.summary());
        lblGenerated.setText("أُنشئ في: " + t.generatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
    }

    private boolean ensureReport() {
        if (current == null || current.rows().isEmpty()) {
            UITheme.error(this, "اعرض تقريراً يحتوي على بيانات أولاً");
            return false;
        }
        return true;
    }

    private void print() {
        if (!ensureReport()) return;
        try {
            table.print(JTable.PrintMode.FIT_WIDTH, new MessageFormat(current.title()),
                    new MessageFormat("صفحة {0}"));
        } catch (PrinterException e) {
            UITheme.error(this, "تعذرت الطباعة: " + e.getMessage());
        }
    }

    private void export() {
        if (!ensureReport()) return;
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File(current.title() + ".csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) file = new File(file.getPath() + ".csv");
        try {
            reportService.exportCsv(current, file.toPath());
            UITheme.info(this, "تم حفظ التقرير في:\n" + file.getAbsolutePath());
        } catch (IOException e) {
            UITheme.error(this, "تعذر حفظ الملف: " + e.getMessage());
        }
    }
}
