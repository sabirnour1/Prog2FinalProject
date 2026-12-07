public abstract class Employee implements Comparable<Employee> {
    // The ID stays fixed so the HashSet and directory stay correct.
    private final String employeeId;
    private String name;
    private double baseSalary;

    public Employee() {
        this("Unknown", "Unknown", 0);
    }

    public Employee(String employeeId, String name, double baseSalary) {
        this.employeeId = employeeId;
        this.name = name;
        this.baseSalary = baseSalary;
    }

    public Employee(Employee other) {
        this(other.employeeId, other.name, other.baseSalary);
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getBaseSalary() {
        return baseSalary;
    }

    public void setBaseSalary(double baseSalary) {
        this.baseSalary = baseSalary;
    }

    // Methods kept from Assignment 1.
    public double getSalary() {
        return baseSalary;
    }

    public void giveRaise(double amount) {
        baseSalary = baseSalary + amount;
    }

    // All amounts are for one pay period.
    public abstract double calculatePay();

    // Sort by employee ID ascending.
    @Override
    public int compareTo(Employee other) {
        return employeeId.compareTo(other.employeeId);
    }

    // Employees are equal if they have the same ID, even in different subclasses.
    // All subclasses use this same rule.
    @Override
    public final boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Employee)) {
            return false;
        }
        Employee other = (Employee) obj;
        if (employeeId == null) {
            return other.employeeId == null;
        }
        return employeeId.equals(other.employeeId);
    }

    @Override
    public final int hashCode() {
        if (employeeId == null) {
            return 0;
        }
        return employeeId.hashCode();
    }

    @Override
    public String toString() {
        return "ID: " + employeeId + ", Name: " + name
                + ", Base salary: " + baseSalary;
    }
}
