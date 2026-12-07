package carrental;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class PaymentDAO {

    // CREATE — сохранить платеж
    public void addPayment(Payment payment, String rentalId)
            throws SQLException {

        String sql = "INSERT INTO payments " +
                "(payment_id, rental_id, amount, method, status, payment_date) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, payment.getPaymentId());
            statement.setString(2, rentalId);
            statement.setDouble(3, payment.getAmount());
            statement.setString(4, payment.getMethod());
            statement.setString(5, payment.getStatus());
            statement.setTimestamp(
                    6, Timestamp.valueOf(payment.getPaymentDate())
            );

            statement.executeUpdate();

            System.out.println("Payment saved successfully!");
        }
    }

    // READ — получить все платежи
    public List<String> getAllPayments() throws SQLException {

        List<String> payments = new ArrayList<>();

        String sql = "SELECT * FROM payments";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                payments.add(
                        "Payment ID: " + resultSet.getString("payment_id") +
                                ", Rental ID: " + resultSet.getString("rental_id") +
                                ", Amount: " + resultSet.getDouble("amount") +
                                " KZT, Method: " + resultSet.getString("method") +
                                ", Status: " + resultSet.getString("status")
                );
            }
        }

        return payments;
    }

    // UPDATE — изменить статус платежа
    public boolean updatePaymentStatus(String paymentId, String status)
            throws SQLException {

        String sql = "UPDATE payments SET status = ? WHERE payment_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status);
            statement.setString(2, paymentId);

            return statement.executeUpdate() > 0;
        }
    }

    // DELETE — удалить платеж
    public boolean deletePayment(String paymentId) throws SQLException {

        String sql = "DELETE FROM payments WHERE payment_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, paymentId);

            return statement.executeUpdate() > 0;
        }
    }
}
