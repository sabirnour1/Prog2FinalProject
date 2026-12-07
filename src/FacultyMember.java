/*
 * Existing faculty superclass. Part B adds the TeachingEligible contract.
 */
public abstract class FacultyMember extends Employee implements TeachingEligible{
    private String subject;

    public FacultyMember() {
        super();
        subject = "Unknown";
    }

    public FacultyMember(String employeeId, String name, double baseSalary, String subject) {
        super(employeeId, name, baseSalary);
        this.subject = subject;
    }

    public FacultyMember(FacultyMember other) {
        super(other);
        subject = other.subject;
    }



    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    @Override
    public String toString() {
        return super.toString() + ", Subject: " + subject;
    }
}
