package control.school.com.ui.certificate;

import control.school.com.model.academic.CertificateData;
import control.school.com.ui.common.UITheme;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * لوحة قابلة لإعادة الاستخدام: معاينة شهادة طالب مع زري "طباعة" و "تصدير Excel".
 * <p>تستخدمها صفحة شهادات المدير، وصفحة "شهادتي" للطالب، ونافذة شهادة الابن لولي الأمر.</p>
 */
public class CertificateViewPanel extends JPanel {

    private final CertificatePanel preview = new CertificatePanel();
    private final JButton btnPrint = UITheme.button("طباعة الشهادة", UITheme.PRIMARY, "print");
    private final JButton btnExcel = UITheme.button("تصدير Excel", UITheme.SUCCESS, "excel");

    public CertificateViewPanel() {
        super(new BorderLayout(0, 10));
        setOpaque(false);
        add(UITheme.row(btnPrint, btnExcel), BorderLayout.NORTH);
        add(preview, BorderLayout.CENTER);
        btnPrint.addActionListener(e -> CertificateActions.print(this, List.of(preview.getCertificate())));
        btnExcel.addActionListener(e -> {
            CertificateData c = preview.getCertificate();
            CertificateActions.exportExcel(this, List.of(c), "شهادة_" + c.getStudent().getStudentId());
        });
        setCertificate(null);
    }

    /** يعرض الشهادة ويفعّل الأزرار. */
    public void setCertificate(CertificateData c) {
        preview.setCertificate(c);
        btnPrint.setEnabled(c != null);
        btnExcel.setEnabled(c != null);
    }
}
