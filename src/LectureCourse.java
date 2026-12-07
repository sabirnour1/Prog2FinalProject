/*
 * Part A: a lecture course that uses the shared Course fields.
 */
public class LectureCourse extends Course{


    public LectureCourse(String courseCode, String title, String department,
                         int weeklyHours, int capacity){
        super(courseCode, title, department, weeklyHours, capacity);
    }

    /* Part A: return the type of this course. */
    @Override
    public String getCourseType() {
        return "Lecture";
    }
}
