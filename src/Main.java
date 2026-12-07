public class Main {
    public static void main(String[] args) {
        // demo for course, found at the bottom of the file
        // courseDemo();
        System.out.println("");

        // demo for file, found at the bottom of the file
        fileDemo();

        // everything below is from Assignment 3
        /*
        CollegeEmployeeSystem system = new CollegeEmployeeSystem();

        System.out.println("Empty recursive display (no employees)");
        system.displayEmployeesRecursive();
        System.out.println("Empty payroll (expected 0.0): "
                + system.calculateTotalPayrollRecursive());

        // Keep the same four employee types and pay formulas from Assignment 2.
        DepartmentManager departmentManager = new DepartmentManager(
                "E002", "Zoe", 5000, "Science", 500);
        ProjectManager projectManager = new ProjectManager(
                "E004", "Ali", 5000, "IT", "Student Portal", 750);
        FullTimeFaculty fullTimeFaculty = new FullTimeFaculty(
                "E003", "Mina", 4000, "Programming", 500);
        PartTimeFaculty partTimeFaculty = new PartTimeFaculty(
                "E001", "Noah", 1500, "Mathematics", 300);

        System.out.println("\nRegister three employees (expected true)");
        registerEmployee(system, departmentManager);
        registerEmployee(system, projectManager);
        registerEmployee(system, fullTimeFaculty);
        printCounts(system);

        // Question: When are two employees equal?
        // Answer: When they have the same employee ID, even in different roles.
        PartTimeFaculty duplicate = new PartTimeFaculty(
                "E002", "Another name", 1000, "English", 100);
        System.out.println("\nSame ID in different roles");
        System.out.println("equals (expected true): " + departmentManager.equals(duplicate));
        System.out.println("Same hash code (expected true): "
                + (departmentManager.hashCode() == duplicate.hashCode()));
        System.out.println("Duplicate registration (expected false, no exception)");
        registerEmployee(system, duplicate);
        printCounts(system);

        System.out.println("\nInvalid registrations");
        registerEmployee(system, null);
        registerEmployee(system, new FullTimeFaculty(null, "Test", 1000, "Art", 100));
        registerEmployee(system, new FullTimeFaculty("   ", "Test", 1000, "Art", 100));
        printCounts(system);

        System.out.println("\nValid registration after errors (expected true)");
        registerEmployee(system, partTimeFaculty);
        printCounts(system);

        System.out.println("\nRecursive employee display");
        system.displayEmployeesRecursive();
        System.out.println("Recursive payroll (expected 18300.0): "
                + system.calculateTotalPayrollRecursive());
        System.out.println("Original payroll method: " + system.calculateTotalPayroll());

        Employee employee = projectManager;
        System.out.println("Pay through an Employee reference: " + employee.calculatePay());
        BonusEligible firstBonus = departmentManager;
        BonusEligible secondBonus = projectManager;
        System.out.println("Department manager bonus: " + firstBonus.calculateBonus());
        System.out.println("Project manager bonus: " + secondBonus.calculateBonus());

        System.out.println("\nMap lookups");
        Employee found = system.getEmployeeById("E004");
        if (found != null) {
            System.out.println("Found E004: " + found);
        }
        if (system.getEmployeeById("E999") == null) {
            System.out.println("E999: Employee not found.");
        }

        // This is a separate object with E004, but a different role and name.
        Employee target = new PartTimeFaculty("E004", "Search", 0, "Other", 0);
        Employee missing = new PartTimeFaculty("E999", "Missing", 0, "Other", 0);
        System.out.println("\nRecursive search");
        System.out.println("Same ID finds the stored object (expected true): "
                + (system.findEmployeeRecursive(target) == projectManager));
        System.out.println("Missing employee (expected null): " + system.findEmployeeRecursive(missing));
        System.out.println("Null target (expected null): " + system.findEmployeeRecursive(null));
        // Question: Why does this search use equals() instead of ==?
        // Answer: A separate object with the same ID represents the same employee.

        System.out.println("\nSorted by ID (E001, E002, E003, E004)");
        system.sortById();
        system.displayEmployeesRecursive();

        System.out.println("\nSorted by pay, then name (Ali, Zoe, Mina, Noah)");
        system.sortByPay();
        system.displayEmployeesRecursive();
        // Ali and Zoe both earn 6000, so the name breaks the tie.
        // Comparable keeps the default ID order. Comparator gives the pay order.

        System.out.println("\nRemove E004 (expected true): " + system.removeEmployee("E004"));
        printCounts(system);
        System.out.println("Removed from map (expected null): " + system.getEmployeeById("E004"));
        System.out.println("Removed from list (expected null): " + system.findEmployeeRecursive(target));
        System.out.println("Payroll after removal (expected 12300.0): "
                + system.calculateTotalPayrollRecursive());
        System.out.println("Missing ID removal (expected false): " + system.removeEmployee("E999"));

        // Registering E004 again also checks that it was removed from the set.
        System.out.println("\nRegister removed employee again (expected true)");
        registerEmployee(system, projectManager);
        printCounts(system);

        // Keep the copy constructor test from Assignment 2.
        DepartmentManager copy = new DepartmentManager(departmentManager);
        System.out.println("\nCopy equals original (expected true): " + copy.equals(departmentManager));
        System.out.println("Copy is the same object (expected false): " + (copy == departmentManager));
        copy.setDepartment("Arts");
        System.out.println("Original department: " + departmentManager.getDepartment());
        System.out.println("Copy department: " + copy.getDepartment());
        */

    }
    // helper methods for the demos below
    // this helper method just helps me get a fresh system everytime i use a demo, quicker than just have the same lines to reset the system

    // need this to check if assignfaculty() throws an error, so it throws an exception when it's invalid and throws so that catch doesnt crash the program
    // it also prints the result i want so i can compare right away
    // also used so i dont have to rewrite the same lines over and over
    private static CollegeEmployeeSystem newSystem() {
        CollegeEmployeeSystem sys = new CollegeEmployeeSystem();
        sys.addEmployee(new DepartmentManager("E002", "Zoe", 5000, "Science", 500));
        sys.addEmployee(new FullTimeFaculty("E003", "Mina", 4000, "Programming", 500));
        sys.addEmployee(new PartTimeFaculty("E001", "Noah", 1500, "Mathematics", 300));
        return sys;
    }

    private static void tryAssign(CollegeEmployeeSystem sys, Employee e, Course c,
                                  int hours, String semester, String expected) {
        try {
            sys.assignFaculty(e, c, hours, semester);
            System.out.println("Assigned (expected " + expected + ")");
        } catch (RuntimeException ex) {
            System.out.println("Rejected: " + ex.getMessage() + "  (expected " + expected + ")");
        }
    }

    private static void courseDemo() {
        CollegeEmployeeSystem sys = newSystem();
        FacultyMember noah = (FacultyMember) sys.getEmployeeById("E001");   // max 9
        FacultyMember mina = (FacultyMember) sys.getEmployeeById("E003");   // max 18
        Employee zoe = sys.getEmployeeById("E002");                         // not faculty

        System.out.println("Part A:");
        System.out.println("Empty recursive display:");
        sys.displayCoursesRecursive();
        Course sn1 = new LectureCourse("420-SN1-RE", "Programming in Science", "CST", 6, 30);
        Course pr2 = new LabCourse("420-PR2-RE", "Programming Lab", "CST", 6, 24);
        Course db1 = new LectureCourse("420-DB1-RE", "Databases", "CST", 6, 30);
        System.out.println("Add 3 courses: " + sys.addCourse(sn1) + " " + sys.addCourse(pr2) + " " + sys.addCourse(db1));
        System.out.println("Duplicate code: " + sys.addCourse(new LabCourse("420-sn1-re", "copy", "CST", 3, 20)));
        try {
            new LectureCourse("420-ABC-RE", "", "CST", 3, 30);
            System.out.println("no title error didn't get rejected");
        } catch (InvalidCourseException e) {
            System.out.println("no title error rejected: " + e.getMessage());
        }
        System.out.println("test case sensitive " + sys.findCourseByCode(" 420-sn1-re "));
        System.out.println("test missing course: " + sys.findCourseByCode("000-XXX-00"));
        System.out.println("display all courses");
        sys.displayCoursesRecursive();

        System.out.println("");
        System.out.println("Part B: ");
        tryAssign(sys, noah, sn1, 6, "Fall 2026", "assigned");
        tryAssign(sys, noah, sn1, 6, "Fall 2026", "rejected: duplicate");
        tryAssign(sys, noah, pr2, 6, "Fall 2026", "rejected: workload 12 > 9");
        System.out.println("Noah's hours after failed attempt: " + sys.getAssignedHours(noah, "Fall 2026"));
        tryAssign(sys, noah, pr2, 3, "Fall 2026", "assigned");
        tryAssign(sys, noah, db1, 1, "Fall 2026", "rejected: workload 10 > 9");
        tryAssign(sys, noah, db1, 1, "Winter 2027", "assigned");
        tryAssign(sys, mina, sn1, 7, "Fall 2026", "rejected: exceeds max course hours");
        tryAssign(sys, mina, sn1, 0, "Fall 2026", "rejected: hours have to be positive");
        tryAssign(sys, mina, sn1, 6, "  ", "rejected: missing semester");
        tryAssign(sys, zoe, sn1, 3, "Fall 2026", "rejected: not a faculty");
        tryAssign(sys, mina, sn1, 6, "Fall 2026", "assigned");
        tryAssign(sys, mina, pr2, 6, "Fall 2026", "assigned");
        tryAssign(sys, mina, db1, 6, "Fall 2026", "assigned");
        System.out.println("Mina's hours: " + sys.getAssignedHours(mina, "Fall 2026")); // should be 18

        System.out.println("\nCourses for Noah, Fall 2026:");
        sys.displayCoursesForFaculty(noah, "Fall 2026");
        System.out.println("Faculty for SN1, Fall 2026:");
        sys.displayFacultyForCourse(sn1, "Fall 2026");

        System.out.println("");
        System.out.println("Remove course with any assignments:"); // should reject
        try {
            sys.removeCourse("420-SN1-RE");
            System.out.println("not rejected, should be");
        } catch (InvalidCourseException e) {
            System.out.println("rejected: " + e.getMessage());
        }
        System.out.println("Remove Noah with SN1: " + sys.removeAssignment(noah, sn1, "Fall 2026")); // should be true
        System.out.println("try to remove the assignment again: " + sys.removeAssignment(noah, sn1, "Fall 2026")); // should be false
        sys.addCourse(new LabCourse("420-TMP-RE", "Temp", "CST", 2, 10));
        System.out.println("Remove unassigned course (expected true): " + sys.removeCourse("420-TMP-RE"));

        System.out.println("Part C:");
        System.out.println(sys.facultyWorkloadReport("Fall 2026"));
        System.out.println(sys.courseAssignmentReport("fall 2026"));   // lower case to test case sensitivity
        System.out.println(sys.departmentSummary("Fall 2026"));
    }

    private static void fileDemo() {
        CourseRecords records = new CourseRecords();

        System.out.println("Part D: ");
        CollegeEmployeeSystem good = newSystem();
        System.out.println(records.loadAll(good, "courses.csv", "assignments.csv"));

        System.out.println("wrong courses + missing assignment file, should be 3, so not found");
        System.out.println(records.loadAll(newSystem(), "wrong_courses.csv", "missing.csv")); // should be 3 then not found

        System.out.println("Good courses + bad assignments, should be 4 out of 0 (wrong) and 3 out of 8"); // 4/0, 3/8
        System.out.println(records.loadAll(newSystem(), "courses.csv", "wrong_assignments.csv"));

        System.out.println("all files missing, shouldn't crash ");
        System.out.println(records.loadAll(newSystem(), "nope1.csv", "nope2.csv"));

        System.out.println("saved and then reload");
        System.out.println(records.saveAll(good, "saved_courses.csv", "saved_assignments.csv"));
        CollegeEmployeeSystem reloaded = newSystem();
        System.out.println(records.loadAll(reloaded, "saved_courses.csv", "saved_assignments.csv"));
        System.out.println("should have same counts " + (good.getCourses().size() == reloaded.getCourses().size() && good.getTeachingAssignments().size() == reloaded.getTeachingAssignments().size()));
    }

    // i think this is for assignment 3
    private static void registerEmployee(CollegeEmployeeSystem system, Employee employee) {
        try {
            boolean added = system.addEmployee(employee);
            System.out.println("Employee added: " + added);
        } catch (InvalidEmployeeException e) {
            System.out.println("Registration rejected: " + e.getMessage());
        }
    }

    private static void printCounts(CollegeEmployeeSystem system) {
        System.out.println("List / set / map sizes: " + system.getEmployeeCount()
                + " / " + system.getUniqueEmployeeCount() + " / " + system.getDirectorySize());
    }
} // end of class



