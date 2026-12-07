/*
 * Part A: reports invalid course data or a course that cannot be removed.
 */
public class InvalidCourseException extends RuntimeException {
    public InvalidCourseException(String message) {
        super(message);
    }
}
