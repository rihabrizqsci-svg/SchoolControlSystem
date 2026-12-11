package control.school.com.ui.teacher;

import control.school.com.model.academic.GradeComponent;
import control.school.com.model.academic.GradeRecord;
import control.school.com.model.academic.Term;
import control.school.com.model.exception.ServiceException;
import control.school.com.model.exception.ValidationException;
import control.school.com.model.user.Student;
import control.school.com.model.user.Teacher;
import control.school.com.service.AcademicService;
import control.school.com.service.GradeService;
import control.school.com.service.StudentService;
import control.school.com.ui.common.BasePage;
import control.school.com.ui.common.Icons;
import control.school.com.ui.common.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * إدخال الدرجات (Use Case 12): المعلم يرصد درجات مادته فقط، في الفصل الدراسي الحالي.
 * <p>قائمة الطلاب تتحدث تلقائياً عند تغيير الصف أو المادة أو المكون.</p>
 */
public class EnterGradesPage extends BasePage {

    private final Teacher teacher;
    private final StudentService studentService = new StudentService();
    private final GradeService gradeService = new GradeService();
    private final AcademicService academicService = new AcademicService();
    private final JComboBox<String> cmbClass = UITheme.combo();
    private final JComboBox<String> cmbSubject = UITheme.combo();
    private final JComboBox<GradeComponent> cmbComponent = UITheme.combo();
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"م", "رقم القيد", "اسم الطالب", "الدرجة"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return column == 3 && term != null;
        }
    };
    private final JTable table = UITheme.table(model);
    private final JLabel lblTerm = new JLabel(" ");
    private final JLabel lblHint = UITheme.muted(" ");
    private final JButton btnSave = UITheme.button("حفظ الدرجات", UITheme.SUCCESS, "save");

    private Term term;                  // الفصل الحالي
    private String loadedSubject;       // المادة التي حُمّل لها الجدول
    private GradeComponent loadedComponent;
    private boolean loading;            // لمنع التحميل المتكرر أثناء تعبئة القوائم

    public EnterGradesPage(Teacher teacher) {
        super("إدخال الدرجات", "اختر الصف والمادة والمكون، ثم أدخل الدرجات واحفظها لتُرسل للمدير للاعتماد");
        this.teacher = teacher;
        table.setAutoCreateRowSorter(false);
        table.getColumnModel().getColumn(0).setMaxWidth(60);

        lblTerm.setFont(UITheme.font(Font.BOLD, 14));
        lblTerm.setOpaque(true);
        lblTerm.setBorder(new EmptyBorder(8, 14, 8, 14));
        lblTerm.setIconTextGap(10);

        JPanel filters = UITheme.row(UITheme.label("الصف:"), cmbClass, UITheme.label("المادة:"), cmbSubject,
                UITheme.label("المكون:"), cmbComponent);
        JPanel toolbar = new JPanel(new BorderLayout(0, 10));
        toolbar.setOpaque(false);
        toolbar.add(lblTerm, BorderLayout.NORTH);
        toolbar.add(filters, BorderLayout.LINE_START);
        toolbar.add(UITheme.row(btnSave), BorderLayout.LINE_END);

        body.add(toolbar, BorderLayout.NORTH);
        body.add(UITheme.scroll(table), BorderLayout.CENTER);
        body.add(lblHint, BorderLayout.SOUTH);

        // التحديث التلقائي عند تغيير أي اختيار
        cmbClass.addActionListener(e -> loadStudents());
        cmbSubject.addActionListener(e -> loadStudents());
        cmbComponent.addActionListener(e -> loadStudents());
        btnSave.addActionListener(e -> save());
    }

    @Override
    public void onShow() {
        loading = true;
        try {
            term = academicService.getCurrentTerm();
            if (term == null) {
                lblTerm.setText("لا يوجد فصل دراسي حالي — لا يمكن رصد الدرجات حتى يحدده المدير");
                lblTerm.setBackground(new Color(0xFB, 0xE4, 0xE4));
                lblTerm.setForeground(UITheme.DANGER);
                lblTerm.setIcon(Icons.get("warning", 18, UITheme.DANGER));
            } else {
                lblTerm.setText("الدرجات تُرصد في:  " + term.fullName());
                lblTerm.setBackground(new Color(0xE3, 0xF2, 0xE5));
                lblTerm.setForeground(UITheme.SUCCESS);
                lblTerm.setIcon(Icons.get("calendar", 18, UITheme.SUCCESS));
            }
            btnSave.setEnabled(term != null);

            // مكونات الدرجة حسب توزيع الفصل الحالي (يحددها المدير)
            Object keepComp = cmbComponent.getSelectedItem();
            cmbComponent.removeAllItems();
            for (GradeComponent c : gradeService.getScheme(term == null ? null : term.id()).getComponents()) {
                cmbComponent.addItem(c);
            }
            if (keepComp != null) cmbComponent.setSelectedItem(keepComp);

            Object keepClass = cmbClass.getSelectedItem();
            cmbClass.removeAllItems();
            for (String c : studentService.getClassNames()) cmbClass.addItem(c);
            if (keepClass != null) cmbClass.setSelectedItem(keepClass);

            // المعلم يرى مواده فقط (من قاعدة البيانات حتى يظهر أي تغيير من المدير)
            Object keep = cmbSubject.getSelectedItem();
            List<String> mine = gradeService.getSubjects(teacher.getUsername());
            teacher.setSubjects(mine);
            cmbSubject.removeAllItems();
            for (String s : mine) cmbSubject.addItem(s);
            if (keep != null) cmbSubject.setSelectedItem(keep);
        } catch (ServiceException e) {
            showError(e);
        } finally {
            loading = false;
        }
        loadStudents();
    }

    private void loadStudents() {
        if (loading) return;
        if (table.isEditing()) table.getCellEditor().cancelCellEditing();
        model.setRowCount(0);
        loadedSubject = null;
        String cls = (String) cmbClass.getSelectedItem();
        String subject = (String) cmbSubject.getSelectedItem();
        GradeComponent comp = (GradeComponent) cmbComponent.getSelectedItem();
        if (subject == null) {
            lblHint.setText("لم تُسند لك أي مادة بعد. تواصل مع مدير النظام.");
            return;
        }
        if (cls == null || comp == null) return;
        try {
            List<Student> students = studentService.getByClass(cls);
            Map<String, Double> marks = term == null ? Map.of() : gradeService.getMarks(subject, comp, term.id());
            int i = 1, entered = 0;
            for (Student s : students) {
                Double m = marks.get(s.getStudentId());
                if (m != null) entered++;
                model.addRow(new Object[]{i++, s.getStudentId(), s.getFullName(), m == null ? "" : GradeComponent.format(m)});
            }
            loadedSubject = subject;
            loadedComponent = comp;
            lblHint.setText(cls + "  —  " + students.size() + " طالب  —  " + subject + "  —  " + comp.getName()
                    + " (الدرجة من 0 إلى " + comp.getMaxMarkText() + ")  —  مرصود: " + entered + " من " + students.size());
        } catch (ServiceException e) {
            showError(e);
        }
    }

    private void save() {
        if (table.isEditing()) table.getCellEditor().stopCellEditing();
        if (loadedSubject == null || model.getRowCount() == 0) {
            UITheme.error(this, "لا يوجد طلاب في هذا الصف");
            return;
        }
        List<GradeRecord> grades = new ArrayList<>();
        try {
            for (int r = 0; r < model.getRowCount(); r++) {
                String id = (String) model.getValueAt(r, 1);
                String text = String.valueOf(model.getValueAt(r, 3)).trim();
                if (text.isEmpty()) continue;
                double mark;
                try {
                    mark = Double.parseDouble(text);
                } catch (NumberFormatException ex) {
                    throw new ValidationException("الدرجة \"" + text + "\" للطالب " + model.getValueAt(r, 2) + " ليست رقماً صحيحاً");
                }
                grades.add(new GradeRecord(0, id, loadedSubject, loadedComponent, mark, teacher.getUsername(), false));
            }
            if (grades.isEmpty()) {
                UITheme.error(this, "لم يتم إدخال أي درجة");
                return;
            }
            gradeService.saveGrades(grades); // يتحقق من كل درجة عبر validate()
            UITheme.info(this, "تم حفظ " + grades.size() + " درجة في " + term.fullName()
                    + "\nوهي الآن بانتظار اعتماد المدير");
            loadStudents();
        } catch (ValidationException ex) {
            UITheme.error(this, ex.getMessage());
        } catch (ServiceException ex) {
            showError(ex);
        }
    }
}
