package carrental;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CarDAO {

    // CREATE: добавление автомобиля
    public void addCar(Car car) throws SQLException {

        String sql = "INSERT INTO cars " +
                "(car_id, brand, model, year, daily_price, available, category) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, car.getCarId());
            statement.setString(2, car.getBrand());
            statement.setString(3, car.getModel());
            statement.setInt(4, car.getYear());
            statement.setDouble(5, car.getDailyPrice());
            statement.setBoolean(6, car.isAvailable());

            String category = car instanceof LuxuryCar
                    ? "Luxury" : "Economy";

            statement.setString(7, category);

            statement.executeUpdate();

            System.out.println("Car added successfully!");
        }
    }

    // READ: получение всех автомобилей
    public List<Car> getAllCars() throws SQLException {

        List<Car> cars = new ArrayList<>();

        String sql = "SELECT * FROM cars";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                String category = result.getString("category");

                Car car;

                if ("Luxury".equalsIgnoreCase(category)) {
                    car = new LuxuryCar(
                            result.getString("car_id"),
                            result.getString("brand"),
                            result.getString("model"),
                            result.getInt("year"),
                            result.getDouble("daily_price")
                    );
                } else {
                    car = new EconomyCar(
                            result.getString("car_id"),
                            result.getString("brand"),
                            result.getString("model"),
                            result.getInt("year"),
                            result.getDouble("daily_price")
                    );
                }

                car.setAvailable(result.getBoolean("available"));
                cars.add(car);
            }
        }

        return cars;
    }

    // UPDATE: изменение цены автомобиля
    public void updateCarPrice(String carId, double newPrice)
            throws SQLException {

        String sql = "UPDATE cars SET daily_price = ? WHERE car_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setDouble(1, newPrice);
            statement.setString(2, carId);

            int rows = statement.executeUpdate();

            System.out.println(rows > 0
                    ? "Car updated successfully!"
                    : "Car not found.");
        }
    }

    // DELETE: удаление автомобиля
    public void deleteCar(String carId) throws SQLException {

        String sql = "DELETE FROM cars WHERE car_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, carId);

            int rows = statement.executeUpdate();

            System.out.println(rows > 0
                    ? "Car deleted successfully!"
                    : "Car not found.");
        }
    }

    // UPDATE: изменение доступности автомобиля
    public boolean updateCarAvailability(String carId, boolean available)
            throws SQLException {

        String sql = "UPDATE cars SET available = ? WHERE car_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setBoolean(1, available);
            statement.setString(2, carId);

            return statement.executeUpdate() > 0;
        }
    }

}
