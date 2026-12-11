package control.school.com.ui.common;

import control.school.com.model.academic.Term;
import control.school.com.model.exception.ServiceException;

import javax.swing.*;
import java.awt.*;

/**
 * صفحة عرض مرتبطة بفصل دراسي: في أعلاها قائمة اختيار الفصل، وعند تغييره تُعاد تعبئة الصفحة.
 * <p><b>Template Method:</b> {@link #onShow()} يحمّل الفصول ثم يستدعي {@link #loadFor(Term)}
 * التي تعيد تعريفها كل صفحة فرعية.</p>
 */
// OOP: Abstraction + Inheritance — كلاس مجرد يرث من BasePage
public abstract class TermPage extends BasePage {

    /** قائمة الفصول */
    protected final TermComboBox cmbTerm = new TermComboBox();
    private boolean loading;

    protected TermPage(String title, String subtitle) {
        super(title, subtitle);
        cmbTerm.addActionListener(e -> {
            if (!loading) refresh();
        });
    }

    /** @return شريط اختيار الفصل (تضعه الصفحة الفرعية حيث تريد، مع عناصر إضافية) */
    protected JPanel termBar(Component... extra) {
        Component[] items = new Component[extra.length + 2];
        items[0] = UITheme.label("الفصل الدراسي:");
        items[1] = cmbTerm;
        System.arraycopy(extra, 0, items, 2, extra.length);
        return UITheme.row(items);
    }

    @Override
    public final void onShow() {
        loading = true;
        try {
            cmbTerm.reload();
        } catch (ServiceException e) {
            showError(e);
        } finally {
            loading = false;
        }
        refresh();
    }

    /** يعيد تعبئة الصفحة للفصل المختار. */
    protected void refresh() {
        try {
            loadFor(cmbTerm.getSelectedTerm());
        } catch (ServiceException e) {
            showError(e);
        }
    }

    /**
     * تعبئة الصفحة لفصل.
     *
     * @param term الفصل المختار، أو {@code null} إذا لا توجد فصول
     */
    protected abstract void loadFor(Term term) throws ServiceException;
}
