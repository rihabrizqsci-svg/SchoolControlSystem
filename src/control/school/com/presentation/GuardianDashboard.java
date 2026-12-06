package control.school.com.presentation;

import control.school.com.application.*;
import control.school.com.domain.*;


import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * لوحة تحكم ولي الأمر: نتائج وحضور الأبناء (Use Case 15)
 */
public class GuardianDashboard extends BaseDashboard {

    public GuardianDashboard(User user) {
        super(user, "ولي أمر");
    }

    // OOP: Overriding — كل لوحة تحكم تعرّف صفحاتها الخاصة
    @Override
    protected void buildPages() {
        addPage("أبنائي", "person", new ChildrenPage(user.getUsername()));
    }

    // صفحة داخلية: اختيار الابن ثم عرض نتيجته وحضوره في تبويبين
    private static class ChildrenPage extends BasePage {
        private final String guardian;
        private final JComboBox<String> cmbChild = UITheme.combo();
        private final ResultsPanel results = new ResultsPanel();
        private final AttendanceViewPanel attendance = new AttendanceViewPanel();
        private List<Student> children = List.of();

        ChildrenPage(String guardian) {
            super("أبنائي", "متابعة نتائج وحضور الأبناء المرتبطين بحسابك");
            this.guardian = guardian;

            JTabbedPane tabs = new JTabbedPane();
            tabs.setFont(UITheme.font(Font.BOLD, 14));
            tabs.addTab("النتائج", wrap(results));
            tabs.addTab("الحضور", wrap(attendance));

            body.add(UITheme.row(UITheme.label("الطالب:"), cmbChild), BorderLayout.NORTH);
            body.add(tabs, BorderLayout.CENTER);
            cmbChild.addActionListener(e -> showChild());
        }

        private static JPanel wrap(JComponent c) {
            JPanel p = new JPanel(new BorderLayout());
            p.setBackground(UITheme.BG);
            p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
            p.add(c);
            return p;
        }

        @Override
        public void onShow() {
            try {
                children = new StudentService().getChildren(guardian);
                cmbChild.removeAllItems();
                for (Student s : children) cmbChild.addItem(s.getFullName() + " (" + s.getStudentId() + ")");
                if (children.isEmpty()) {
                    UITheme.info(this, "لا يوجد طلاب مرتبطون بحسابك. تواصل مع إدارة المدرسة.");
                }
            } catch (ServiceException e) {
                showError(e);
            }
        }

        private void showChild() {
            int i = cmbChild.getSelectedIndex();
            if (i < 0 || i >= children.size()) return;
            String id = children.get(i).getStudentId();
            try {
                results.load(id);
                attendance.load(id);
            } catch (ServiceException e) {
                showError(e);
            }
        }
    }
}
