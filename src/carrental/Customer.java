
package carrental;

import java.util.ArrayList;
import java.util.List;

public class Customer extends User {
    private String phoneNumber;
    private final List<Rental> rentalHistory = new ArrayList<>();

    public Customer(String username, String password,
                    String fullName, String phoneNumber) {
        super(username, password, fullName);
        setPhoneNumber(phoneNumber);
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Phone number cannot be empty."
            );
        }
        this.phoneNumber = phoneNumber;
    }

    public List<Rental> getRentalHistory() {
        return new ArrayList<>(rentalHistory);
    }

    public void addRental(Rental rental) {
        if (rental == null) {
            throw new IllegalArgumentException(
                    "Rental cannot be null."
            );
        }
        rentalHistory.add(rental);
    }

    @Override
    public String getRole() {
        return "Customer";
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("Phone: " + phoneNumber);
    }
}
