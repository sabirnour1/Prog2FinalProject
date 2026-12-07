public class ProjectManager extends Manager implements BonusEligible {
    private String projectName;
    private double projectAllowance;

    public ProjectManager() {
        super();
        projectName = "Unknown";
        projectAllowance = 0;
    }

    public ProjectManager(String employeeId, String name, double baseSalary, String department, String projectName, double projectAllowance) {
        super(employeeId, name, baseSalary, department);
        this.projectName = projectName;
        this.projectAllowance = projectAllowance;
    }

    public ProjectManager(ProjectManager other) {
        super(other);
        projectName = other.projectName;
        projectAllowance = other.projectAllowance;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public double getProjectAllowance() {
        return projectAllowance;
    }

    public void setProjectAllowance(double projectAllowance) {
        this.projectAllowance = projectAllowance;
    }

    // Pay formula: Base salary + project allowance + bonus.
    @Override
    public double calculatePay() {
        return getBaseSalary() + projectAllowance + calculateBonus();
    }

    // Bonus formula: 5% of base salary.
    @Override
    public double calculateBonus() {
        return getBaseSalary() * 0.05;
    }

    @Override
    public String toString() {
        return "ProjectManager: " + super.toString()
                + ", Project name: " + projectName
                + ", Project allowance: " + projectAllowance;
    }
}
