package control.school.com.ui.admin;

import control.school.com.model.academic.AcademicYear;
import control.school.com.model.academic.Term;
import control.school.com.model.exception.ServiceException;
import control.school.com.model.exception.ValidationException;
import control.school.com.service.AcademicService;
import control.school.com.ui.common.BaseDashboard;
import control.school.com.ui.common.BasePage;
import control.school.com.ui.common.Icons;
import control.school.com.ui.common.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * صفحة السنوات والفصول الدراسية (للمدير):
 * إضافة سنة دراسية، وإضافة الفصل الأول والفصل الثاني بتواريخهما، وتحديد الفصل الحالي.
 * <p>الفصل الحالي هو الذي يرصد فيه المعلمون الدرجات ويسجلون الحضور.</p>
 */
public class AcademicYearsPage extends BasePage {

    private final AcademicService service = new AcademicService();
    private final JTextField txtYear = UITheme.field(10);
    private final DefaultListModel<AcademicYear> yearsModel = new DefaultListModel<>();
    private final JList<AcademicYear> yearsList = new JList<>(yearsModel);
    private final DefaultTableModel termsModel = UITheme.readOnlyModel("الفصل", "تاريخ البداية", "تاريخ النهاية", "الحالة");
    private final JTable termsTable = UITheme.table(termsModel);
    private final JLabel lblCurrent = new JLabel(" ");
    private final JLabel lblTermsTitle = UITheme.label(" ");
    private List<Term> terms = new ArrayList<>();

