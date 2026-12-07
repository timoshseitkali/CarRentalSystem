
package carrental;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AuthService {

    private final CustomerDAO customerDAO = new CustomerDAO();

    private final Employee admin = configuredAdmin();

    private static Employee configuredAdmin() {
        String password = System.getenv("CAR_RENTAL_ADMIN_PASSWORD");
        if (password == null || password.isBlank() || password.length() < 4) {
            return null;
        }
        return new Employee("admin", password, "System Administrator", "E001", "Manager");
    }

    // Регистрация нового клиента
    public Customer register(
            String username,
            String password,
            String fullName,
            String phoneNumber
    ) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Username cannot be empty."
            );
        }

        if (password == null || password.length() < 4) {
            throw new IllegalArgumentException(
                    "Password must contain at least 4 characters."
            );
        }

        try {
            Customer existing =
                    customerDAO.getCustomerByUsername(username);

            if (existing != null) {
                throw new IllegalArgumentException(
                        "This username is already taken."
                );
            }

            Customer customer = new Customer(
                    username,
                    password,
                    fullName,
                    phoneNumber
            );

            customerDAO.addCustomer(customer);

            System.out.println("Registration successful!");

            return customer;

        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState())) {
                throw new IllegalArgumentException(
                        "This username is already taken."
                );
            }

            throw new IllegalStateException(
                    "Registration failed: " + e.getMessage(), e
            );
        }
    }

    // Авторизация сотрудника и клиента
    public User login(String username, String password) {

        if (username == null || password == null) {
            throw new IllegalArgumentException(
                    "Incorrect username or password."
            );
        }

        // Проверка сотрудника
        if (admin != null && admin.getUsername().equalsIgnoreCase(username)
                && admin.getPassword().equals(password)) {

            System.out.println("Login successful!");
            return admin;
        }

        // Проверка клиента в MySQL
        try {
            Customer customer =
                    customerDAO.getCustomerByUsername(username);

            if (customer != null
                    && customer.getPassword().equals(password)) {

                System.out.println("Login successful!");
                return customer;
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Login failed: " + e.getMessage(), e
            );
        }

        throw new IllegalArgumentException(
                "Incorrect username or password."
        );
    }

    // Получение всех пользователей
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();

        if (admin != null) {
            users.add(admin);
        }

        try {
            users.addAll(customerDAO.getAllCustomers());
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Cannot load users: " + e.getMessage(), e
            );
        }

        return users;
    }
}
