import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/*
 * Part E: Swing GUI for the College Course & Workload Management System.
 * The layout follows the Lab 9 course catalogue window: titled two-column forms
 * at the top (labels on the left, fields on the right, buttons in the last rows)
 * and an output area below that shows results and messages.
 *
 * Each event handler only collects the typed input, calls a method in
 * CollegeEmployeeSystem or CourseRecords, and displays the result.
 * Validation rules, workload calculations, reports and file processing all
 * stay in those classes, so they can be tested without opening this window.
 */
public class ProjectGUI extends JFrame {
    private static final long serialVersionUID = 1L;

    private final transient CollegeEmployeeSystem system;
    private final transient CourseRecords records;

    // Course details (same fields as Lab 9).
    private final JTextField codeField = new JTextField(12);
    private final JTextField titleField = new JTextField(18);
    private final JTextField departmentField = new JTextField(12);
    private final JTextField hoursField = new JTextField(5);
    private final JTextField capacityField = new JTextField(5);
    private final JComboBox<String> typeBox = new JComboBox<>(new String[] {"LECTURE", "LAB"});

    // Teaching assignment.
    private final JTextField employeeIdField = new JTextField(8);
    private final JTextField assignCodeField = new JTextField(12);
    private final JTextField assignHoursField = new JTextField(5);
    private final JTextField semesterField = new JTextField("Fall 2026", 10);

    // Reports and files.
    private final JComboBox<String> reportBox = new JComboBox<>(new String[] {
            "Faculty workload", "Course assignments", "Department summary", "Assignment history" // assignment history is added (bonus mark)
    });
    private final JTextField reportSemesterField = new JTextField("Fall 2026", 10);


    // Results and messages.
    private final JTextArea outputArea = new JTextArea(16, 90);

    /* Store the business-logic objects this window works with. */
    public ProjectGUI(CollegeEmployeeSystem system, CourseRecords records) {
        super("College Course & Workload Management System");
        if (system == null || records == null) {
            throw new IllegalArgumentException("Employee system and course records are required.");
        }
        this.system = system;
        this.records = records;
    }

    /* Build the window: the three forms across the top and the output area below. */
    public void createMainWindow() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JPanel forms = new JPanel(new GridLayout(1, 3, 8, 0));
        forms.add(keepAtTop(createCoursePanel()));
        forms.add(keepAtTop(createAssignmentPanel()));
        forms.add(keepAtTop(createReportPanel()));
        add(forms, BorderLayout.NORTH);

        outputArea.setEditable(false);
        outputArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        add(new JScrollPane(outputArea), BorderLayout.CENTER);

        setSize(1180, 620);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    /* Course details: the Lab 9 form plus search and remove. */
    private JPanel createCoursePanel() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Course details"));
        panel.add(new JLabel("Course code:"));
        panel.add(codeField);
        panel.add(new JLabel("Course title:"));
        panel.add(titleField);
        panel.add(new JLabel("Department:"));
        panel.add(departmentField);
        panel.add(new JLabel("Weekly hours:"));
        panel.add(hoursField);
        panel.add(new JLabel("Capacity:"));
        panel.add(capacityField);
        panel.add(new JLabel("Course type:"));
        panel.add(typeBox);

