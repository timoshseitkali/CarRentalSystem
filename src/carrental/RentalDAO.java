
package carrental;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RentalDAO {

    private final CarDAO carDAO = new CarDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();

    // CREATE — добавить аренду
    public void addRental(Rental rental) throws SQLException {

        String sql = "INSERT INTO rentals " +
                "(rental_id, username, car_id, start_date, days, " +
                "daily_price, total_price, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, rental.getRentalId());
            statement.setString(2, rental.getCustomer().getUsername());
            statement.setString(3, rental.getCar().getCarId());
            statement.setDate(4, Date.valueOf(rental.getStartDate()));
            statement.setInt(5, rental.getDetails().getDays());
            statement.setDouble(6, rental.getDetails().getDailyPrice());
            statement.setDouble(7, rental.getDetails().getTotalPrice());
            statement.setString(8, rental.getStatus());

            statement.executeUpdate();

            System.out.println("Rental saved successfully!");
        }
    }

    // READ — получить все аренды из MySQL
    public List<Rental> getAllRentals() throws SQLException {

        List<Rental> rentals = new ArrayList<>();

        Map<String, Car> cars = new HashMap<>();

        for (Car car : carDAO.getAllCars()) {
            cars.put(car.getCarId(), car);
        }

        String sql = "SELECT * FROM rentals";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                String rentalId = resultSet.getString("rental_id");
                String username = resultSet.getString("username");
                String carId = resultSet.getString("car_id");

                Customer customer =
                        customerDAO.getCustomerByUsername(username);

                Car car = cars.get(carId);

                if (customer == null || car == null) {
                    throw new SQLException(
                            "Customer or car not found for rental: " + rentalId
                    );
                }

                Rental rental = new Rental(
                        rentalId,
                        customer,
                        car,
                        resultSet.getInt("days"),
                        resultSet.getDouble("daily_price"),
                        resultSet.getDouble("total_price"),
                        resultSet.getDate("start_date").toLocalDate(),
                        resultSet.getString("status")
                );

                rentals.add(rental);
            }
        }

        return rentals;
    }

    // READ — получить аренды конкретного клиента
    public List<Rental> getRentalObjectsByUsername(String username)
            throws SQLException {

        List<Rental> result = new ArrayList<>();

        for (Rental rental : getAllRentals()) {
            if (rental.getCustomer().getUsername().equals(username)) {
                result.add(rental);
            }
        }

        return result;
    }

    // READ — получить текстовый список аренд клиента
    public List<String> getRentalsByUsername(String username)
            throws SQLException {

        List<String> rentals = new ArrayList<>();

        String sql = "SELECT * FROM rentals WHERE username = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    rentals.add(
                            "Rental ID: " + resultSet.getString("rental_id")
                                    + ", Car ID: " + resultSet.getString("car_id")
                                    + ", Status: " + resultSet.getString("status")
                    );
                }
            }
        }

        return rentals;
    }

    // UPDATE — изменить статус аренды
    public boolean updateRentalStatus(String rentalId, String status)
            throws SQLException {

        String sql = "UPDATE rentals SET status = ? WHERE rental_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status);
            statement.setString(2, rentalId);

            return statement.executeUpdate() > 0;
        }
    }

    // DELETE — удалить аренду
    public boolean deleteRental(String rentalId) throws SQLException {

        String sql = "DELETE FROM rentals WHERE rental_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, rentalId);

            return statement.executeUpdate() > 0;
        }
    }

    // Проверить, принадлежит ли аренда клиенту
    public boolean isRentalOwnedByCustomer(
            String rentalId,
            String username
    ) throws SQLException {

        String sql = "SELECT 1 FROM rentals " +
                "WHERE rental_id = ? AND username = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, rentalId);
            statement.setString(2, username);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }
}
