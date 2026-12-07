import java.util.Objects;
import java.util.Locale;

/*
 * Part A: common course information and validation for lecture and lab courses.
 */
public abstract class Course {
    private String courseCode;
    private String title;
    private String department;
    private int weeklyHours;
    private int capacity;
    /* Part A: require nonblank text and positive hours/capacity; normalize the course code. */
    public Course(String courseCode, String title, String department,
                  int weeklyHours, int capacity){
        //Course code must be unique
        if (courseCode == null || courseCode.isBlank()) {
            throw new InvalidCourseException("Course code cannot be null or blank.");
        }
        if (title == null || title.isBlank()) {
            throw new InvalidCourseException("Title cannot be null or blank.");
        }
        if (department == null || department.isBlank()) {
            throw new InvalidCourseException("Department cannot be null or blank.");
        }
        if (!Double.isFinite(weeklyHours) || weeklyHours <= 0) {
            throw new InvalidCourseException("Weekly hours must be positive.");
        }
        if (capacity <= 0) {
            throw new InvalidCourseException("Capacity must be positive.");
        }
        this.courseCode = courseCode.trim().toUpperCase(Locale.ROOT);
        this.title =  title;
        this.department = department;
        this.weeklyHours = weeklyHours;
        this.capacity = capacity;
    }

    /*
    The system must allow an administrator to:
    Add a course.
    Display all courses.
    Search for a course by course code.
    Remove a course, provided it has no teaching assignments.
     */



    public int getWeeklyHours() {return weeklyHours;}
    public int getCapacity() {return capacity;}
    public String getDepartment() {return department;}
    public String getTitle() {return title;}
    public String getCourseCode() {return courseCode;}

    /* Part A: each concrete course supplies its course type. */
    public abstract String getCourseType();
    /* Part A: matching course codes represent the same course. */
    @Override
    public boolean equals(Object o){
        if(this == o){return true;}
        if(!(o instanceof Course)){return false;}
        Course other = (Course) o;
        return courseCode.equalsIgnoreCase(other.courseCode);
    }

    /* Part A: use the same normalized code as the equality check. */
    @Override
    public int hashCode() {
        return Objects.hash(courseCode);
    }

    public String toString() {
        return "course Code: " + courseCode + "  title; " +title+ "  department; "+
                department+"  weekly Hours; "+ weeklyHours +"  capacity; " + capacity;
    }
}
