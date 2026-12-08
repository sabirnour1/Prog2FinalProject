/*
 * Registers the college's employees when the program starts.
 * Employees are not saved to a file in this project, so the same employees
 * (and the same IDs) must be registered before saved assignments are loaded.
 * Saved assignments refer to these employee IDs.
 */
public class SampleData {

    /* Register two full-time faculty, two part-time faculty and two managers. */
    public static void registerEmployees(CollegeEmployeeSystem system) {
        system.addEmployee(new FullTimeFaculty("E101", "Alex Martin", 4000, "Programming", 500));
        system.addEmployee(new FullTimeFaculty("E102", "Priya Shah", 4200, "Databases", 500));
        system.addEmployee(new PartTimeFaculty("E105", "Mina Chen", 1500, "Programming", 300));
        system.addEmployee(new PartTimeFaculty("E106", "Noah Roy", 1500, "Mathematics", 300));
        system.addEmployee(new DepartmentManager("E201", "Zoe Tremblay", 5000, "CST", 500));
        system.addEmployee(new ProjectManager("E202", "Ali Haddad", 5000, "IT", "Student Portal", 750));
    }
}

