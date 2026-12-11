package control.school.com.ui.certificate;

import control.school.com.model.academic.CertificateData;

import java.awt.*;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.util.List;

/**
 * طباعة الشهادات: كل شهادة في صفحة A4 مستقلة.
 * <p>يطبق الواجهة {@link Printable} من مكتبة جافا، فتستدعي الطابعة {@link #print}
 * لكل صفحة (Polymorphism عبر الواجهة).</p>
 */
// OOP: Interface — CertificatePrinter يطبق الواجهة Printable من جافا
public class CertificatePrinter implements Printable {

    private final List<? extends CertificateData> certificates;

    public CertificatePrinter(List<? extends CertificateData> certificates) {
        this.certificates = certificates;
    }

    @Override
    public int print(Graphics graphics, PageFormat pf, int pageIndex) {
        if (pageIndex >= certificates.size()) return NO_SUCH_PAGE;
        Graphics2D g = (Graphics2D) graphics.create();
        g.translate(pf.getImageableX(), pf.getImageableY());
        double scale = Math.min(pf.getImageableWidth() / CertificateRenderer.PAGE_W,
                pf.getImageableHeight() / CertificateRenderer.PAGE_H);
        g.scale(scale, scale);
        CertificateRenderer.draw(g, certificates.get(pageIndex));
        g.dispose();
        return PAGE_EXISTS;
    }

    /**
     * يفتح نافذة الطباعة (يمكن اختيار Microsoft Print to PDF لحفظها PDF).
     *
     * @return {@code true} إذا تمت الطباعة، و {@code false} إذا ألغى المستخدم
     * @throws PrinterException عند فشل الطباعة
     */
    public boolean printWithDialog() throws PrinterException {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName(certificates.size() == 1
                ? "شهادة " + certificates.get(0).getStudent().getFullName()
                : "شهادات الطلاب (" + certificates.size() + ")");
        PageFormat pf = job.defaultPage();
        Paper paper = new Paper();
        double margin = 18; // ربع بوصة
        paper.setSize(CertificateRenderer.PAGE_W, CertificateRenderer.PAGE_H);
        paper.setImageableArea(margin, margin, CertificateRenderer.PAGE_W - 2 * margin, CertificateRenderer.PAGE_H - 2 * margin);
        pf.setPaper(paper);
        pf.setOrientation(PageFormat.PORTRAIT);
        job.setPrintable(this, pf);
        if (!job.printDialog()) return false;
        job.print();
        return true;
    }
}
