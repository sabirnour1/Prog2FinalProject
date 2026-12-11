import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;

// bonus mark: workload dashboard, gives one bar per faculty member and how many assigned hours out of whatever is the maximum assigned hours
// the reason i made a class instead of adding these lines in the ProjectGUI is because this is going to be a window in the GUI, with its own layout
// so I thought it would be a more organized way to have this, less confusing for me instead of adding the lines in the projectGUI class and making it longer.
// since this a pop up I thought it would also fullfill the specification's idea of having pop ups as separate classes.
public class WorkloadDashboard extends JFrame {
    private static final long serialVersionUID = 1L;

    public WorkloadDashboard(CollegeEmployeeSystem system, String semester) {
        super("Workload dashboard: " + semester.trim());
        ArrayList<FacultyMember> faculty = system.getFacultyMembers();
        setLayout(new BorderLayout(8, 8));
        add(new JLabel("Assigned hours out of the maximum amount of hours, " + semester.trim(), JLabel.CENTER), BorderLayout.NORTH);

        JPanel bars = new JPanel(new GridLayout(0, 1, 6, 6));
        bars.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        for (FacultyMember member : faculty) {
            int assigned = system.getAssignedHours(member, semester);   // throws if the semester is blank
            int maximum = member.getMaximumTeachingHours();
            JProgressBar bar = new JProgressBar(0, maximum);
            bar.setValue(assigned);
            bar.setStringPainted(true);
            bar.setString(member.getName() + ": " + assigned + " / " + maximum + " h");
            bars.add(bar);
        }
        add(bars, BorderLayout.CENTER);

        setSize(420, 80 + 40 * faculty.size());
        setLocationRelativeTo(null);
    }
}