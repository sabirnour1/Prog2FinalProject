import java.util.Comparator;

public class PayComparator implements Comparator<Employee> {
    @Override
    public int compare(Employee first, Employee second) {
        int result = Double.compare(second.calculatePay(), first.calculatePay());
        if (result != 0) {
            return result;
        }
        // Same pay, so sort by name ascending.
        return first.getName().compareTo(second.getName());
    }
}
