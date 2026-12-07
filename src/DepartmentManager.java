public class DepartmentManager extends Manager implements BonusEligible {
    private double managementAllowance;

    public DepartmentManager() {
        super();
        managementAllowance = 0;
    }

    public DepartmentManager(String employeeId, String name, double baseSalary, String department, double managementAllowance) {
        super(employeeId, name, baseSalary, department);
        this.managementAllowance = managementAllowance;
    }

    public DepartmentManager(DepartmentManager other) {
        super(other);
        managementAllowance = other.managementAllowance;
    }

    public double getManagementAllowance() {
        return managementAllowance;
    }

    public void setManagementAllowance(double managementAllowance) {
        this.managementAllowance = managementAllowance;
    }

    // Pay formula: Base salary + management allowance + bonus.
    @Override
    public double calculatePay() {
        return getBaseSalary() + managementAllowance + calculateBonus();
    }

    // Bonus formula: 10% of base salary.
    @Override
    public double calculateBonus() {
        return getBaseSalary() * 0.10;
    }

    @Override
    public String toString() {
        return "DepartmentManager: " + super.toString()
                + ", Management allowance: " + managementAllowance;
    }
}
