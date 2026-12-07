
package carrental;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RentalService {

    private final List<Rental> rentals = new ArrayList<>();
    private final RentalDAO rentalDAO = new RentalDAO();
    private final CarDAO carDAO = new CarDAO();

    // CREATE — создать и сохранить аренду
    public Rental createRental(Customer customer, Car car, int days) {

        Rental rental = new Rental(
                "R" + System.currentTimeMillis(),
                customer,
                car,
                days
        );

        try {
            rentalDAO.addRental(rental);

            boolean updated = carDAO.updateCarAvailability(
                    car.getCarId(),
                    false
            );

            if (!updated) {
                rentalDAO.deleteRental(rental.getRentalId());
                car.setAvailable(true);

                throw new IllegalStateException(
                        "Car availability could not be updated."
                );
            }

            rentals.add(rental);

            System.out.println("Rental created successfully!");
            rental.displayRental();

            return rental;

        } catch (SQLException e) {
            car.setAvailable(true);

            throw new IllegalStateException(
                    "Error saving rental: " + e.getMessage(), e
            );
        }
    }

    // UPDATE — вернуть автомобиль
    public void returnCar(String rentalId) {

        try {
            List<Rental> databaseRentals = rentalDAO.getAllRentals();

            Rental foundRental = null;

            for (Rental rental : databaseRentals) {
                if (rental.getRentalId().equalsIgnoreCase(rentalId)) {
                    foundRental = rental;
                    break;
                }
            }

            if (foundRental == null) {
                throw new IllegalArgumentException(
                        "Rental not found: " + rentalId
                );
            }

            if (!"ACTIVE".equals(foundRental.getStatus())) {
                throw new IllegalStateException(
                        "Rental is not active."
                );
            }

            boolean updated = rentalDAO.updateRentalStatus(
                    rentalId,
                    "COMPLETED"
            );

            if (!updated) {
                throw new IllegalStateException(
                        "Could not update rental status."
                );
            }

            boolean carUpdated = carDAO.updateCarAvailability(
                    foundRental.getCar().getCarId(),
                    true
            );

            if (!carUpdated) {
                rentalDAO.updateRentalStatus(rentalId, "ACTIVE");

                throw new IllegalStateException(
                        "Could not update car availability."
                );
            }

            foundRental.completeRental();

            System.out.println("Car returned successfully!");

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Error returning car: " + e.getMessage(), e
            );
        }
    }

    // READ — получить все аренды из MySQL
    public List<Rental> getAllRentals() {

        try {
            rentals.clear();
            rentals.addAll(rentalDAO.getAllRentals());

            return new ArrayList<>(rentals);

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Error loading rentals: " + e.getMessage(), e
            );
        }
    }

    // READ — получить аренды конкретного клиента из MySQL
    public List<Rental> getCustomerRentals(Customer customer) {

        try {
            return rentalDAO.getRentalObjectsByUsername(
                    customer.getUsername()
            );

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Error loading customer rentals: " + e.getMessage(), e
            );
        }
    }

    // READ — показать все аренды
    public void displayAllRentals() {

        List<Rental> allRentals = getAllRentals();

        if (allRentals.isEmpty()) {
            System.out.println("No rentals found.");
            return;
        }

        for (Rental rental : allRentals) {
            rental.displayRental();
        }
    }
}
