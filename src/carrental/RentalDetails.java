
package carrental;

public class RentalDetails {
    private int days;
    private double dailyPrice;
    private double totalPrice;

    public RentalDetails(int days, double dailyPrice, double totalPrice) {
        setDays(days);
        setDailyPrice(dailyPrice);
        setTotalPrice(totalPrice);
    }

    public int getDays() {
        return days;
    }

    public void setDays(int days) {
        if (days <= 0) {
            throw new IllegalArgumentException(
                    "Days must be greater than zero."
            );
        }
        this.days = days;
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

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        if (totalPrice <= 0) {
            throw new IllegalArgumentException(
                    "Total price must be positive."
            );
        }
        this.totalPrice = totalPrice;
    }

    public void displayDetails() {
        System.out.println("Rental days: " + days);
        System.out.println("Daily price: " + dailyPrice + " KZT");
        System.out.println("Total price: " + totalPrice + " KZT");
    }
}
