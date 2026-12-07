/*
 * Part B: demonstrates valid assignments, rejected requests and semester limits.
 */
public class TeachingAssignmentDemo {
    /* Run the Part B examples without opening a GUI. */
    public static void main(String[] args) {
        CollegeEmployeeSystem system = new CollegeEmployeeSystem();
        FullTimeFaculty fullTime = new FullTimeFaculty(
                "E101", "Alex", 4000, "Programming", 500);
        PartTimeFaculty partTime = new PartTimeFaculty(
                "E102", "Mina", 1500, "Programming", 300);
        Employee manager = new DepartmentManager(
                "E103", "Omar", 5000, "CST", 500);

        system.addEmployee(fullTime);
        system.addEmployee(partTime);
        system.addEmployee(manager);

        // Part A setup: register the courses used in the Part B tests.
        Course programming = new LectureCourse("420-P1", "Programming", "CST", 6, 30);
        Course lab = new LabCourse("420-L1", "Programming Lab", "CST", 3, 24);
        Course databases = new LectureCourse("420-D1", "Databases", "CST", 9, 30);
        Course extra = new LabCourse("420-X1", "Extra Lab", "CST", 1, 20);
        system.addCourse(programming);
        system.addCourse(lab);
        system.addCourse(databases);
        system.addCourse(extra);

        System.out.println("Valid assignments for Fall 2026");
        tryAssignment(system, fullTime, programming, 6, "Fall 2026");
        tryAssignment(system, fullTime, databases, 9, "Fall 2026");
        tryAssignment(system, fullTime, lab, 3, "Fall 2026");
        tryAssignment(system, partTime, programming, 6, "Fall 2026");
        tryAssignment(system, partTime, lab, 3, "Fall 2026");

        // Use the interface for both faculty types.
        TeachingEligible eligible = fullTime;
        System.out.println("Full-time hours: " + system.getAssignedHours(fullTime, "Fall 2026")
                + "/" + eligible.getMaximumTeachingHours());
        eligible = partTime;
        System.out.println("Part-time hours: " + system.getAssignedHours(partTime, "Fall 2026")
                + "/" + eligible.getMaximumTeachingHours());

        System.out.println("\nInvalid assignments");
        tryAssignment(system, fullTime, programming, 6, "Fall 2026"); // Duplicate.
        tryAssignment(system, partTime, extra, 1, "Fall 2026"); // Over 9 hours.
        tryAssignment(system, fullTime, extra, 1, "Fall 2026"); // Over 18 hours.
        tryAssignment(system, manager, lab, 1, "Fall 2026"); // Not faculty.
        tryAssignment(system, partTime, lab, 4, "Winter 2027"); // Lab has only 3 hours.
        tryAssignment(system, partTime, lab, 0, "Winter 2027"); // Not positive.
        System.out.println("Assignments after errors (expected 5): "
                + system.getTeachingAssignments().size());

        System.out.println("\nAlex's courses in Fall 2026");
        system.displayCoursesForFaculty(fullTime, "Fall 2026");
        System.out.println("\nFaculty teaching Programming in Fall 2026");
        system.displayFacultyForCourse(programming, "Fall 2026");

        // A different semester has a separate workload limit.
        System.out.println("\nAssign Mina in Winter 2027");
        tryAssignment(system, partTime, programming, 6, "Winter 2027");
        System.out.println("Winter hours: " + system.getAssignedHours(partTime, "Winter 2027"));

        try {
            system.removeCourse(programming.getCourseCode());
        } catch (InvalidCourseException e) {
            System.out.println("Course removal rejected: " + e.getMessage());
        }

        System.out.println("\nRemove an assignment: "
                + system.removeAssignment(fullTime, databases, "Fall 2026"));
        System.out.println("Alex's hours after removal: "
                + system.getAssignedHours(fullTime, "Fall 2026"));
        System.out.println("Remove it again (expected false): "
                + system.removeAssignment(fullTime, databases, "Fall 2026"));
        System.out.println("Remove the unassigned database course: "
                + system.removeCourse(databases.getCourseCode()));
    }

    /* Attempt an assignment and display a clear message if validation rejects it. */
    private static void tryAssignment(CollegeEmployeeSystem system, Employee employee,
                                      Course course, int hours, String semester) {
        try {
            System.out.println("Assignment added: "
                    + system.assignFaculty(employee, course, hours, semester));
        } catch (InvalidTeachingAssignmentException e) {
            System.out.println("Assignment rejected: " + e.getMessage());
        }
    }
}
