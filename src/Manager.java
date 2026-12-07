public abstract class Manager extends Employee {
    private String department;

    public Manager() {
        super();
        department = "Unknown";
    }

    public Manager(String employeeId, String name, double baseSalary, String department) {
        super(employeeId, name, baseSalary);
        this.department = department;
    }

    public Manager(Manager other) {
        super(other);
        department = other.department;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    @Override
    public String toString() {
        return super.toString() + ", Department: " + department;
    }
}
