import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Locale;

/*
 * Stores employees, courses and teaching assignments.
 * Part A manages courses. Part B manages assignments and teaching hours.
 * Part C builds reports. Part D reads copies of the course and assignment lists.
 */
public class CollegeEmployeeSystem {
    // Existing Assignment 3: employee records.
    private ArrayList<Employee> employees;
    private HashSet<Employee> uniqueEmployees;
    private HashMap<String, Employee> employeesById;
    // Part A: course records.
    private ArrayList<Course> courses;
    private HashMap<String, Course> coursesByCode;
    // Part B: teaching assignment records.
    private ArrayList<TeachingAssignment> teachingAssignments;
    // bonus mark thing, assignment history
    private ArrayList<String> assignmentHistory;

    /* Initialize the employee, course and teaching assignment collections. */
    public CollegeEmployeeSystem() {
        employees = new ArrayList<>();
        uniqueEmployees = new HashSet<>();
        employeesById = new HashMap<>();
        coursesByCode = new HashMap<>();
        courses = new ArrayList<>();
        teachingAssignments = new ArrayList<>();
        // bonush mark assignment history
        assignmentHistory = new ArrayList<>();
    }



    // ===== Part A: Course management =====
    // public helper method to display all courses but recursively (need 1 recursive method) tested in main
    public String displayCoursesRecursive() {
        if (courses.isEmpty()) {
            return "There are no courses registered so far.";
        }
        return displayCoursesRecursive(0);
    }
    // private helper
    private String displayCoursesRecursive(int index) {
        if (index >= courses.size()){
            return "";
        }
        Course c = courses.get(index);
        return c + displayCoursesRecursive(index + 1);
    }

    /* Part A: add a course with a unique code; return false for a duplicate. */
    public boolean addCourse(Course course){
        if(course == null){throw new InvalidCourseException("Course cannot be null");}
        String key = course.getCourseCode().toUpperCase(Locale.ROOT);
        if(coursesByCode.containsKey(key)){
            return false;
        }
        courses.add(course);
        coursesByCode.put(key, course);
        return true;
    }

    /*
     * Part A (GUI overload): create a Lecture or Lab course from typed values and add it.
     * The Course constructor validates the values; an invalid course is never added.
     */
    public boolean addCourse(String type, String courseCode, String title,
                             String department, int weeklyHours, int capacity) {
        Course course;
        if ("Lecture".equalsIgnoreCase(type)) {
            course = new LectureCourse(courseCode, title, department, weeklyHours, capacity);
        } else if ("Lab".equalsIgnoreCase(type)) {
            course = new LabCourse(courseCode, title, department, weeklyHours, capacity);
        } else {
            throw new InvalidCourseException("Course type must be Lecture or Lab.");
        }
        return addCourse(course);
    }

    /* Part A: display all courses, or a message when the catalogue is empty. */
    public void displayCourses(){
        if(courses.isEmpty()){
            System.out.println("There are no course registered so far Plz add them");
            return;
        }
        for(Course c : courses){
            System.out.println(c);
        }
    }


    /* Requirement 8: return every course as text, one per line, built recursively. */
    public String getCoursesRecursive() {
        if (courses.isEmpty()) {
            return "No courses registered.\n";
        }
        return getCoursesRecursive(0);
    }

    /*
     * Private index-based helper.
     * Base case: the index has passed the last course, so return an empty string.
     * Recursive case: this course's line plus the lines for the remaining courses.
     */
    private String getCoursesRecursive(int index) {
        if (index >= courses.size()) {
            return "";
        }
        return (index + 1) + ". " + courses.get(index) + "\n"
                + getCoursesRecursive(index + 1);
    }

    /* Part A: find a course using its code; return null if it is not registered. */
    public Course findCourseByCode(String courseCode) {
        if (courseCode == null) {
            return null;
        }
        return coursesByCode.get(courseCode.trim().toUpperCase(Locale.ROOT));
    }

    /* Part A: remove a course only when Part B has no assignments for it. */
    public boolean removeCourse(String courseCode) {
        Course target = findCourseByCode(courseCode);
        if (target == null) {
            return false;                            // not registered
        }
        for (TeachingAssignment ta : teachingAssignments) {
            if (ta.getCourse().equals(target)) {
                throw new InvalidCourseException("Cannot remove " + target.getCourseCode()
                        + ": it still has a teaching assignment.");
            }
        }
        courses.remove(target);
        coursesByCode.remove(target.getCourseCode());
        return true;
    }

