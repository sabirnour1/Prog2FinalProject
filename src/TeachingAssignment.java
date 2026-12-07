/*
 * Part B: connects one faculty member and course for a semester.
 * Assignment hours are fixed so changes must go through the system checks.
 */
public class TeachingAssignment {
    private final FacultyMember faculty;
    private final Course course;
    private final String term;
    private final int weeklyHours;

    /* Part B: validate both references, assigned hours and semester before storing them. */
    public TeachingAssignment(FacultyMember faculty, Course course,
                              int weeklyHours, String term) {
        if (faculty == null) {
            throw new InvalidTeachingAssignmentException("Faculty member cannot be null.");
        }
        if (course == null) {
            throw new InvalidTeachingAssignmentException("Course cannot be null.");
        }
        if (!Double.isFinite(weeklyHours) || weeklyHours <= 0) {
            throw new InvalidTeachingAssignmentException("Weekly hours must be positive.");
        }
        if (weeklyHours > course.getWeeklyHours()) {
            throw new InvalidTeachingAssignmentException("Assigned hours exceed the course hours.");
        }
        if (term == null || term.isBlank()) {
            throw new InvalidTeachingAssignmentException("Semester cannot be null or blank.");
        }
        this.faculty = faculty;
        this.course = course;
        this.weeklyHours = weeklyHours;
        this.term = term.trim();
    }

    public FacultyMember getFaculty() { return faculty; }
    public Course getCourse() { return course; }
    public int getWeeklyHours() { return weeklyHours; }
    /* Part B: keep the original term getter for existing callers. */
    public String getTerm() { return term; }
    /* Part B: semester is another name for the stored term. */
    public String getSemester() { return term; }

    // To change hours, remove and reassign through the system so it checks the limit.

    @Override
    public String toString() {
        return faculty.getName() + " teaches " + course.getTitle()
                + " (" + weeklyHours + " h/week, " + term + ")";
    }

}
