import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Locale;

/*
 * Stores employees, courses and teaching assignments.
 * Part A manages courses. Part B manages assignments and teaching hours.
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

    /* Initialize the employee, course and teaching assignment collections. */
    public CollegeEmployeeSystem() {
        employees = new ArrayList<>();
        uniqueEmployees = new HashSet<>();
        employeesById = new HashMap<>();
        coursesByCode = new HashMap<>();
        courses = new ArrayList<>();
        teachingAssignments = new ArrayList<>();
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
    public String displayCoursesRecursive(int index) {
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
                return true;
            }
        }
        return false;
    }

    /* Part B: display a selected faculty member's courses for one semester. */
    public void displayCoursesForFaculty(FacultyMember faculty, String semester) {
        if (faculty == null) {
            throw new InvalidTeachingAssignmentException("Faculty member cannot be null.");
        }
        semester = validateSemester(semester);
        boolean found = false;
        for (TeachingAssignment assignment : teachingAssignments) {
            if (assignment.getFaculty().equals(faculty)
                    && assignment.getSemester().equalsIgnoreCase(semester)) {
                System.out.println(assignment.getCourse().getCourseCode() + " - "
                        + assignment.getCourse().getTitle() + " - "
                        + assignment.getWeeklyHours() + " hours");
                found = true;
            }
        }
        if (!found) {
            System.out.println("No courses assigned for this semester.");
        }
    }

    /* Part B: display the faculty assigned to a selected course for one semester. */
    public void displayFacultyForCourse(Course course, String semester) {
        if (course == null) {
            throw new InvalidTeachingAssignmentException("Course cannot be null.");
        }
        semester = validateSemester(semester);
        boolean found = false;
        for (TeachingAssignment assignment : teachingAssignments) {
            if (assignment.getCourse().equals(course)
                    && assignment.getSemester().equalsIgnoreCase(semester)) {
                FacultyMember faculty = assignment.getFaculty();
                System.out.println(faculty.getEmployeeId() + " - " + faculty.getName()
                        + " - " + assignment.getWeeklyHours() + " hours");
                found = true;
            }
        }
        if (!found) {
            System.out.println("No faculty assigned for this semester.");
        }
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

    // Part C: Workload report methods:
    // Part C, 1: this is to return the name, id, assigned courses, weekly hours, maximum hours and remaining hours for faculties
    public String facultyWorkloadReport(String semester){
        String report = "Full faculty report: ";
        for (Employee e : employees){
            if (e instanceof FacultyMember){
                FacultyMember f = (FacultyMember) e; // have to downcast cus i won't be able to use some methods below
                report += "\nName : " + f.getName(); // when i do report += i'm putting all the info into 1 string variable

                report += "\nEmployee ID : " + f.getEmployeeId();

                report += "\nAssigned Courses: ";
                for (TeachingAssignment t : teachingAssignments){
                    if (t.getFaculty().equals(f) && t.getSemester().equals(semester)){
                        report += "\n" + t.getCourse().getCourseCode();
                    }
                }

                int totalHours = getAssignedHours(f, semester);
                report += "\nTotal weekly hours:  " + totalHours;

                int maxHours = f.getMaximumTeachingHours();
                report += "\nMaximum hours: " + maxHours;

                report += "\nRemaining hours: " + (maxHours - totalHours);
            }
        }
        return report;
    }

    // Part C, 2: this it to display the course code, title, type and assigned faculty members
    public String courseAssignmentReport(String semester) {
        String report = "Course assignment report: ";

        for (Course c : courses) {
            report += "\nCode : " + c.getCourseCode();

            report += "\nTitle : " + c.getTitle();

            report += "\nType : " + c.getCourseType();

            report += "\nAssigned Faculty: ";

            for (TeachingAssignment t : teachingAssignments) {
                if (t.getCourse().equals(c) && t.getSemester().equals(semester)) {
                    report += "\n" + t.getFaculty().getName();
                }
            }
        }
        return report;
    }

    // Part C, 3: this it to display the number of courses and total assigned teaching hours for departments
    public String departmentSummary(String semester) {
        String report = "Department summary: ";

        // list of the department names
        ArrayList<String> departments = new ArrayList<>();
        for (Course c : courses) {
            if (!departments.contains(c.getDepartment())) {
                departments.add(c.getDepartment());
            }
        }

        for (String dep : departments) { // counting all the courses that match the department
            int count = 0;
            for (Course c : courses) {
                if (c.getDepartment().equals(dep)) {
                    count++;
                }
            }
            report += "\nDepartment : " + dep;

            report += "\nNumber of courses : " + count;

            int totalHours = 0;
            for (TeachingAssignment t : teachingAssignments) {
                if (t.getCourse().getDepartment().equals(dep) && t.getSemester().equals(semester)) {
                    totalHours += t.getWeeklyHours();
                }
            }
            report += "\nTotal assigned hours : " + totalHours;
        }
        return report;
    }

    // ===== End of Part C =====

    // Part D getter method to create a copy of the courses in this class real quick
    public ArrayList<Course> getCourses() {
        return new ArrayList<>(courses);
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