    // ===== End of Part A / Start of Part B =====
    // Part B: faculty eligibility, assignments and workload limits.
    /* Part B: validate registered records, hours, semester, duplicates and workload before adding. */
    // bonus mark assignment history
    public boolean assignFaculty(FacultyMember faculty, Course course,
                                 int hours, String semester) {
        if (faculty == null) {
            throw new InvalidTeachingAssignmentException("Faculty member cannot be null.");
        }
        if (course == null) {
            throw new InvalidTeachingAssignmentException("Course cannot be null.");
        }

        Employee employee = getEmployeeById(faculty.getEmployeeId());
        if (!(employee instanceof FacultyMember)) {
            throw new InvalidTeachingAssignmentException("Faculty member is not registered.");
        }
        FacultyMember registeredFaculty = (FacultyMember) employee;
        Course registeredCourse = findCourseByCode(course.getCourseCode());
        if (registeredCourse == null) {
            throw new InvalidTeachingAssignmentException("Course is not registered.");
        }

        TeachingAssignment newAssignment = new TeachingAssignment(
                registeredFaculty, registeredCourse, hours, semester);
        semester = newAssignment.getSemester();

        for (TeachingAssignment assignment : teachingAssignments) {
            if (assignment.getFaculty().equals(registeredFaculty)
                    && assignment.getCourse().equals(registeredCourse)
                    && assignment.getSemester().equalsIgnoreCase(semester)) {
                throw new InvalidTeachingAssignmentException(
                        "Faculty member is already assigned to this course for this semester.");
            }
        }

        TeachingEligible eligible = registeredFaculty;
        double currentHours = getAssignedHours(registeredFaculty, semester);
        if (currentHours + hours > eligible.getMaximumTeachingHours()) {
            throw new InvalidTeachingAssignmentException("Faculty workload limit exceeded.");
        }

        teachingAssignments.add(newAssignment);
        recordHistory("added", newAssignment);
        return true;
    }

    /* Part B: accept an Employee reference, but reject employees who are not faculty. */
    public boolean assignFaculty(Employee employee, Course course,
                                 int hours, String semester) {
        if (!(employee instanceof FacultyMember)) {
            throw new InvalidTeachingAssignmentException("Only faculty members can teach courses.");
        }
        return assignFaculty((FacultyMember) employee, course, hours, semester);
    }

    /* Part B: total a faculty member's teaching hours for the selected semester. */
    public int getAssignedHours(FacultyMember faculty, String semester) {
        if (faculty == null) {
            throw new InvalidTeachingAssignmentException("Faculty member cannot be null.");
        }
        semester = validateSemester(semester);
        int total = 0;
        for (TeachingAssignment assignment : teachingAssignments) {
            if (assignment.getFaculty().equals(faculty)
                    && assignment.getSemester().equalsIgnoreCase(semester)) {
                total += assignment.getWeeklyHours();
            }
        }
        return total;
    }

    /* Part B: remove the matching faculty, course and semester assignment; return false if missing. */
    public boolean removeAssignment(FacultyMember faculty, Course course, String semester) {
        if (faculty == null || course == null) {
            throw new InvalidTeachingAssignmentException("Faculty member and course are required.");
        }
        semester = validateSemester(semester);
        for (int i = 0; i < teachingAssignments.size(); i++) {
            TeachingAssignment assignment = teachingAssignments.get(i);
            if (assignment.getFaculty().equals(faculty)
                    && assignment.getCourse().equals(course)
                    && assignment.getSemester().equalsIgnoreCase(semester)) {
                teachingAssignments.remove(i);
                recordHistory("removed", assignment);
                return true;
            }
        }
        return false;
    }

    /* Part B: display a selected faculty member's courses for one semester. */
    public void displayCoursesForFaculty(FacultyMember faculty, String semester) {
        System.out.print(getCoursesForFaculty(faculty, semester));
    }

