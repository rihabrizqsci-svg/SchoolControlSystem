package control.school.com.ui.admin;

import control.school.com.model.enums.Role;
import control.school.com.model.exception.ServiceException;
import control.school.com.model.exception.ValidationException;
import control.school.com.model.user.Student;
import control.school.com.service.StudentService;
import control.school.com.service.UserService;
import control.school.com.ui.common.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * نافذة إضافة / تعديل طالب مع ربطه بولي الأمر
 */
public class StudentFormDialog extends JDialog {

    private final JTextField txtFullName = UITheme.field(20);
    private final JTextField txtUsername = UITheme.field(20);
    private final JPasswordField txtPassword = UITheme.passwordField(20);
    private final JTextField txtStudentId = UITheme.field(20);
    private final JTextField txtGradeLevel = UITheme.field(20);
    private final JTextField txtMajor = UITheme.field(20);
    private final JComboBox<String> cmbGuardian = UITheme.combo();
    private final Student editing;
    private boolean saved = false;

    public StudentFormDialog(Window owner, Student editing) {
        super(owner, editing == null ? "إضافة طالب جديد" : "تعديل بيانات طالب", ModalityType.APPLICATION_MODAL);
        this.editing = editing;

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(20, 24, 10, 24));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, g, 0, "رقم القيد *", txtStudentId);
        addRow(form, g, 1, "الاسم الكامل *", txtFullName);
        addRow(form, g, 2, "اسم المستخدم *", txtUsername);
        addRow(form, g, 3, "كلمة المرور *", txtPassword);
        addRow(form, g, 4, "الصف الدراسي", txtGradeLevel);
        addRow(form, g, 5, "التخصص", txtMajor);
        addRow(form, g, 6, "ولي الأمر", cmbGuardian);

        JButton btnSave = UITheme.button("حفظ", UITheme.SUCCESS, "save");
        JButton btnCancel = UITheme.button("إلغاء", UITheme.MUTED);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 12));
        actions.setBackground(Color.WHITE);
        actions.add(btnSave);
        actions.add(btnCancel);

        JPanel root = new JPanel(new BorderLayout());
        root.add(form, BorderLayout.CENTER);
        root.add(actions, BorderLayout.SOUTH);
        setContentPane(root);
        UITheme.rtl(root);

        loadGuardians();
        if (editing != null) fill(editing);

        btnSave.addActionListener(e -> save());
        btnCancel.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(btnSave);
        pack();
        setLocationRelativeTo(owner);
    }

    private void addRow(JPanel p, GridBagConstraints g, int row, String label, JComponent field) {
        g.gridy = row;
        g.gridx = 0;
        g.weightx = 0;
        p.add(UITheme.label(label), g);
        g.gridx = 1;
        g.weightx = 1;
        p.add(field, g);
    }

    private void loadGuardians() {
        cmbGuardian.addItem("");
        try {
            for (String u : new UserService().getUsernames(Role.GUARDIAN)) cmbGuardian.addItem(u);
        } catch (ServiceException e) {
            System.out.println("Could not load guardians: " + e.getMessage());
        }
    }

    private void fill(Student s) {
        txtStudentId.setText(s.getStudentId());
        txtStudentId.setEditable(false); // رقم القيد هو المفتاح
        txtFullName.setText(s.getFullName());
        txtUsername.setText(s.getUsername());
        txtPassword.setText(s.getPassword());
        txtGradeLevel.setText(s.getGradeLevel());
        txtMajor.setText(s.getMajor());
        try {
            cmbGuardian.setSelectedItem(new StudentService().getGuardianOf(s.getStudentId()));
        } catch (ServiceException e) {
            System.out.println("Could not load guardian link: " + e.getMessage());
        }
    }

    private void validateInput() throws ValidationException {
        if (txtStudentId.getText().isBlank() || txtFullName.getText().isBlank() || txtUsername.getText().isBlank()
                || txtPassword.getPassword().length == 0) {
            throw new ValidationException("الرجاء تعبئة الحقول الإجبارية (*)");
        }
    }

    private void save() {
        try {
            validateInput();
            Student s = new Student(txtUsername.getText().trim(), new String(txtPassword.getPassword()),
                    txtStudentId.getText().trim(), txtGradeLevel.getText().trim(), txtMajor.getText().trim());
            s.setFullName(txtFullName.getText().trim());
            new StudentService().save(s, editing == null, (String) cmbGuardian.getSelectedItem());
            saved = true;
            UITheme.info(this, "تم حفظ بيانات الطالب بنجاح");
            dispose();
        } catch (ValidationException ex) {
            UITheme.error(this, ex.getMessage());
        } catch (ServiceException ex) {
            UITheme.error(this, "تعذر الحفظ (ربما رقم القيد أو اسم المستخدم مكرر):\n" + ex.getMessage());
        }
    }

    public boolean isSaved() {
        return saved;
    }
}
