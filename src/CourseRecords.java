import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

// Part D Text file input and output
public class CourseRecords {
    public static final String COURSE_FILE = "college_courses.csv";
    public static final String ASSIGNMENT_FILE = "college_assignments.csv";

    // this inserts every course onto the file
    public void saveCourses(CollegeEmployeeSystem sys, String fileName)
            throws IOException {
        // im using the try with resources feature so that the writer can close automatically (lab 8)
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write("# Courses: type,code,title,department,hours,capacity\n");
            for (Course c : sys.getCourses()) {
                writer.write(c.getCourseType().toUpperCase() + "," + c.getCourseCode() + "," + c.getTitle() + "," + c.getDepartment() + ","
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
                    } // if it's not 6 fields, it won't match whatever's below and is obviously not natural since there's always 6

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
    // this is to load the courses and assignments with exceptions so it doesn't crash
    public String loadAll(CollegeEmployeeSystem sys, String coursesFile, String assignmentsFile) {
        String result;
        try {
            result = readCourses(sys, coursesFile);
        } catch (FileNotFoundException e) {
            result = "Course file not found " + coursesFile;
        } catch (IOException e) {
            result = "Can't read the following file: " + coursesFile + ": " + e.getMessage();
        }
        try {
            result += "\n" + readAssignments(sys, assignmentsFile);
        } catch (FileNotFoundException e) {
            result += "\nAssignment file not found " + assignmentsFile;
        } catch (IOException e) {
            result += "\nCan't read the following file: " + assignmentsFile + e.getMessage();
        }
        return result;
    }

    // this saves courses and assignments, any Save courses and assignments; report any write error as text. */
    public String saveAll(CollegeEmployeeSystem sys, String coursesFile, String assignmentsFile) {
        try {
            saveCourses(sys, coursesFile);
            saveAssignments(sys, assignmentsFile);
            return "Successfully saved " + sys.getCourses().size() + " courses and " + sys.getTeachingAssignments().size() + " assignments.";
        } catch (IOException e) {
            return "Failed to save: " + e.getMessage();
        }
    }
}