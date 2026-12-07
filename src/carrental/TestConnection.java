
package carrental;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TestConnection {

    public static void main(String[] args) {

        String rentalId = "R1795450701967";

        try (Connection connection = DBConnection.getConnection()) {

            String sql = "SELECT total_price, status FROM rentals WHERE rental_id = ?";

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, rentalId);

                try (ResultSet result = statement.executeQuery()) {

                    if (!result.next()) {
                        System.out.println("Rental not found!");
                        return;
                    }

                    double amount = result.getDouble("total_price");
                    String status = result.getString("status");

                    System.out.println("Rental found!");
                    System.out.println("Amount: " + amount);
                    System.out.println("Status: " + status);

                    Payment payment = new Payment(
                            "P_TEST_001",
                            amount,
                            "Bank transfer"
                    );

                    PaymentDAO paymentDAO = new PaymentDAO();
                    paymentDAO.addPayment(payment, rentalId);

                    payment.displayPayment();
                }
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
}
