package control.school.com.presentation;

import control.school.com.application.*;
import control.school.com.domain.*;


import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * إدخال الدرجات (Use Case 12)
 */
public class EnterGradesPage extends BasePage {

    private final String teacher;
    private final StudentService studentService = new StudentService();
    private final GradeService gradeService = new GradeService();
    private final JComboBox<String> cmbClass = UITheme.combo();
    private final JComboBox<String> cmbSubject = UITheme.combo();
    private final JComboBox<AssessmentComponent> cmbComponent = UITheme.combo();
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"رقم القيد", "اسم الطالب", "الدرجة"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return column == 2;
        }
    };
    private final JTable table = UITheme.table(model);
    private final JLabel lblHint = UITheme.muted(" ");

    // المادة والمكون اللذان تم تحميل الجدول لهما (حتى لا يُحفظ لمكون مختلف)
    private String loadedSubject;
    private AssessmentComponent loadedComponent;

    public EnterGradesPage(String teacher) {
        super("إدخال الدرجات", "أدخل درجات الطلاب لكل مكون من مكونات المادة، ثم يعتمدها المدير");
        this.teacher = teacher;
        table.setAutoCreateRowSorter(false);

        for (AssessmentComponent c : AssessmentComponent.values()) cmbComponent.addItem(c);

        JButton btnLoad = UITheme.button("عرض الطلاب", UITheme.PRIMARY);
        JButton btnSave = UITheme.button("حفظ الدرجات", UITheme.SUCCESS);

        JPanel filters = UITheme.row(UITheme.label("الصف:"), cmbClass, UITheme.label("المادة:"), cmbSubject,
                UITheme.label("المكون:"), cmbComponent, btnLoad);
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.add(filters, BorderLayout.LINE_START);
        toolbar.add(UITheme.row(btnSave), BorderLayout.LINE_END);

        body.add(toolbar, BorderLayout.NORTH);
        body.add(UITheme.scroll(table), BorderLayout.CENTER);
        body.add(lblHint, BorderLayout.SOUTH);

        btnLoad.addActionListener(e -> loadStudents());
        btnSave.addActionListener(e -> save());
    }

    @Override
    public void onShow() {
        try {
            if (cmbClass.getItemCount() == 0) {
                for (String c : studentService.getClassNames()) cmbClass.addItem(c);
            }
            if (cmbSubject.getItemCount() == 0) {
                for (String s : gradeService.getSubjects()) cmbSubject.addItem(s);
            }
        } catch (ServiceException e) {
            showError(e);
        }
    }

    private void loadStudents() {
        String cls = (String) cmbClass.getSelectedItem();
        String subject = (String) cmbSubject.getSelectedItem();
        AssessmentComponent comp = (AssessmentComponent) cmbComponent.getSelectedItem();
        if (cls == null || subject == null) {
            UITheme.error(this, "اختر الصف والمادة");
            return;
        }
        try {
            List<Student> students = studentService.getByClass(cls);
            Map<String, Double> marks = gradeService.getMarks(subject, comp);
            model.setRowCount(0);
            for (Student s : students) {
                Double m = marks.get(s.getStudentId());
                model.addRow(new Object[]{s.getStudentId(), s.getFullName(), m == null ? "" : m.toString()});
            }
            loadedSubject = subject;
            loadedComponent = comp;
            lblHint.setText("المادة: " + subject + "  —  " + comp.getArabic()
                    + "  —  الدرجة من 0 إلى " + comp.getMaxMark() + "  (اترك الخانة فارغة إذا لم تُرصد)");
        } catch (ServiceException e) {
            showError(e);
        }
    }

    private void save() {
        if (table.isEditing()) table.getCellEditor().stopCellEditing();
        if (loadedSubject == null || model.getRowCount() == 0) {
            UITheme.error(this, "اعرض الطلاب أولاً");
            return;
        }
        List<GradeRecord> grades = new ArrayList<>();
        try {
            for (int r = 0; r < model.getRowCount(); r++) {
                String id = (String) model.getValueAt(r, 0);
                String text = String.valueOf(model.getValueAt(r, 2)).trim();
                if (text.isEmpty()) continue;
                double mark;
                try {
                    mark = Double.parseDouble(text);
                } catch (NumberFormatException ex) {
                    throw new ValidationException("الدرجة \"" + text + "\" للطالب " + id + " ليست رقماً صحيحاً");
                }
                grades.add(new GradeRecord(0, id, loadedSubject, loadedComponent, mark, teacher, false));
            }
            if (grades.isEmpty()) {
                UITheme.error(this, "لم يتم إدخال أي درجة");
                return;
            }
            gradeService.saveGrades(grades); // يتحقق من كل درجة عبر validate()
            UITheme.info(this, "تم حفظ " + grades.size() + " درجة، وهي الآن بانتظار اعتماد المدير");
        } catch (ValidationException ex) {
            UITheme.error(this, ex.getMessage());
        } catch (ServiceException ex) {
            showError(ex);
        }
    }
}
