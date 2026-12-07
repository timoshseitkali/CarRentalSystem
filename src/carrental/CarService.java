
package carrental;

import java.sql.SQLException;
import java.util.List;

public class CarService {

    private final CarDAO carDAO = new CarDAO();

    public CarService() {
        try {
            // Если база пустая, добавляем начальные автомобили
            if (carDAO.getAllCars().isEmpty()) {

                carDAO.addCar(new EconomyCar(
                        "C001", "Toyota", "Corolla", 2022, 12000));

                carDAO.addCar(new EconomyCar(
                        "C002", "Hyundai", "Elantra", 2023, 14000));

                carDAO.addCar(new LuxuryCar(
                        "C003", "Mercedes-Benz", "E-Class", 2024, 45000));

                carDAO.addCar(new LuxuryCar(
                        "C004", "BMW", "5 Series", 2023, 40000));
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Cannot initialize cars: " + e.getMessage(), e);
        }
    }

    // READ: показываем доступные автомобили
    public void displayAvailableCars() {

        try {
            boolean found = false;

            for (Car car : carDAO.getAllCars()) {

                if (car.isAvailable()) {
                    car.displayInfo();
                    System.out.println("--------------------");
                    found = true;
                }
            }

            if (!found) {
                System.out.println("No cars are currently available.");
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Cannot load cars: " + e.getMessage(), e);
        }
    }

    // READ: поиск автомобиля по ID
    public Car findCarById(String carId) {

        try {
            for (Car car : carDAO.getAllCars()) {

                if (car.getCarId().equalsIgnoreCase(carId)) {
                    return car;
                }
            }

            throw new IllegalArgumentException(
                    "Car not found: " + carId);

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Cannot find car: " + e.getMessage(), e);
        }
    }

    // READ: получение всех автомобилей
    public List<Car> getAllCars() {

        try {
            return carDAO.getAllCars();

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Cannot load cars: " + e.getMessage(), e);
        }
    }

    // CREATE: добавление автомобиля
    public void addCar(Car car) {

        try {
            carDAO.addCar(car);

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Cannot add car: " + e.getMessage(), e);
        }
    }

    // UPDATE: изменение цены
    public void updateCarPrice(String carId, double newPrice) {

        try {
            carDAO.updateCarPrice(carId, newPrice);

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Cannot update car: " + e.getMessage(), e);
        }
    }

    // DELETE: удаление автомобиля
    public void deleteCar(String carId) {

        try {
            carDAO.deleteCar(carId);

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Cannot delete car: " + e.getMessage(), e);
        }
    }
}