    /* Part B: build the list of a faculty member's courses for one semester. */
    public String getCoursesForFaculty(FacultyMember faculty, String semester) {
        if (faculty == null) {
            throw new InvalidTeachingAssignmentException("Faculty member cannot be null.");
        }
        semester = validateSemester(semester);
        String text = "";
        for (TeachingAssignment assignment : teachingAssignments) {
            if (assignment.getFaculty().equals(faculty)
                    && assignment.getSemester().equalsIgnoreCase(semester)) {
                text += assignment.getCourse().getCourseCode() + " - "
                        + assignment.getCourse().getTitle() + " - "
                        + assignment.getWeeklyHours() + " hours\n";
            }
        }
        if (text.isEmpty()) {
            text = "No courses assigned for this semester.\n";
        }
        return text;
    }

    /* Part B (GUI overload): find the faculty member by ID, then list their courses. */
    public String getCoursesForFaculty(String employeeId, String semester) {
        return getCoursesForFaculty(findFacultyById(employeeId), semester);
    }

    /* Part B: display the faculty assigned to a selected course for one semester. */
    public void displayFacultyForCourse(Course course, String semester) {
        System.out.print(getFacultyForCourse(course, semester));
    }

    /* Part B: build the list of faculty assigned to a course for one semester. */
    public String getFacultyForCourse(Course course, String semester) {
        if (course == null) {
            throw new InvalidTeachingAssignmentException("Course cannot be null.");
        }
        semester = validateSemester(semester);
        String text = "";
        for (TeachingAssignment assignment : teachingAssignments) {
            if (assignment.getCourse().equals(course)
                    && assignment.getSemester().equalsIgnoreCase(semester)) {
                FacultyMember faculty = assignment.getFaculty();
                text += faculty.getEmployeeId() + " - " + faculty.getName()
                        + " - " + assignment.getWeeklyHours() + " hours\n";
            }
        }
        if (text.isEmpty()) {
            text = "No faculty assigned for this semester.\n";
        }
        return text;
    }

    /* Part B (GUI overload): find the course by code, then list its faculty. */
    public String getFacultyForCourse(String courseCode, String semester) {
        return getFacultyForCourse(findRegisteredCourse(courseCode), semester);
    }

    /*
     * Part B (GUI overload): assign using the text typed by the user.
     * Looks up the stored employee and course, then uses the same rules as the
     * object-based version, so no employee or course is ever copied.
     */
    public boolean assignFaculty(String employeeId, String courseCode, int hours, String semester) {
        Employee employee = getEmployeeById(employeeId == null ? null : employeeId.trim());
        if (employee == null) {
            throw new InvalidTeachingAssignmentException("No employee with ID: " + employeeId);
        }
        return assignFaculty(employee, findRegisteredCourse(courseCode), hours, semester);
    }

    /* Part B (GUI overload): remove an assignment using an employee ID and course code. */
    public boolean removeAssignment(String employeeId, String courseCode, String semester) {
        return removeAssignment(findFacultyById(employeeId), findRegisteredCourse(courseCode), semester);
    }

    /* Part B: return the registered faculty member with this ID, or explain why not. */
    private FacultyMember findFacultyById(String employeeId) {
        Employee employee = getEmployeeById(employeeId == null ? null : employeeId.trim());
        if (employee == null) {
            throw new InvalidTeachingAssignmentException("No employee with ID: " + employeeId);
        }
        if (!(employee instanceof FacultyMember)) {
            throw new InvalidTeachingAssignmentException(employeeId.trim() + " is not a faculty member.");
        }
        return (FacultyMember) employee;
    }

    /* Part B: return the registered course with this code, or explain why not. */
    private Course findRegisteredCourse(String courseCode) {
        Course course = findCourseByCode(courseCode);
        if (course == null) {
            throw new InvalidTeachingAssignmentException("Course not found: " + courseCode);
        }
        return course;
    }

    /* Part B: return a list copy so callers cannot change the stored assignment list. */
    public ArrayList<TeachingAssignment> getTeachingAssignments() {
        return new ArrayList<>(teachingAssignments);
    }

    /* Part B: reject missing semester text and remove spaces at the ends. */
    private String validateSemester(String semester) {
        if (semester == null || semester.isBlank()) {
            throw new InvalidTeachingAssignmentException("Semester cannot be null or blank.");
        }
        return semester.trim();
    }

