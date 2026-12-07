
package carrental;

public abstract class Car {
    private String carId;
    private String brand;
    private String model;
    private int year;
    private double dailyPrice;
    private boolean available;

    public Car(String carId, String brand, String model,
               int year, double dailyPrice) {
        setCarId(carId);
        setBrand(brand);
        setModel(model);
        setYear(year);
        setDailyPrice(dailyPrice);
        this.available = true;
    }

    public String getCarId() {
        return carId;
    }

    public void setCarId(String carId) {
        if (carId == null || carId.trim().isEmpty()) {
            throw new IllegalArgumentException("Car ID cannot be empty.");
        }
        this.carId = carId;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        if (brand == null || brand.trim().isEmpty()) {
            throw new IllegalArgumentException("Brand cannot be empty.");
        }
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        if (model == null || model.trim().isEmpty()) {
            throw new IllegalArgumentException("Model cannot be empty.");
        }
        this.model = model;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        if (year < 1900 || year > 2100) {
            throw new IllegalArgumentException("Invalid car year.");
        }
        this.year = year;
    }

    public double getDailyPrice() {
        return dailyPrice;
    }

    public void setDailyPrice(double dailyPrice) {
        if (dailyPrice <= 0) {
            throw new IllegalArgumentException(
                    "Daily price must be positive."
            );
        }
        this.dailyPrice = dailyPrice;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public abstract double calculateRentalPrice(int days);

    public void displayInfo() {
        System.out.println("ID: " + carId);
        System.out.println("Car: " + brand + " " + model);
        System.out.println("Year: " + year);
        System.out.println("Price per day: " + dailyPrice + " KZT");
        System.out.println("Available: " + (available ? "Yes" : "No"));
    }
}
