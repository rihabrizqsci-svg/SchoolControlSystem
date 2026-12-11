package control.school.com.ui.guardian;

import control.school.com.model.interfaces.Communicable;
import control.school.com.model.user.Guardian;
import control.school.com.model.user.User;
import control.school.com.ui.common.BaseDashboard;
import control.school.com.ui.message.MessagesPage;

/**
 * لوحة تحكم ولي الأمر: متابعة كل الأبناء (Use Case 15) ومراسلة المعلمين.
 */
public class GuardianDashboard extends BaseDashboard {

    public GuardianDashboard(User user) {
        super(user, "ولي أمر");
    }

    // OOP: Overriding — كل لوحة تحكم تعرّف صفحاتها الخاصة
    @Override
    protected void buildPages() {
        addPage("أبنائي", "family", new ChildrenPage(user));
        // OOP: Interface — صفحة الرسائل تظهر لأن Guardian يطبق Communicable
        if (user instanceof Communicable) {
            addPage("الرسائل", "message", new MessagesPage(user));
        }
    }
}