    public AcademicYearsPage() {
        super("السنوات والفصول الدراسية", "أضف السنة الدراسية ثم الفصل الأول والفصل الثاني، وحدد الفصل الحالي الذي تُرصد فيه الدرجات والحضور");

        // بطاقة الفصل الحالي
        lblCurrent.setFont(UITheme.font(Font.BOLD, 18));
        lblCurrent.setForeground(Color.WHITE);
        lblCurrent.setIcon(Icons.white("calendar", 28));
        lblCurrent.setIconTextGap(12);
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(UITheme.PRIMARY);
        banner.setBorder(new EmptyBorder(14, 20, 14, 20));
        banner.add(lblCurrent, BorderLayout.LINE_START);

        // السنوات
        txtYear.setText(suggestYear());
        JButton btnAddYear = UITheme.button("إضافة سنة", UITheme.SUCCESS, "add");
        JButton btnDelYear = UITheme.button("حذف السنة", UITheme.DANGER, "delete");
        yearsList.setFont(UITheme.font(Font.BOLD, 15));
        yearsList.setFixedCellHeight(40);
        yearsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        yearsList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setIcon(Icons.get("calendar", 20, isSelected ? UITheme.PRIMARY : UITheme.MUTED));
                setIconTextGap(10);
                setBorder(new EmptyBorder(4, 12, 4, 12));
                setBackground(isSelected ? new Color(0xD6, 0xE8, 0xF7) : Color.WHITE);
                setForeground(UITheme.TEXT);
                setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
                return this;
            }
        });
        JPanel yearsCard = UITheme.card(new BorderLayout(0, 10));
        yearsCard.add(UITheme.row(UITheme.label("السنة:"), txtYear, btnAddYear), BorderLayout.NORTH);
        yearsCard.add(UITheme.scroll(yearsList), BorderLayout.CENTER);
        yearsCard.add(UITheme.row(btnDelYear), BorderLayout.SOUTH);
        yearsCard.setPreferredSize(new Dimension(330, 0));

        // الفصول
        JButton btnTerm1 = UITheme.button("إضافة الفصل الأول", UITheme.SUCCESS, "add");
        JButton btnTerm2 = UITheme.button("إضافة الفصل الثاني", UITheme.SUCCESS, "add");
        JButton btnCurrent = UITheme.button("تعيين كفصل حالي", UITheme.PRIMARY, "check");
        JButton btnDates = UITheme.button("تعديل التواريخ", UITheme.ACCENT, "edit");
        JButton btnDelTerm = UITheme.button("حذف الفصل", UITheme.DANGER, "delete");
        lblTermsTitle.setFont(UITheme.font(Font.BOLD, 16));
        JPanel termsTop = new JPanel(new BorderLayout(0, 8));
        termsTop.setOpaque(false);
        termsTop.add(lblTermsTitle, BorderLayout.NORTH);
        termsTop.add(UITheme.row(btnTerm1, btnTerm2), BorderLayout.CENTER);
        JPanel termsCard = UITheme.card(new BorderLayout(0, 10));
        termsCard.add(termsTop, BorderLayout.NORTH);
        termsCard.add(UITheme.scroll(termsTable), BorderLayout.CENTER);
        termsCard.add(UITheme.row(btnCurrent, btnDates, btnDelTerm), BorderLayout.SOUTH);
        termsTable.setAutoCreateRowSorter(false);

        JPanel center = new JPanel(new BorderLayout(14, 0));
        center.setOpaque(false);
        center.add(yearsCard, BorderLayout.LINE_START);
        center.add(termsCard, BorderLayout.CENTER);

        body.add(banner, BorderLayout.NORTH);
        body.add(center, BorderLayout.CENTER);

        btnAddYear.addActionListener(e -> addYear());
        btnDelYear.addActionListener(e -> deleteYear());
        yearsList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadTerms();
        });
        btnTerm1.addActionListener(e -> addTerm(1));
        btnTerm2.addActionListener(e -> addTerm(2));
        btnCurrent.addActionListener(e -> setCurrent());
        btnDates.addActionListener(e -> editDates());
        btnDelTerm.addActionListener(e -> deleteTerm());
    }

    // اقتراح السنة الدراسية الحالية (تبدأ في سبتمبر)
    private static String suggestYear() {
        LocalDate d = LocalDate.now();
        int start = d.getMonthValue() >= 9 ? d.getYear() : d.getYear() - 1;
        return start + "/" + (start + 1);
    }

    @Override
    public void onShow() {
        loadYears(null);
    }

    private void loadYears(String select) {
        try {
            AcademicYear keep = yearsList.getSelectedValue();
            String target = select != null ? select : keep != null ? keep.name() : null;
            yearsModel.clear();
            int index = -1;
            for (AcademicYear y : service.getYears()) {
                yearsModel.addElement(y);
                if (y.name().equals(target) || (target == null && y.current())) index = yearsModel.size() - 1;
            }
            if (index < 0 && !yearsModel.isEmpty()) index = 0;
            if (index >= 0) yearsList.setSelectedIndex(index);
            else loadTerms();
            Term current = service.getCurrentTerm();
            lblCurrent.setText(current == null ? "لم يُحدَّد فصل حالي بعد — أضف سنة وفصلاً ثم اضغط \"تعيين كفصل حالي\""
                    : "الفصل الحالي:  " + current.fullName());
        } catch (ServiceException e) {
            showError(e);
        }
    }

    private void loadTerms() {
        AcademicYear y = yearsList.getSelectedValue();
        termsModel.setRowCount(0);
        terms = new ArrayList<>();
        lblTermsTitle.setText(y == null ? "اختر سنة دراسية" : "فصول السنة الدراسية " + y.name());
        if (y == null) return;
        try {
            terms = service.getTerms(y.id());
            for (Term t : terms) {
                termsModel.addRow(new Object[]{t.name(), t.startDate() == null ? "—" : t.startDate().toString(),
                        t.endDate() == null ? "—" : t.endDate().toString(), t.current() ? "★ الفصل الحالي" : ""});
            }
        } catch (ServiceException e) {
            showError(e);
        }
    }

    private void addYear() {
        try {
            service.addYear(txtYear.getText());
            String name = txtYear.getText().trim().replace(" ", "").replace("-", "/");
            loadYears(name);
            UITheme.info(this, "تمت إضافة السنة الدراسية " + name + "\nأضف لها الآن الفصل الأول والفصل الثاني.");
        } catch (ValidationException e) {
            UITheme.error(this, e.getMessage());
        } catch (ServiceException e) {
            showError(e);
        }
    }

    private void deleteYear() {
        AcademicYear y = yearsList.getSelectedValue();
        if (y == null || !UITheme.confirm(this, "حذف السنة الدراسية " + y.name() + "؟")) return;
        try {
            service.deleteYear(y);
            loadYears(null);
        } catch (ValidationException e) {
            UITheme.error(this, e.getMessage());
        } catch (ServiceException e) {
            showError(e);
        }
    }

    // نافذة صغيرة لاختيار تاريخي البداية والنهاية
    private LocalDate[] askDates(String title, LocalDate start, LocalDate end) {
        JSpinner spStart = UITheme.dateSpinner(start);
        JSpinner spEnd = UITheme.dateSpinner(end);
        JPanel p = new JPanel(new GridLayout(2, 2, 10, 10));
        p.add(UITheme.label("تاريخ البداية:"));
        p.add(spStart);
        p.add(UITheme.label("تاريخ النهاية:"));
        p.add(spEnd);
        UITheme.rtl(p);
        int r = JOptionPane.showConfirmDialog(this, p, title, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        return r == JOptionPane.OK_OPTION ? new LocalDate[]{UITheme.getDate(spStart), UITheme.getDate(spEnd)} : null;
    }

    private void addTerm(int termNo) {
        AcademicYear y = yearsList.getSelectedValue();
        if (y == null) {
            UITheme.error(this, "اختر السنة الدراسية من القائمة أولاً");
            return;
        }
        int first = Integer.parseInt(y.name().substring(0, 4));
        // تواريخ مقترحة: الأول من سبتمبر إلى يناير، والثاني من فبراير إلى يونيو
        LocalDate start = termNo == 1 ? LocalDate.of(first, 9, 1) : LocalDate.of(first + 1, 2, 1);
        LocalDate end = termNo == 1 ? LocalDate.of(first + 1, 1, 31) : LocalDate.of(first + 1, 6, 30);
        LocalDate[] dates = askDates("إضافة " + Term.termName(termNo) + " — " + y.name(), start, end);
        if (dates == null) return;
        try {
            service.addTerm(y, termNo, dates[0], dates[1]);
            loadTerms();
            if (service.getCurrentTerm() == null && UITheme.confirm(this,
                    "لا يوجد فصل حالي. هل تريد جعل " + Term.termName(termNo) + " هو الفصل الحالي؟")) {
                for (Term t : terms) if (t.termNo() == termNo) service.setCurrent(t);
                loadYears(y.name());
                refreshHeader();
            }
        } catch (ValidationException e) {
            UITheme.error(this, e.getMessage());
        } catch (ServiceException e) {
            showError(e);
        }
    }

    private Term selectedTerm() {
        int row = termsTable.getSelectedRow();
        if (row < 0 || row >= terms.size()) {
            UITheme.error(this, "اختر فصلاً من الجدول");
            return null;
        }
        return terms.get(row);
    }

    private void setCurrent() {
        Term t = selectedTerm();
        if (t == null) return;
        if (!UITheme.confirm(this, "جعل " + t.fullName() + " هو الفصل الحالي؟\n"
                + "سيرصد المعلمون الدرجات ويسجلون الحضور في هذا الفصل.")) return;
        try {
            service.setCurrent(t);
            loadYears(t.yearName());
            refreshHeader();
            UITheme.info(this, "الفصل الحالي الآن: " + t.fullName());
        } catch (ServiceException e) {
            showError(e);
        }
    }

    private void editDates() {
        Term t = selectedTerm();
        if (t == null) return;
        LocalDate[] dates = askDates("تعديل تواريخ " + t.fullName(),
                t.startDate() == null ? LocalDate.now() : t.startDate(),
                t.endDate() == null ? LocalDate.now().plusMonths(4) : t.endDate());
        if (dates == null) return;
        try {
            service.updateTermDates(t, dates[0], dates[1]);
            loadTerms();
        } catch (ValidationException e) {
            UITheme.error(this, e.getMessage());
        } catch (ServiceException e) {
            showError(e);
        }
    }

    private void deleteTerm() {
        Term t = selectedTerm();
        if (t == null || !UITheme.confirm(this, "حذف " + t.fullName() + "؟")) return;
        try {
            service.deleteTerm(t);
            loadTerms();
        } catch (ValidationException e) {
            UITheme.error(this, e.getMessage());
        } catch (ServiceException e) {
            showError(e);
        }
    }

    // تحديث الفصل الظاهر في الشريط العلوي
    private void refreshHeader() {
        BaseDashboard d = (BaseDashboard) SwingUtilities.getAncestorOfClass(BaseDashboard.class, this);
        if (d != null) d.refreshTermLabel();
    }
}