    // ===== End of Part B =====

    // ===== Part C: Workload reports =====

    /*
     * Part C: show each faculty member's courses and teaching hours for one semester.
     * Use the same trimmed, case-insensitive semester rule as Part B.
     */
    public String facultyWorkloadReport(String semester) {
        semester = validateSemester(semester);
        String report = "Faculty workload report - " + semester + "\n";
        boolean foundFaculty = false;

        for (Employee employee : employees) {
            if (employee instanceof FacultyMember) {
                FacultyMember faculty = (FacultyMember) employee;
                foundFaculty = true;
                report += "\nName : " + faculty.getName();
                report += "\nEmployee ID : " + faculty.getEmployeeId();
                report += "\nAssigned courses:";
                boolean foundAssignment = false;

                for (TeachingAssignment assignment : teachingAssignments) {
                    if (assignment.getFaculty().equals(faculty)
                            && assignment.getSemester().equalsIgnoreCase(semester)) {
                        report += "\n  " + assignment.getCourse().getCourseCode()
                                + " - " + assignment.getCourse().getTitle()
                                + " - " + assignment.getWeeklyHours() + " hours";
                        foundAssignment = true;
                    }
                }
                if (!foundAssignment) {
                    report += "\n  None";
                }

                int totalHours = getAssignedHours(faculty, semester);
                TeachingEligible eligible = faculty;
                int maximumHours = eligible.getMaximumTeachingHours();
                report += "\nTotal weekly hours: " + totalHours;
                report += "\nMaximum hours: " + maximumHours;
                report += "\nRemaining hours: " + (maximumHours - totalHours) + "\n";
            }
        }
        if (!foundFaculty) {
            report += "No faculty registered.\n";
        }
        return report;
    }

    /* Part C: show every course and its assigned faculty for the selected semester. */
    public String courseAssignmentReport(String semester) {
        semester = validateSemester(semester);
        String report = "Course assignment report - " + semester + "\n";

        for (Course course : courses) {
            report += "\nCode : " + course.getCourseCode();
            report += "\nTitle : " + course.getTitle();
            report += "\nType : " + course.getCourseType();
            report += "\nAssigned faculty:";
            boolean foundAssignment = false;

            for (TeachingAssignment assignment : teachingAssignments) {
                if (assignment.getCourse().equals(course)
                        && assignment.getSemester().equalsIgnoreCase(semester)) {
                    report += "\n  " + assignment.getFaculty().getEmployeeId()
                            + " - " + assignment.getFaculty().getName();
                    foundAssignment = true;
                }
            }
            if (!foundAssignment) {
                report += "\n  None";
            }
            report += "\n";
        }
        if (courses.isEmpty()) {
            report += "No courses registered.\n";
        }
        return report;
    }

    /*
     * Part C: count registered courses and assigned hours for each department.
     * Course counts include the catalogue; teaching hours use the selected semester.
     */
    public String departmentSummary(String semester) {
        semester = validateSemester(semester);
        String report = "Department summary - " + semester + "\n";
        ArrayList<String> departments = new ArrayList<>();

        for (Course course : courses) {
            String name = course.getDepartment().trim();
            boolean alreadyListed = false;
            for (String department : departments) {
                if (department.equalsIgnoreCase(name)) {
                    alreadyListed = true;
                    break;
                }
            }
            if (!alreadyListed) {
                departments.add(name);
            }
        }

        for (String department : departments) {
            int courseCount = 0;
            int totalHours = 0;
            for (Course course : courses) {
                if (course.getDepartment().trim().equalsIgnoreCase(department)) {
                    courseCount++;
                }
            }
            for (TeachingAssignment assignment : teachingAssignments) {
                if (assignment.getCourse().getDepartment().trim().equalsIgnoreCase(department)
                        && assignment.getSemester().equalsIgnoreCase(semester)) {
                    totalHours += assignment.getWeeklyHours();
                }
            }
            report += "\nDepartment : " + department;
            report += "\nNumber of courses : " + courseCount;
            report += "\nTotal assigned hours : " + totalHours + "\n";
        }
        if (departments.isEmpty()) {
            report += "No departments registered.\n";
        }
        return report;
    }

