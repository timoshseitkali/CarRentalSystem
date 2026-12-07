
package carrental;

public class Employee extends User {
    private String employeeId;
    private String position;

    public Employee(String username, String password,
                    String fullName, String employeeId,
                    String position) {
        super(username, password, fullName);
        setEmployeeId(employeeId);
        setPosition(position);
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        if (employeeId == null || employeeId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Employee ID cannot be empty."
            );
        }
        this.employeeId = employeeId;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        if (position == null || position.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Position cannot be empty."
            );
        }
        this.position = position;
    }

    @Override
    public String getRole() {
        return "Employee";
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("Employee ID: " + employeeId);
        System.out.println("Position: " + position);
    }
}
