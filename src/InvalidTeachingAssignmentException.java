/*
 * Part B: reports an invalid teaching assignment without changing stored records.
 */
public class InvalidTeachingAssignmentException extends RuntimeException {
    public InvalidTeachingAssignmentException(String message) {
        super(message);
    }
}
