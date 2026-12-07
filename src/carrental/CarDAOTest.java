
package carrental;

import java.sql.SQLException;

public class CarDAOTest {

    public static void main(String[] args) {

        CarDAO carDAO = new CarDAO();

        try {
            // UPDATE: меняем цену автомобиля
            System.out.println("--- UPDATE ---");
            carDAO.updateCarPrice("TEST001", 18000);

            // READ: проверяем новую цену
            System.out.println("\n--- READ ---");

            for (Car car : carDAO.getAllCars()) {
                if (car.getCarId().equals("TEST001")) {
                    car.displayInfo();
                }
            }

            // DELETE: удаляем тестовый автомобиль
            System.out.println("\n--- DELETE ---");
            carDAO.deleteCar("TEST001");

            System.out.println("\nTest completed!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
