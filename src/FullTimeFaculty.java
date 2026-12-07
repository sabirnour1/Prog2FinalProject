/*
 * Existing full-time employee class. Part B sets its teaching limit to 18 hours.
 */
public class FullTimeFaculty extends FacultyMember {
    private double teachingAllowance;

    public FullTimeFaculty() {
        super();
        teachingAllowance = 0;
    }

    public FullTimeFaculty(String employeeId, String name, double baseSalary, String subject, double teachingAllowance) {
        super(employeeId, name, baseSalary, subject);
        this.teachingAllowance = teachingAllowance;
    }

    public FullTimeFaculty(FullTimeFaculty other) {
        super(other);
        teachingAllowance = other.teachingAllowance;
    }

    public double getTeachingAllowance() {
        return teachingAllowance;
    }

    public void setTeachingAllowance(double teachingAllowance) {
        this.teachingAllowance = teachingAllowance;
    }

    // Pay formula: Base salary + teaching allowance.
    @Override
    public double calculatePay() {
        return getBaseSalary() + teachingAllowance;
    }

    @Override
    public String toString() {
        return "FullTimeFaculty: " + super.toString()
                + ", Teaching allowance: " + teachingAllowance;
    }

    /* Part B: this faculty type can teach up to 18 hours per semester. */
    @Override
    public int getMaximumTeachingHours() {
        return 18;
    }
}
