package control.school.com.ui.admin;

import control.school.com.model.exception.ServiceException;
import control.school.com.model.exception.ValidationException;
import control.school.com.model.report.AuditEntry;
import control.school.com.service.AuditService;
import control.school.com.ui.common.BasePage;
import control.school.com.ui.common.TableExport;
import control.school.com.ui.common.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * صفحة سجل العمليات (للمدير): من أضاف أو عدّل أو حذف، ومتى، مع البحث والتصدير إلى Excel.
 */
public class AuditLogPage extends BasePage {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd  HH:mm:ss");

    private final AuditService service = new AuditService();
    private final JTextField txtSearch = UITheme.field(16);
    private final JSpinner spFrom = UITheme.dateSpinner(LocalDate.now().minusDays(7));
    private final JSpinner spTo = UITheme.dateSpinner(LocalDate.now());
    private final DefaultTableModel model = UITheme.readOnlyModel("الوقت", "المستخدم", "العملية", "التفاصيل");
    private final JTable table = UITheme.table(model);
    private final JLabel lblCount = UITheme.muted(" ");
    private List<AuditEntry> entries = new ArrayList<>();

    public AuditLogPage() {
        super("سجل العمليات", "كل العمليات المهمة في النظام: من قام بها ومتى (الدخول، الإضافة، التعديل، الحذف، الدرجات، الحضور...)");

        table.getColumnModel().getColumn(0).setPreferredWidth(150);
        table.getColumnModel().getColumn(1).setPreferredWidth(90);
        table.getColumnModel().getColumn(2).setPreferredWidth(140);
        table.getColumnModel().getColumn(3).setPreferredWidth(380);

        JButton btnShow = UITheme.button("عرض", UITheme.PRIMARY, "search");
        JButton btnExcel = UITheme.button("تصدير Excel", UITheme.SUCCESS, "excel");
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.add(UITheme.row(UITheme.label("بحث:"), txtSearch, UITheme.label("من:"), spFrom,
                UITheme.label("إلى:"), spTo, btnShow), BorderLayout.LINE_START);
        toolbar.add(UITheme.row(btnExcel), BorderLayout.LINE_END);

        body.add(toolbar, BorderLayout.NORTH);
        body.add(UITheme.scroll(table), BorderLayout.CENTER);
        body.add(lblCount, BorderLayout.SOUTH);

        btnShow.addActionListener(e -> load());
        txtSearch.addActionListener(e -> load());
        btnExcel.addActionListener(e -> export());
    }

    @Override
    public void onShow() {
        load();
    }

    private void load() {
        try {
            entries = service.find(txtSearch.getText(), UITheme.getDate(spFrom), UITheme.getDate(spTo));
            model.setRowCount(0);
            for (AuditEntry a : entries) {
                model.addRow(new Object[]{a.at().format(TIME), a.username(), a.action(), a.details()});
            }
            lblCount.setText("عدد العمليات: " + entries.size() + (entries.size() == 1000 ? " (أحدث 1000 عملية)" : ""));
        } catch (ValidationException e) {
            UITheme.error(this, e.getMessage());
        } catch (ServiceException e) {
            showError(e);
        }
    }

    private void export() {
        if (entries.isEmpty()) {
            UITheme.error(this, "لا توجد عمليات للتصدير");
            return;
        }
        List<String[]> rows = new ArrayList<>();
        for (AuditEntry a : entries) rows.add(new String[]{a.at().format(TIME), a.username(), a.action(), a.details()});
        TableExport.toExcel(this, "سجل العمليات", new String[]{"الوقت", "المستخدم", "العملية", "التفاصيل"},
                new double[]{20, 14, 22, 60}, rows, "سجل_العمليات_" + LocalDate.now());
    }
}
