
package carrental;

import java.time.LocalDate;

public class Rental {

    private final String rentalId;
    private final Customer customer;
    private final Car car;
    private final RentalDetails details;
    private final LocalDate startDate;
    private String status;

    // Обычный конструктор — создание новой аренды
    public Rental(String rentalId, Customer customer, Car car, int days) {

        if (rentalId == null || rentalId.trim().isEmpty()) {
            throw new IllegalArgumentException("Rental ID cannot be empty.");
        }

        if (customer == null || car == null) {
            throw new IllegalArgumentException(
                    "Customer and car are required."
            );
        }

        if (days <= 0) {
            throw new IllegalArgumentException(
                    "Rental days must be positive."
            );
        }

        if (!car.isAvailable()) {
            throw new IllegalStateException(
                    "This car is not available."
            );
        }

        this.rentalId = rentalId;
        this.customer = customer;
        this.car = car;
        this.startDate = LocalDate.now();
        this.status = "ACTIVE";

        double totalPrice = car.calculateRentalPrice(days);

        this.details = new RentalDetails(
                days,
                car.getDailyPrice(),
                totalPrice
        );

        car.setAvailable(false);
        customer.addRental(this);
    }

    // Конструктор для восстановления аренды из MySQL
    public Rental(
            String rentalId,
            Customer customer,
            Car car,
            int days,
            double dailyPrice,
            double totalPrice,
            LocalDate startDate,
            String status
    ) {
        this.rentalId = rentalId;
        this.customer = customer;
        this.car = car;
        this.details = new RentalDetails(days, dailyPrice, totalPrice);
        this.startDate = startDate;
        this.status = status;
    }

    public String getRentalId() {
        return rentalId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Car getCar() {
        return car;
    }

    public RentalDetails getDetails() {
        return details;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public String getStatus() {
        return status;
    }

    public void completeRental() {
        if (!"ACTIVE".equals(status)) {
            throw new IllegalStateException(
                    "Rental is not active."
            );
        }

        status = "COMPLETED";
        car.setAvailable(true);
    }

    public void displayRental() {
        System.out.println("\nRental ID: " + rentalId);
        System.out.println("Customer: " + customer.getFullName());

        System.out.println(
                "Car: " + car.getBrand() + " " + car.getModel()
        );

        System.out.println("Start date: " + startDate);
        System.out.println("Status: " + status);

        details.displayDetails();
    }
}