        JButton addButton = new JButton("Add Course");
        JButton listButton = new JButton("List Courses");
        JButton searchButton = new JButton("Search by Code");
        JButton removeButton = new JButton("Remove Course");
        addButton.addActionListener(e -> handleAddCourse());
        listButton.addActionListener(e -> handleListCourses());
        searchButton.addActionListener(e -> handleSearchCourse());
        removeButton.addActionListener(e -> handleRemoveCourse());
        panel.add(addButton);
        panel.add(listButton);
        panel.add(searchButton);
        panel.add(removeButton);
        return panel;
    }

    /* Teaching assignment: employee, course, hours and semester. */
    private JPanel createAssignmentPanel() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Teaching assignment"));
        panel.add(new JLabel("Employee ID:"));
        panel.add(employeeIdField);
        panel.add(new JLabel("Course code:"));
        panel.add(assignCodeField);
        panel.add(new JLabel("Assigned hours:"));
        panel.add(assignHoursField);
        panel.add(new JLabel("Semester:"));
        panel.add(semesterField);

        JButton assignButton = new JButton("Assign Faculty");
        JButton removeButton = new JButton("Remove Assignment");
        JButton facultyCoursesButton = new JButton("Courses for Faculty");
        JButton courseFacultyButton = new JButton("Faculty for Course");
        JButton listFacultyButton = new JButton("List Faculty");
        JButton suggestButton = new JButton("Suggest Faculty"); // faculty suggestion bonus mark
        assignButton.addActionListener(e -> handleAssignment());
        removeButton.addActionListener(e -> handleRemoveAssignment());
        facultyCoursesButton.addActionListener(e -> handleCoursesForFaculty());
        courseFacultyButton.addActionListener(e -> handleFacultyForCourse());
        listFacultyButton.addActionListener(e -> outputArea.setText(system.getFacultyList()));
        suggestButton.addActionListener(e -> handleSuggest()); // faculty suggestion bonus mark
        panel.add(assignButton);
        panel.add(removeButton);
        panel.add(facultyCoursesButton);
        panel.add(courseFacultyButton);
        panel.add(listFacultyButton);
        panel.add(suggestButton); // faculty suggestion bonus mark
        return panel;
    }

    /* Reports and files: choose a report and semester; save or load the data files. */
    private JPanel createReportPanel() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Reports and files"));
        panel.add(new JLabel("Report:"));
        panel.add(reportBox);
        panel.add(new JLabel("Semester:"));
        panel.add(reportSemesterField);

        JButton reportButton = new JButton("Show Report");
        JButton saveButton = new JButton("Save Data");
        JButton loadButton = new JButton("Load Data");
        JButton dashboardButton = new JButton("Workload Dashboard"); // bonus mark: workload dashboard
        reportButton.addActionListener(e -> handleReport());
        saveButton.addActionListener(e -> handleSave());
        loadButton.addActionListener(e -> handleLoad());
        dashboardButton.addActionListener(e -> handleDashboard()); // bonus mark: workload dashboard
        panel.add(reportButton);
        panel.add(new JLabel(""));
        panel.add(saveButton);
        panel.add(loadButton);
        panel.add(dashboardButton); // bonus mark: workload dashboard
        return panel;
    }

    /* Keep a form at its natural height when the forms beside it are taller. */
    private JPanel keepAtTop(JPanel form) {
        JPanel holder = new JPanel(new BorderLayout());
        holder.add(form, BorderLayout.NORTH);
        return holder;
    }

    // ===== Event handlers: collect input, call the logic class, show the result =====

    /* Add a course using the course details form, then clear the form (as in Lab 9). */
    public void handleAddCourse() {
        try {
            int hours = Integer.parseInt(hoursField.getText().trim());
            int capacity = Integer.parseInt(capacityField.getText().trim());
            String code = codeField.getText().trim();
            boolean added = system.addCourse((String) typeBox.getSelectedItem(), code,
                    titleField.getText(), departmentField.getText(), hours, capacity);
            if (added) {
                outputArea.setText("Course added successfully:\n" + system.findCourseByCode(code)
                        + "\n\n" + system.getCoursesRecursive());
                clearCourseForm();
            } else {
                outputArea.setText("A course with code " + code.toUpperCase() + " is already registered.");
            }
        } catch (NumberFormatException e) {
            outputArea.setText("Weekly hours and capacity must be whole numbers.");
        } catch (InvalidCourseException e) {
            outputArea.setText("Invalid course: " + e.getMessage());
        }
    }

    /* List every course using the recursive course display. */
    public void handleListCourses() {
        outputArea.setText("Registered courses\n" + system.getCoursesRecursive());
    }

    /* Search for the course whose code is in the course details form. */
    public void handleSearchCourse() {
        String code = codeField.getText().trim();
        Course course = system.findCourseByCode(code);
        if (course == null) {
            outputArea.setText("Course not found: " + code);
        } else {
            outputArea.setText("Course found:\n" + course);
        }
    }

    /* Remove the course whose code is in the course details form. */
    public void handleRemoveCourse() {
        String code = codeField.getText().trim();
        try {
            if (system.removeCourse(code)) {
                outputArea.setText("Course removed: " + code.toUpperCase() + "\n\n"
                        + system.getCoursesRecursive());
            } else {
                outputArea.setText("Course not found: " + code);
            }
        } catch (InvalidCourseException e) {
            outputArea.setText("Course not removed: " + e.getMessage());
        }
    }

    /* Assign the faculty member to the course using the teaching assignment form. */
    public void handleAssignment() {
        try {
            int hours = Integer.parseInt(assignHoursField.getText().trim());
            system.assignFaculty(employeeIdField.getText(), assignCodeField.getText(),
                    hours, semesterField.getText());
            outputArea.setText("Assignment added successfully.\n\nCourses for "
                    + employeeIdField.getText().trim() + " - " + semesterField.getText().trim() + "\n"
                    + system.getCoursesForFaculty(employeeIdField.getText(), semesterField.getText()));
        } catch (NumberFormatException e) {
            outputArea.setText("Assigned hours must be a whole number.");
        } catch (InvalidTeachingAssignmentException e) {
            outputArea.setText("Invalid assignment: " + e.getMessage());
        }
    }

    /* Remove the assignment that matches the employee, course and semester. */
    public void handleRemoveAssignment() {
        try {
            boolean removed = system.removeAssignment(employeeIdField.getText(),
                    assignCodeField.getText(), semesterField.getText());
            if (removed) {
                outputArea.setText("Assignment removed.\n\nCourses for "
                        + employeeIdField.getText().trim() + " - " + semesterField.getText().trim() + "\n"
                        + system.getCoursesForFaculty(employeeIdField.getText(), semesterField.getText()));
            } else {
                outputArea.setText("No matching assignment for that faculty member, course and semester.");
            }
        } catch (InvalidTeachingAssignmentException e) {
            outputArea.setText("Assignment not removed: " + e.getMessage());
        }
    }

    /* Show the courses assigned to the faculty member in the Employee ID field. */
    public void handleCoursesForFaculty() {
        try {
            outputArea.setText("Courses for " + employeeIdField.getText().trim() + " - "
                    + semesterField.getText().trim() + "\n"
                    + system.getCoursesForFaculty(employeeIdField.getText(), semesterField.getText()));
        } catch (InvalidTeachingAssignmentException e) {
            outputArea.setText(e.getMessage());
        }
    }

    /* Show the faculty assigned to the course in the assignment Course code field. */
    public void handleFacultyForCourse() {
        try {
            outputArea.setText("Faculty for " + assignCodeField.getText().trim().toUpperCase() + " - "
                    + semesterField.getText().trim() + "\n"
                    + system.getFacultyForCourse(assignCodeField.getText(), semesterField.getText()));
        } catch (InvalidTeachingAssignmentException e) {
            outputArea.setText(e.getMessage());
        }
    }

    /* Display the report chosen in the report list for the chosen semester. */
    public void handleReport() {
        try {
            String semester = reportSemesterField.getText();
            int choice = reportBox.getSelectedIndex();
            if (choice == 0) {
                outputArea.setText(system.facultyWorkloadReport(semester));
            } else if (choice == 1) {
                outputArea.setText(system.courseAssignmentReport(semester));
            } else if (choice == 2) {
                outputArea.setText(system.departmentSummary(semester));
                // bonus mark assignment history
            } else {
                outputArea.setText(system.getAssignmentHistory());
            }
            outputArea.setCaretPosition(0);
        } catch (InvalidTeachingAssignmentException e) {
            outputArea.setText(e.getMessage());
        }
    }

    // bonus mark faculty suggestion: suggests faculty for the course, the ones with free time that could take it, takes into account, the course, hours and semester
    public void handleSuggest() {
        try {
            int hours = Integer.parseInt(assignHoursField.getText().trim()); // .trim removes blank spaces (useless ones)
            outputArea.setText(system.suggestFaculty(assignCodeField.getText(), hours, semesterField.getText()));
        } catch (NumberFormatException e) {
            outputArea.setText("Error: Hours inputted are invalid, the hours must be a whole number. Please input a valid number.");
        } catch (InvalidTeachingAssignmentException e) {
            outputArea.setText(e.getMessage());
        }
    }

    // bonus mark: workload dashboard: opens the workload dashboard window for the semester in the reports
    public void handleDashboard() {
        try {
            new WorkloadDashboard(system, reportSemesterField.getText()).setVisible(true);
        } catch (InvalidTeachingAssignmentException e) {
            outputArea.setText(e.getMessage());
        }
    }

    /* Save courses and assignments to their text files. */
    public void handleSave() {
        outputArea.setText(records.saveAll(system, CourseRecords.COURSE_FILE, CourseRecords.ASSIGNMENT_FILE));
    }

    /* Load courses, then assignments; records already loaded are skipped as duplicates. */
    public void handleLoad() {
        outputArea.setText("Load results\n"
                + records.loadAll(system, CourseRecords.COURSE_FILE, CourseRecords.ASSIGNMENT_FILE));
    }

    /* Empty the course details form after a course is added (as in Lab 9). */
    private void clearCourseForm() {
        codeField.setText("");
        titleField.setText("");
        departmentField.setText("");
        hoursField.setText("");
        capacityField.setText("");
        codeField.requestFocusInWindow();
    }

    /* Start the application: register employees, open the window, then load saved data. */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            CollegeEmployeeSystem system = new CollegeEmployeeSystem();
            SampleData.registerEmployees(system);
            ProjectGUI gui = new ProjectGUI(system, new CourseRecords());
            gui.createMainWindow();
            gui.handleLoad();
        });
    }
    // manual test reports:
    // Course code: 420-NEW-RE, Course title: New Course, Department: CST,
    // Weekly hours: 4, Capacity: 20, Course type: LAB
    // success

    // course code: 420-BAD-RE
    // if the title is blank: Invalid course: Title cannot be null or blank.
    // it checks numbers first, so if everything is blank: Weekly hours and capacity must be whole numbers.
    // if the hours are missing: Weekly hours and capacity must be whole numbers.
    // if the hours are negative: Invalid course: Weekly hours must be positive.
    // if the department is missing: Invalid course: Department cannot be null or blank.



}
