package control.school.com.ui.common;

import control.school.com.model.academic.Term;
import control.school.com.model.exception.ServiceException;
import control.school.com.service.AcademicService;

import javax.swing.*;
import java.awt.*;

/**
 * قائمة منسدلة لاختيار الفصل الدراسي (الفصل الأول / الثاني لكل سنة)،
 * ويُختار فيها الفصل الحالي تلقائياً.
 */
public class TermComboBox extends JComboBox<Term> {

    public TermComboBox() {
        setFont(UITheme.font(Font.PLAIN, 14));
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(270, 32));
        setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Term t) {
                    setText(t.fullName() + (t.current() ? "  (الحالي)" : ""));
                    setIcon(Icons.get("calendar", 16, t.current() ? UITheme.SUCCESS : UITheme.MUTED));
                }
                setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
                return this;
            }
        });
    }

    /**
     * يعيد تحميل الفصول مع الحفاظ على الاختيار (أو اختيار الفصل الحالي).
     *
     * @return {@code true} إذا وُجد فصل واحد على الأقل
     */
    public boolean reload() throws ServiceException {
        Term keep = getSelectedTerm();
        removeAllItems();
        Term select = null;
        for (Term t : new AcademicService().getAllTerms()) {
            addItem(t);
            if (keep != null && keep.id() == t.id()) select = t;
            else if (keep == null && t.current()) select = t;
        }
        if (select != null) setSelectedItem(select);
        return getItemCount() > 0;
    }

    /** @return الفصل المختار، أو {@code null} */
    public Term getSelectedTerm() {
        return (Term) getSelectedItem();
    }
}
