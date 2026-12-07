public class Main {
    public static void main(String[] args) {
        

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
}
