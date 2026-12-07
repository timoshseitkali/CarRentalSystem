
package carrental;

public class LuxuryCar extends Car {

    public LuxuryCar(String carId, String brand, String model,
                     int year, double dailyPrice) {
        super(carId, brand, model, year, dailyPrice);
    }

    @Override
    public double calculateRentalPrice(int days) {
        if (days <= 0) {
            throw new IllegalArgumentException(
                    "Rental days must be positive."
            );
        }
        return getDailyPrice() * days * 1.20;
    }

    @Override
    public void displayInfo() {
        System.out.println("Category: Luxury");
        super.displayInfo();
    }
}