    // ===== End of Part C =====

    /* Part D: return a copy for saving courses without exposing the stored list. */
    public ArrayList<Course> getCourses() {
        return new ArrayList<>(courses);
    }

    /* GUI helper: list registered faculty so the user knows which IDs can be assigned. */
    public String getFacultyList() {
        String list = "Registered faculty members\n";
        boolean found = false;
        for (Employee employee : employees) {
            if (employee instanceof FacultyMember) {
                FacultyMember faculty = (FacultyMember) employee;
                list += faculty.getEmployeeId() + " - " + faculty.getName()
                        + " (" + faculty.getClass().getSimpleName()
                        + ", max " + faculty.getMaximumTeachingHours() + " h)\n";
                found = true;
            }
        }
        if (!found) {
            list += "None\n";
        }
        return list;
    }

    // Existing Assignment 3: employee registration, reports and sorting.
    /* Existing employee registration: validate and update all three employee collections. */



    public boolean addEmployee(Employee employee) {
        if (employee == null) {
            throw new InvalidEmployeeException("Employee cannot be null.");
        }
        if (employee.getEmployeeId() == null) {
            throw new InvalidEmployeeException("Employee ID cannot be null.");
        }
        if (employee.getEmployeeId().isBlank()) {
            throw new InvalidEmployeeException("Employee ID cannot be blank.");
        }

        // Check first. Rejected employees must not change any collection.
        if (uniqueEmployees.contains(employee)) {
            return false;
        }
        uniqueEmployees.add(employee);
        employees.add(employee);
        employeesById.put(employee.getEmployeeId(), employee);
        return true;
    }

    /* Find a registered employee by ID, or return null when the ID is missing. */
    public Employee getEmployeeById(String employeeId) {
        return employeesById.get(employeeId);
    }

    /* Remove an employee from all employee collections after checking Part B assignments. */
    public boolean removeEmployee(String employeeId) {
        Employee employee = employeesById.get(employeeId);
        if (employee == null) {
            return false;
        }
        // Part B integration: do not leave assignments pointing to a removed employee.
        for (TeachingAssignment assignment : teachingAssignments) {
            if (assignment.getFaculty().equals(employee)) {
                throw new InvalidEmployeeException(
                        "Remove this employee's teaching assignments before removing the employee.");
            }
        }
        employees.remove(employee);
        uniqueEmployees.remove(employee);
        employeesById.remove(employeeId);
        return true;
    }

    // bonus marks: assignment history
    private void recordHistory(String action, TeachingAssignment assignment) {
        assignmentHistory.add(action + ": " + assignment.getFaculty().getEmployeeId() + " " + assignment.getFaculty().getName() + " - " + assignment.getCourse().getCourseCode() + " (" + assignment.getWeeklyHours() + " h, " + assignment.getSemester() + ")");
    }

    // bonus marks: assignment history
    public String getAssignmentHistory() {
        if (assignmentHistory.isEmpty()) {
            return "No assignment changes yet.";
        }
        String text = "\nAssignment history (oldest first)";
        for (int i = 0; i < assignmentHistory.size(); i++) {
            text += (i + 1) + ". " + assignmentHistory.get(i) + "\n";
        }
        return text;
    }

    public int getHistoryCount() {
        return assignmentHistory.size();
    }

    // bonus marks faculty suggestions
    // bonus mark faculty suggestion: suggests faculty that's able to take the course in their free time (checks for free hours matching the course time)
    public String suggestFaculty(String courseCode, int hours, String semester) {
        Course course = findRegisteredCourse(courseCode);
        semester = validateSemester(semester);
        if (hours <= 0 || hours > course.getWeeklyHours()) {
            throw new InvalidTeachingAssignmentException(
                    "Hours must be positive and at least 1 as well as above the following course hours:" + course.getWeeklyHours());
        }

        String fits = "";
        String others = "";
        for (Employee employee : employees) {
            if (!(employee instanceof FacultyMember)) {
                continue;
            }
            FacultyMember faculty = (FacultyMember) employee;
            TeachingEligible eligible = faculty;
            int remaining = eligible.getMaximumTeachingHours() - getAssignedHours(faculty, semester);
            if (remaining < hours || isAssigned(faculty, course, semester)) {
                continue;
            }
            String line = "Employee ID:" + faculty.getEmployeeId() + ", name:" + faculty.getName() + " subject: (" + faculty.getSubject() + ", " + remaining + " h free)\n";
            if (subjectFitsCourse(faculty, course)) {
                fits += line;
            } else {
                others += line;
            }
        }

        if (fits.isEmpty() && others.isEmpty()) {
            return "\nNo faculty member can take this many hours: " + hours + " of this course:  " + course.getCourseCode();
        }
        String text = "\nfaculty suggestion for course  " + course.getCourseCode() + " (" + hours + " h, " + "semester: " + semester + ")";
        if (!fits.isEmpty()) {
            text += "\nSubject fits the following course:" + fits;
        }
        if (!others.isEmpty()) {
            text += "\nOther faculty with enough free hours: " + others;
        }
        return text;
    }

