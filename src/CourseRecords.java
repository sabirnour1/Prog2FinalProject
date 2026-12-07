import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

// Part D Text file input and output
public class CourseRecords {

    // this inserts every course onto the file
    public void saveCourses(CollegeEmployeeSystem sys, String fileName)
            throws IOException {
        // im using the try with resources feature so that the writer can close automatically (lab 8)
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write("# Courses: type,code,title,department,hours,capacity\n");
            for (Course c : sys.getCourses()) {
                writer.write(c.getCourseType() + "," + c.getCourseCode() + "," + c.getTitle() + "," + c.getDepartment() + ","
                        + c.getWeeklyHours() + "," + c.getCapacity() + "\n");
            }
        }
    }

    // this writes every assignment onto the file, like the method above (lab 8)
    public void saveAssignments(CollegeEmployeeSystem sys, String fileName)
            throws IOException {
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write("# Assignments: employeeId,courseCode,hours,semester\n");
            for (TeachingAssignment t : sys.getTeachingAssignments()) {
                writer.write(t.getFaculty().getEmployeeId() + "," + t.getCourse().getCourseCode() + "," + t.getWeeklyHours() + "," + t.getSemester() + "\n");
            }
        }
    }

    // this allows the system to read the courses in the file and add them (lab 8)
    public String readCourses(CollegeEmployeeSystem sys, String fileName)
            throws IOException {
        int loaded = 0;
        int skipped = 0;

        try (Scanner input = new Scanner(new File(fileName))) {
            int lineNumber = 0;

            // counting the line number to return it at the end
            while (input.hasNextLine()) {
                String line = input.nextLine().trim();
                lineNumber++;

                // checks if the line is blank or Ignore blank lines and comment lines.
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                try {
                    String[] fields = line.split(",", -1);
                    if (fields.length != 6) {
                        throw new IllegalArgumentException("Supposed to be 6 fields, found " + fields.length + " instead.");
                    }

                    String type = fields[0].trim();
                    String code = fields[1].trim();
                    String title = fields[2].trim();
                    String department = fields[3].trim();
                    int hours = Integer.parseInt(fields[4].trim());   // checks if it's a number, fails if not
                    int capacity = Integer.parseInt(fields[5].trim());

                    // first field here will decide course type
                    Course course;
                    if (type.equalsIgnoreCase("LECTURE")) {
                        course = new LectureCourse(code, title, department, hours, capacity);
                    } else if (type.equalsIgnoreCase("LAB")) {
                        course = new LabCourse(code, title, department, hours, capacity);
                    } else {
                        throw new IllegalArgumentException("Unknown course type: " + type);
                    }

                    // returns false if the code already exists
                    if (!sys.addCourse(course)) {
                        throw new IllegalArgumentException("Duplicate course code: " + code);
                    }
                    loaded++; // counts amount of lines read to return it at the end

                } catch (RuntimeException e) {
                    // loop keeps going i believe, only skipped the first line
                    skipped++;
                    System.err.println("Skipped line " + lineNumber + ": " + e.getMessage() + ", line: " + line);
                }
            }
        }
        return "Courses loaded: " + loaded + ", skipped: " + skipped; // line amount and skipped line amount because of bad lines
    }

    // this allows the system to read assignments from the file and adds them, same logic as above
    public String readAssignments(CollegeEmployeeSystem sys, String fileName)
            throws IOException {
        int loaded = 0;
        int skipped = 0;

        try (Scanner input = new Scanner(new File(fileName))) {
            int lineNumber = 0;

            while (input.hasNextLine()) {
                String line = input.nextLine().trim();
                lineNumber++;

                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                try {
                    String[] fields = line.split(",", -1);
                    if (fields.length != 4) {
                        throw new IllegalArgumentException("Supposed to be 4 fields, found " + fields.length + " instead.");
                    }

                    String employeeId = fields[0].trim();
                    String courseCode = fields[1].trim();
                    int hours = Integer.parseInt(fields[2].trim());
                    String semester = fields[3].trim();

                    // i'm looking for an employee that exists here, pls don't add a second employee, that would create a dupe and possibly cause mistakes
                    Employee employee = sys.getEmployeeById(employeeId);
                    if (!(employee instanceof FacultyMember)) {
                        throw new IllegalArgumentException("The following ID doesn't match any faculty member: " + employeeId);
                    }

                    // looking for a course that exists, same thing as right above pls
                    Course course = sys.findCourseByCode(courseCode);
                    if (course == null) {
                        throw new IllegalArgumentException("Course not found: " + courseCode);
                    }

                    // method here checks for duplicate employees and courses as well as wrong hours and wrong semester
                    sys.assignFaculty((FacultyMember) employee, course, hours, semester);
                    loaded++;

                } catch (RuntimeException e) {
                    skipped++;
                    System.err.println("Skipped line " + lineNumber + ": " + e.getMessage() + ", line: " + line);
                }
            }
        }
        return "Assignments loaded: " + loaded + ", skipped: " + skipped;
    }
}