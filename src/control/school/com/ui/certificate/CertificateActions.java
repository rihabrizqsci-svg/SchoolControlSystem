package control.school.com.ui.certificate;

import control.school.com.model.academic.CertificateData;
import control.school.com.service.export.CertificateExcelExporter;
import control.school.com.service.export.Exporter;
import control.school.com.ui.common.UITheme;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.nio.file.Path;
import java.util.List;

/**
 * عمليات الشهادات المشتركة بين الشاشات: الطباعة والتصدير إلى Excel.
 */
public final class CertificateActions {

    private CertificateActions() {
    }

    /** يطبع شهادة أو أكثر (كل شهادة في صفحة). */
    public static void print(Component parent, List<? extends CertificateData> certificates) {
        if (certificates == null || certificates.isEmpty()) {
            UITheme.error(parent, "لا توجد شهادات للطباعة");
            return;
        }
        try {
            if (new CertificatePrinter(certificates).printWithDialog()) {
                UITheme.info(parent, "تم إرسال " + (certificates.size() == 1 ? "الشهادة" : certificates.size() + " شهادة")
                        + " إلى الطابعة");
            }
        } catch (Exception e) {
            UITheme.error(parent, "تعذرت الطباعة:\n" + e.getMessage());
        }
    }

    /**
     * يصدّر الشهادات إلى ملف Excel يختار المستخدم مكانه، ثم يعرض فتحه.
     *
     * @param suggestedName اسم الملف المقترح بدون امتداد
     */
    public static void exportExcel(Component parent, List<? extends CertificateData> certificates, String suggestedName) {
        if (certificates == null || certificates.isEmpty()) {
            UITheme.error(parent, "لا توجد شهادات للتصدير");
            return;
        }
        Exporter<List<? extends CertificateData>> exporter = new CertificateExcelExporter(); // البرمجة على الواجهة
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("حفظ الشهادات كملف Excel");
        chooser.setFileFilter(new FileNameExtensionFilter("ملف Excel (*.xlsx)", exporter.extension()));
        chooser.setSelectedFile(new File(suggestedName.replaceAll("[\\\\/:*?\"<>|]", "-") + "." + exporter.extension()));
        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return;
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith("." + exporter.extension())) {
            file = new File(file.getParentFile(), file.getName() + "." + exporter.extension());
        }
        if (file.exists() && !UITheme.confirm(parent, "الملف موجود، هل تريد استبداله؟")) return;
        try {
            Path path = file.toPath();
            exporter.export(certificates, path);
            if (UITheme.confirm(parent, "تم حفظ الملف:\n" + file.getAbsolutePath() + "\n\nهل تريد فتحه في Excel الآن؟")
                    && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(file);
            }
        } catch (Exception e) {
            UITheme.error(parent, "تعذر حفظ الملف (ربما الملف مفتوح في Excel):\n" + e.getMessage());
        }
    }
}
