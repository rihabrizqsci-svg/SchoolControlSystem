package control.school.com.ui.admin;

import control.school.com.model.academic.CertificateData;
import control.school.com.model.academic.Term;
import control.school.com.model.exception.ServiceException;
import control.school.com.service.CertificateService;
import control.school.com.ui.certificate.CertificateActions;
import control.school.com.ui.certificate.CertificateType;
import control.school.com.ui.certificate.CertificateViewPanel;
import control.school.com.ui.common.TermPage;
import control.school.com.ui.common.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * صفحة شهادات الطلاب (للمدير): اختيار الصف، ومعاينة شهادة أي طالب،
 * وطباعتها أو تصديرها إلى Excel، أو طباعة/تصدير شهادات الصف كاملاً.
 */
public class CertificatesPage extends TermPage {

    private final CertificateService service = new CertificateService();
    private final JComboBox<String> cmbClass = UITheme.combo();
    private final DefaultTableModel model = UITheme.readOnlyModel("الترتيب", "رقم القيد", "اسم الطالب", "النسبة", "النتيجة");
    private final JTable table = UITheme.table(model);
    private final CertificateViewPanel viewer = new CertificateViewPanel();
    private final JLabel lblSummary = UITheme.muted(" ");
    private final JComboBox<CertificateType> cmbType = UITheme.combo();
    private List<CertificateData> certificates = new ArrayList<>();

    public CertificatesPage() {
        super("شهادات الطلاب", "اختر الفصل الدراسي والصف ثم الطالب لمعاينة شهادته وطباعتها أو تصديرها إلى Excel (من الدرجات المعتمدة فقط)");

        table.setAutoCreateRowSorter(false);
        table.getColumnModel().getColumn(0).setMaxWidth(70);
        table.getColumnModel().getColumn(1).setPreferredWidth(115);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);

        JButton btnPrintAll = UITheme.button("طباعة شهادات الصف", UITheme.PRIMARY, "print");
        JButton btnExcelAll = UITheme.button("تصدير شهادات الصف Excel", UITheme.SUCCESS, "excel");

        for (CertificateType t : CertificateType.values()) cmbType.addItem(t);
        cmbType.setPreferredSize(new Dimension(220, 32));
        JPanel toolbar = new JPanel(new BorderLayout(0, 8));
        toolbar.setOpaque(false);
        toolbar.add(termBar(UITheme.label("الصف:"), cmbClass, UITheme.label("نوع الشهادة:"), cmbType), BorderLayout.NORTH);
        JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);
        actions.add(UITheme.row(btnPrintAll, btnExcelAll), BorderLayout.LINE_END);
        toolbar.add(actions, BorderLayout.SOUTH);

        JPanel listBox = new JPanel(new BorderLayout(0, 6));
        listBox.setOpaque(false);
        listBox.add(UITheme.scroll(table), BorderLayout.CENTER);
        listBox.add(lblSummary, BorderLayout.SOUTH);
        listBox.setPreferredSize(new Dimension(470, 0));

        JPanel center = new JPanel(new BorderLayout(14, 0));
        center.setOpaque(false);
        center.add(listBox, BorderLayout.LINE_START);
        center.add(viewer, BorderLayout.CENTER);

        body.add(toolbar, BorderLayout.NORTH);
        body.add(center, BorderLayout.CENTER);

        cmbClass.addActionListener(e -> refresh());
        cmbType.addActionListener(e -> refresh());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int i = table.getSelectedRow();
                viewer.setCertificate(i < 0 || i >= certificates.size() ? null : certificates.get(i));
            }
        });
        btnPrintAll.addActionListener(e -> CertificateActions.print(this, certificates));
        btnExcelAll.addActionListener(e -> CertificateActions.exportExcel(this, certificates,
                "شهادات_" + cmbClass.getSelectedItem() + "_" + (cmbType.getSelectedItem() == CertificateType.ANNUAL ? "نهاية_العام"
                        : cmbTerm.getSelectedTerm() == null ? "" : cmbTerm.getSelectedTerm().name())));
    }

    private boolean classesLoaded;

    @Override
    protected void loadFor(Term term) throws ServiceException {
        if (!classesLoaded) {
            classesLoaded = true;
            for (String c : service.getClassNames()) cmbClass.addItem(c); // يستدعي refresh مرة
            return;
        }
        String cls = (String) cmbClass.getSelectedItem();
        model.setRowCount(0);
        certificates = new ArrayList<>();
        viewer.setCertificate(null);
        if (cls == null || term == null) {
            lblSummary.setText(term == null ? "لا توجد فصول دراسية. أضفها من صفحة \"السنوات والفصول\"." : " ");
            return;
        }
        try {
            certificates = ((CertificateType) cmbType.getSelectedItem()).buildClass(cls, term); // Polymorphism
            int passed = 0;
            for (CertificateData c : certificates) {
                if (c.isPassed()) passed++;
                model.addRow(new Object[]{c.getRank() > 0 ? c.getRank() : "—", c.getStudent().getStudentId(),
                        c.getStudent().getFullName(), String.format("%.1f%%", c.getPercentage()), c.getResultText()});
            }
            lblSummary.setText("عدد الطلاب: " + certificates.size() + "    الناجحون: " + passed);
            if (!certificates.isEmpty()) table.setRowSelectionInterval(0, 0);
        } catch (ServiceException e) {
            showError(e);
        }
    }
}
