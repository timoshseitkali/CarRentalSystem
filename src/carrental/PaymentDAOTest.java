
package carrental;

import java.sql.SQLException;

public class PaymentDAOTest {

    public static void main(String[] args) {

        PaymentDAO paymentDAO = new PaymentDAO();

        try {
            boolean deleted = paymentDAO.deletePayment("P1");

            if (deleted) {
                System.out.println("Payment deleted successfully!");
            } else {
                System.out.println("Payment not found.");
            }

            System.out.println("\n===== CHECK PAYMENTS =====");

            for (String payment : paymentDAO.getAllPayments()) {
                System.out.println(payment);
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
