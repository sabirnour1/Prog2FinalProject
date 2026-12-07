/*
 * Existing part-time employee class. Part B sets its teaching limit to 9 hours.
 */
public class PartTimeFaculty extends FacultyMember {
    private double sessionAllowance;

    public PartTimeFaculty() {
        super();
        sessionAllowance = 0;
    }

    public PartTimeFaculty(String employeeId, String name, double baseSalary, String subject, double sessionAllowance) {
        super(employeeId, name, baseSalary, subject);
        this.sessionAllowance = sessionAllowance;
    }

    public PartTimeFaculty(PartTimeFaculty other) {
        super(other);
        sessionAllowance = other.sessionAllowance;
    }

    public double getSessionAllowance() {
        return sessionAllowance;
    }

    public void setSessionAllowance(double sessionAllowance) {
        this.sessionAllowance = sessionAllowance;
    }

    // Pay formula: Agreed base pay for the period + session allowance.
    @Override
    public double calculatePay() {
        return getBaseSalary() + sessionAllowance;
    }

    @Override
    public String toString() {
        return "PartTimeFaculty: " + super.toString()
                + ", Session allowance: " + sessionAllowance;
    }

    /* Part B: this faculty type can teach up to 9 hours per semester. */
    @Override
    public int getMaximumTeachingHours() {
        return 9;
    }
}
