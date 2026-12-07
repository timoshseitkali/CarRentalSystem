package carrental;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    // CREATE — добавление клиента
    public void addCustomer(Customer customer) throws SQLException {
        String sql = "INSERT INTO customers " +
                "(username, password, full_name, phone_number) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, customer.getUsername());
            statement.setString(2, customer.getPassword());
            statement.setString(3, customer.getFullName());
            statement.setString(4, customer.getPhoneNumber());

            statement.executeUpdate();
            System.out.println("Customer added successfully!");
        }
    }

    // READ — получение всех клиентов
    public List<Customer> getAllCustomers() throws SQLException {
        List<Customer> customers = new ArrayList<>();

        String sql = "SELECT username, password, full_name, phone_number " +
                "FROM customers";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                Customer customer = new Customer(
                        resultSet.getString("username"),
                        resultSet.getString("password"),
                        resultSet.getString("full_name"),
                        resultSet.getString("phone_number")
                );

                customers.add(customer);
            }
        }

        return customers;
    }

    // READ — поиск клиента по username
    public Customer getCustomerByUsername(String username)
            throws SQLException {

        String sql = "SELECT username, password, full_name, phone_number " +
                "FROM customers WHERE username = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return new Customer(
                            resultSet.getString("username"),
                            resultSet.getString("password"),
                            resultSet.getString("full_name"),
                            resultSet.getString("phone_number")
                    );
                }
            }
        }

        return null;
    }

    // UPDATE — изменение телефона клиента
    public boolean updateCustomerPhone(String username, String newPhone)
            throws SQLException {

        String sql = "UPDATE customers SET phone_number = ? " +
                "WHERE username = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, newPhone);
            statement.setString(2, username);

            return statement.executeUpdate() > 0;
        }
    }

    // DELETE — удаление клиента
    public boolean deleteCustomer(String username) throws SQLException {
        String sql = "DELETE FROM customers WHERE username = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);

            return statement.executeUpdate() > 0;
        }
    }
}
