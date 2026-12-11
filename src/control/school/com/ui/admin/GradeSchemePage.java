package control.school.com.ui.admin;

import control.school.com.model.academic.GradeComponent;
import control.school.com.model.academic.GradeScheme;
import control.school.com.model.academic.Term;
import control.school.com.model.exception.ServiceException;
import control.school.com.model.exception.ValidationException;
import control.school.com.service.AcademicService;
import control.school.com.service.GradeSchemeService;
import control.school.com.ui.common.Icons;
import control.school.com.ui.common.TermPage;
import control.school.com.ui.common.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * توزيع الدرجات: المدير يحدد مكونات درجة المادة ودرجة كل مكون لكل فصل دراسي (المجموع 100).
 * <p>مثال: الفصل الأول (أعمال السنة 20، النصفي 30، النهائي 50)
 * والفصل الثاني (مشاركة 10، واجبات 10، النصفي 30، النهائي 50).</p>
 */
// OOP: Inheritance — ترث من TermPage (قائمة اختيار الفصل جاهزة)
public class GradeSchemePage extends TermPage {

    // أعمدة الجدول
    private static final int COL_NO = 0, COL_NAME = 1, COL_MAX = 2, COL_FINAL = 3, COL_GRADES = 4;

    private final GradeSchemeService service = new GradeSchemeService();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"م", "اسم المكون", "الدرجة", "امتحان نهائي", "درجات مرصودة"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return column == COL_NAME || column == COL_MAX || column == COL_FINAL;
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return column == COL_FINAL ? Boolean.class : Object.class;
        }
    };
    private final JTable table = UITheme.table(model);
    private final JLabel lblTotal = new JLabel(" ");
    private final List<GradeComponent> rows = new ArrayList<>(); // المكون الأصلي لكل سطر (للاحتفاظ برقمه)
    private Term term;

    public GradeSchemePage() {
        super("توزيع الدرجات", "حدد مكونات درجة المادة ودرجة كل مكون لكل فصل دراسي، والمجموع يجب أن يكون 100");

        table.setAutoCreateRowSorter(false);
        table.getColumnModel().getColumn(COL_NO).setMaxWidth(60);
        table.getColumnModel().getColumn(COL_NAME).setPreferredWidth(260);

        JButton btnAdd = UITheme.button("إضافة مكون", UITheme.SUCCESS, "add");
        JButton btnDelete = UITheme.button("حذف المكون", UITheme.DANGER, "delete");
        JButton btnUp = UITheme.button("أعلى", UITheme.MUTED, "arrow_right");
        JButton btnDown = UITheme.button("أسفل", UITheme.MUTED, "arrow_left");
        JButton btnCopy = UITheme.button("نسخ من فصل آخر", UITheme.ACCENT, "refresh");
        JButton btnDefault = UITheme.button("التوزيع الافتراضي", UITheme.PALETTE[4], "check");
        JButton btnSave = UITheme.button("حفظ التوزيع", UITheme.PRIMARY, "save");

        JPanel north = new JPanel(new BorderLayout(0, 10));
        north.setOpaque(false);
        north.add(termBar(), BorderLayout.NORTH);
        JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);
        actions.add(UITheme.row(btnAdd, btnDelete, btnUp, btnDown), BorderLayout.LINE_START);
        actions.add(UITheme.row(btnCopy, btnDefault), BorderLayout.LINE_END);
        north.add(actions, BorderLayout.SOUTH);

        JPanel hint = new JPanel(new GridLayout(0, 1, 0, 2));
        hint.setOpaque(false);
        hint.add(UITheme.muted("• يمكنك تغيير الأسماء والدرجات وإضافة مكونات (مثل: مشاركة، واجبات، اختبار قصير)، وترتيبها هو ترتيب أعمدة الشهادة."));
        hint.add(UITheme.muted("• \"امتحان نهائي\": يُشترط للنجاح ألا تقل درجته عن 40% منه."));
        hint.add(UITheme.muted("• لا يمكن حذف مكون رُصدت له درجات، ولا تقليل درجته عن أعلى درجة مرصودة فيه."));
        lblTotal.setFont(UITheme.font(Font.BOLD, 16));
        lblTotal.setIconTextGap(8);
        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.setOpaque(false);
        south.setBorder(new EmptyBorder(6, 0, 0, 0));
        south.add(hint, BorderLayout.NORTH);
        south.add(lblTotal, BorderLayout.LINE_START);
        south.add(UITheme.row(btnSave), BorderLayout.LINE_END);

        body.add(north, BorderLayout.NORTH);
        body.add(UITheme.scroll(table), BorderLayout.CENTER);
        body.add(south, BorderLayout.SOUTH);

        model.addTableModelListener(e -> updateTotal()); // المجموع يتحدث مع كل تعديل
        btnAdd.addActionListener(e -> addRow());
        btnDelete.addActionListener(e -> deleteRow());
        btnUp.addActionListener(e -> move(-1));
        btnDown.addActionListener(e -> move(1));
        btnCopy.addActionListener(e -> copyFromTerm());
        btnDefault.addActionListener(e -> {
            if (term != null && UITheme.confirm(this, "استبدال التوزيع في الجدول بالتوزيع الافتراضي؟\n(أعمال السنة 20، النصفي 30، النهائي 50)")) {
                fill(GradeScheme.defaults(term.id()).getComponents(), false);
            }
        });
        btnSave.addActionListener(e -> save());
    }

    // Template Method: TermPage تستدعيها عند فتح الصفحة أو تغيير الفصل
    @Override
    protected void loadFor(Term selected) throws ServiceException {
        term = selected;
        if (term == null) {
            rows.clear();
            model.setRowCount(0);
            updateTotal();
            return;
        }
        fill(service.getScheme(term.id()).getComponents(), true);
    }

    // تعبئة الجدول؛ keepIds = false عند النسخ (المكونات تُحفظ كمكونات جديدة)
    private void fill(List<GradeComponent> components, boolean keepIds) {
        if (table.isEditing()) table.getCellEditor().cancelCellEditing();
        rows.clear();
        model.setRowCount(0);
        try {
            for (GradeComponent c : components) {
                GradeComponent row = keepIds ? c : c.copyForTerm(term.id());
                int count = row.getId() == 0 ? 0 : service.countGrades(term, row);
                rows.add(row);
                model.addRow(new Object[]{rows.size(), row.getName(), row.getMaxMarkText(), row.isFinalExam(), count});
            }
        } catch (ServiceException e) {
            showError(e);
        }
        updateTotal();
    }

    private void addRow() {
        if (term == null) return;
        GradeComponent c = new GradeComponent(0, term.id(), "", 0, false, rows.size() + 1);
        rows.add(c);
        model.addRow(new Object[]{rows.size(), "", "", false, 0});
        int r = model.getRowCount() - 1;
        table.setRowSelectionInterval(r, r);
        table.editCellAt(r, COL_NAME);
        table.getEditorComponent().requestFocusInWindow();
    }

    private void deleteRow() {
        int r = table.getSelectedRow();
        if (r < 0) {
            UITheme.error(this, "اختر المكون الذي تريد حذفه من الجدول");
            return;
        }
        if (table.isEditing()) table.getCellEditor().cancelCellEditing();
        int grades = (int) model.getValueAt(r, COL_GRADES);
        if (grades > 0) {
            UITheme.error(this, "لا يمكن حذف \"" + model.getValueAt(r, COL_NAME) + "\" لأن له " + grades + " درجة مرصودة");
            return;
        }
        rows.remove(r);
        model.removeRow(r);
        renumber();
    }

    // تحريك المكون لأعلى أو لأسفل (ترتيب الأعمدة في الشهادة)
    private void move(int step) {
        int r = table.getSelectedRow(), to = r + step;
        if (r < 0 || to < 0 || to >= model.getRowCount()) return;
        if (table.isEditing()) table.getCellEditor().stopCellEditing();
        rows.add(to, rows.remove(r));
        model.moveRow(r, r, to);
        renumber();
        table.setRowSelectionInterval(to, to);
    }

    private void renumber() {
        for (int i = 0; i < model.getRowCount(); i++) model.setValueAt(i + 1, i, COL_NO);
    }

    private void copyFromTerm() {
        if (term == null) return;
        try {
            List<Term> others = new ArrayList<>();
            for (Term t : new AcademicService().getAllTerms()) {
                if (t.id() != term.id()) others.add(t);
            }
            if (others.isEmpty()) {
                UITheme.info(this, "لا يوجد فصل آخر للنسخ منه");
                return;
            }
            JComboBox<Term> cmb = UITheme.combo();
            for (Term t : others) cmb.addItem(t);
            int answer = JOptionPane.showConfirmDialog(this, new Object[]{"انسخ التوزيع من:", cmb},
                    "نسخ توزيع الدرجات", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (answer != JOptionPane.OK_OPTION || cmb.getSelectedItem() == null) return;
            Term from = (Term) cmb.getSelectedItem();
            fill(service.getScheme(from.id()).getComponents(), false);
            UITheme.info(this, "تم نسخ توزيع " + from.fullName() + "\nراجعه ثم اضغط \"حفظ التوزيع\"");
        } catch (ServiceException e) {
            showError(e);
        }
    }

    // يقرأ الجدول إلى قائمة مكونات
    private List<GradeComponent> readTable() throws ValidationException {
        List<GradeComponent> list = new ArrayList<>();
        for (int r = 0; r < model.getRowCount(); r++) {
            String name = String.valueOf(model.getValueAt(r, COL_NAME)).trim();
            String maxText = String.valueOf(model.getValueAt(r, COL_MAX)).trim();
            double max;
            try {
                max = Double.parseDouble(maxText);
            } catch (NumberFormatException e) {
                throw new ValidationException("درجة المكون في السطر " + (r + 1) + " يجب أن تكون رقماً"
                        + (maxText.isEmpty() ? "" : " (المكتوب: " + maxText + ")"));
            }
            GradeComponent c = rows.get(r);
            c.setName(name);
            c.setMaxMark(max);
            c.setFinalExam(Boolean.TRUE.equals(model.getValueAt(r, COL_FINAL)));
            list.add(c);
        }
        return list;
    }

    private void save() {
        if (term == null) {
            UITheme.error(this, "لا توجد فصول دراسية. أضف فصلاً من صفحة السنوات والفصول");
            return;
        }
        if (table.isEditing()) table.getCellEditor().stopCellEditing();
        try {
            service.save(term, readTable());
            UITheme.info(this, "تم حفظ توزيع درجات " + term.fullName());
            refresh();
        } catch (ValidationException e) {
            UITheme.error(this, e.getMessage());
        } catch (ServiceException e) {
            showError(e);
        }
    }

    // يحسب المجموع من الجدول ويلوّنه: أخضر = 100، أحمر = غير ذلك
    private void updateTotal() {
        double total = 0;
        boolean valid = true;
        for (int r = 0; r < model.getRowCount(); r++) {
            try {
                total += Double.parseDouble(String.valueOf(model.getValueAt(r, COL_MAX)).trim());
            } catch (NumberFormatException e) {
                valid = false; // سطر جديد لم تُكتب درجته بعد
            }
        }
        boolean ok = valid && Math.abs(total - GradeScheme.TOTAL) < 0.001;
        Color color = ok ? UITheme.SUCCESS : UITheme.DANGER;
        lblTotal.setForeground(color);
        lblTotal.setIcon(Icons.get(ok ? "success" : "warning", 20, color));
        lblTotal.setText("المجموع: " + GradeComponent.format(total) + " من 100" + (ok ? "" : "  — يجب أن يساوي 100"));
    }
}