    // bonus mark helper for faculty suggestion: checking if faculty member is in the course already
    private boolean isAssigned(FacultyMember faculty, Course course, String semester) {
        for (TeachingAssignment assignment : teachingAssignments) {
            if (assignment.getFaculty().equals(faculty) && assignment.getCourse().equals(course) && assignment.getSemester().equalsIgnoreCase(semester)) {
                return true;
            }
        }
        return false;
    }

    // bonus mark helper for faculty suggestion: helper method to check if the subject fits the course
    private boolean subjectFitsCourse(FacultyMember faculty, Course course) {
        String subject = faculty.getSubject();
        if (subject == null || subject.isBlank()) {
            return false;
        }
        subject = subject.trim(); // removes blank spaces
        return subject.equalsIgnoreCase(course.getDepartment().trim()) || course.getTitle().toLowerCase().contains(subject.toLowerCase());
        // i have to check 2 possible returns here, because either nothing fits the first case but fits the second, or the second test, which checks
        // the current data i have (subject is the topic) is a word that actually shows up as a title, so it's fullfilled.
    }

    // bonus mark workload dashboard: getter method to get all the already registered faculty members
    public ArrayList<FacultyMember> getFacultyMembers() {
        ArrayList<FacultyMember> list = new ArrayList<>();
        for (Employee employee : employees) {
            if (employee instanceof FacultyMember) {
                list.add((FacultyMember) employee);
            }
        }
        return list;
    }

    // These counts let the test program check all three collections.
    public int getEmployeeCount() {
        return employees.size();
    }

    public int getUniqueEmployeeCount() {
        return uniqueEmployees.size();
    }

    public int getDirectorySize() {
        return employeesById.size();
    }

    public void displayEmployeesRecursive() {
        displayEmployeesRecursive(0);
    }

    private void displayEmployeesRecursive(int index) {
        if (index >= employees.size()) {
            return;
        }
        Employee employee = employees.get(index);
        System.out.println(employee);
        System.out.println("Pay: " + employee.calculatePay());
        displayEmployeesRecursive(index + 1);
    }

    public double calculateTotalPayrollRecursive() {
        return calculateTotalPayrollRecursive(0);
    }

    private double calculateTotalPayrollRecursive(int index) {
        if (index >= employees.size()) {
            return 0.0;
        }
        return employees.get(index).calculatePay()
                + calculateTotalPayrollRecursive(index + 1);
    }

    public Employee findEmployeeRecursive(Employee target) {
        return findEmployeeRecursive(target, 0);
    }

    private Employee findEmployeeRecursive(Employee target, int index) {
        if (target == null || index >= employees.size()) {
            return null;
        }
        Employee employee = employees.get(index);
        if (employee.equals(target)) {
            return employee;
        }
        return findEmployeeRecursive(target, index + 1);
    }

    public void displayEmployees() {
        for (Employee employee : employees) {
            System.out.println(employee);
            System.out.println("Pay: " + employee.calculatePay());
        }
    }

    public double calculateTotalPayroll() {
        double total = 0;
        for (Employee employee : employees) {
            // Java uses the calculatePay method of the actual employee type.
            total = total + employee.calculatePay();
        }
        return total;
    }

    public void sortById() {
        Collections.sort(employees);
    }

    public void sortByPay() {
        Collections.sort(employees, new PayComparator());
    }
}