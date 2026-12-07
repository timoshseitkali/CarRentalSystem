package carrental;

import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    private static final AuthService authService = new AuthService();
    private static CarService carService;
    private static final RentalService rentalService = new RentalService();
    private static final HistoryService historyService = new HistoryService();

    private static int nextPaymentId = 1;

    public static void main(String[] args) {
        if (args.length == 1 && "--gui".equals(args[0])) {
            Dashboard.main(args);
            return;
        }

        carService = new CarService();
        System.out.println("================================");
        System.out.println("     CAR RENTAL SYSTEM");
        System.out.println("================================");

        boolean running = true;

        while (running) {

            System.out.println("\n1. Register");
            System.out.println("2. Login");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine();

            try {
                switch (choice) {

                    case "1":
                        register();
                        break;

                    case "2":
                        User user = login();

                        if (user != null) {
                            if (user instanceof Customer) {
                                customerMenu((Customer) user);
                            } else if (user instanceof Employee) {
                                employeeMenu();
                            }
                        }
                        break;

                    case "0":
                        running = false;
                        System.out.println("Thank you for using our system!");
                        break;

                    default:
                        System.out.println("Invalid option. Try again.");
                }

            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());

            } catch (Exception e) {
                System.out.println("Unexpected error: " + e.getMessage());
            }
        }

        scanner.close();
    }

    // ================= REGISTRATION =================

    private static void register() {

        System.out.println("\n===== REGISTRATION =====");

        System.out.print("Username: ");
        String username = scanner.nextLine();

        System.out.print("Password: ");
        String password = scanner.nextLine();

        System.out.print("Full name: ");
        String fullName = scanner.nextLine();

        System.out.print("Phone number: ");
        String phone = scanner.nextLine();

        Customer customer = authService.register(
                username, password, fullName, phone
        );

        historyService.addRecord(
                "New customer registered: " + customer.getUsername()
        );
    }

    // ================= LOGIN =================

    private static User login() {

        System.out.println("\n===== LOGIN =====");

        System.out.print("Username: ");
        String username = scanner.nextLine();

        System.out.print("Password: ");
        String password = scanner.nextLine();

        User user = authService.login(username, password);

        historyService.addRecord(
                "User logged in: " + user.getUsername()
        );

        return user;
    }

    // ================= CUSTOMER MENU =================

    private static void customerMenu(Customer customer) {

        boolean loggedIn = true;

        while (loggedIn) {

            System.out.println("\n===== CUSTOMER MENU =====");
            System.out.println("Welcome, " + customer.getFullName());
            System.out.println("1. View available cars");
            System.out.println("2. Rent a car");
            System.out.println("3. Return a car");
            System.out.println("4. View my rentals");
            System.out.println("5. View my information");
            System.out.println("0. Logout");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine();

            try {
                switch (choice) {

                    case "1":
                        carService.displayAvailableCars();
                        break;

                    case "2":
                        rentCar(customer);
                        break;

                    case "3":
                        returnCar(customer);
                        break;

                    case "4":
                        showCustomerRentals(customer);
                        break;

                    case "5":
                        customer.displayInfo();
                        break;

                    case "0":
                        loggedIn = false;
                        System.out.println("Logged out successfully.");
                        break;

                    default:
                        System.out.println("Invalid option.");
                }

            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // ================= RENT CAR =================


    private static void rentCar(Customer customer) {

        carService.displayAvailableCars();

        System.out.print("Enter car ID: ");
        String carId = scanner.nextLine();

        Car car = carService.findCarById(carId);

        if (car == null) {
            throw new IllegalArgumentException("Car not found.");
        }

        if (!car.isAvailable()) {
            throw new IllegalStateException("This car is not available.");
        }

        System.out.print("Number of rental days: ");
        int days = Integer.parseInt(scanner.nextLine());

        Rental rental = rentalService.createRental(
                customer, car, days
        );

        historyService.addRecord(
                "Rental " + rental.getRentalId()
                        + " created for " + customer.getUsername()
        );

        System.out.println("\n===== PAYMENT =====");
        System.out.println("Amount: " + rental.getDetails().getTotalPrice());
        System.out.println("1. Cash");
        System.out.println("2. Bank transfer");
        System.out.print("Choose payment method: ");

        String paymentChoice = scanner.nextLine();
        String method;

        switch (paymentChoice) {
            case "1":
                method = "Cash";
                break;

            case "2":
                method = "Bank transfer";
                break;

            default:
                throw new IllegalArgumentException(
                        "Invalid payment method."
                );
        }

        Payment payment = new Payment(
                "P" + nextPaymentId++,
                rental.getDetails().getTotalPrice(),
                method
        );

        // Сохранение платежа в MySQL
        PaymentDAO paymentDAO = new PaymentDAO();

        try {
            paymentDAO.addPayment(payment, rental.getRentalId());
        } catch (java.sql.SQLException e) {
            throw new IllegalStateException(
                    "Error saving payment: " + e.getMessage(), e
            );
        }

        payment.displayPayment();

        historyService.addRecord(
                "Payment made for rental " + rental.getRentalId()
        );
    }

    // ================= RETURN CAR =================

    private static void returnCar(Customer customer) {

        showCustomerRentals(customer);

        System.out.print("Enter rental ID to return: ");
        String rentalId = scanner.nextLine();

        boolean belongsToCustomer = false;

        for (Rental rental : rentalService.getCustomerRentals(customer)) {

            if (rental.getRentalId().equalsIgnoreCase(rentalId)) {
                belongsToCustomer = true;
                break;
            }
        }

        if (!belongsToCustomer) {
            throw new IllegalArgumentException(
                    "This rental does not belong to your account."
            );
        }

        rentalService.returnCar(rentalId);

        historyService.addRecord(
                "Rental returned: " + rentalId
        );
    }

    // ================= CUSTOMER RENTALS =================

    private static void showCustomerRentals(Customer customer) {

        var rentals = rentalService.getCustomerRentals(customer);

        if (rentals.isEmpty()) {
            System.out.println("You have no rentals.");
            return;
        }

        for (Rental rental : rentals) {
            rental.displayRental();
        }
    }

    // ================= EMPLOYEE MENU =================

    private static void employeeMenu() {

        boolean loggedIn = true;

        while (loggedIn) {

            System.out.println("\n===== EMPLOYEE MENU =====");
            System.out.println("1. View available cars");
            System.out.println("2. View all rentals");
            System.out.println("3. View operation history");
            System.out.println("4. View all users");
            System.out.println("5. Add car");
            System.out.println("6. Update car price");
            System.out.println("7. Delete car");
            System.out.println("0. Logout");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine();

            try {
                switch (choice) {

                    case "1":
                        carService.displayAvailableCars();
                        break;

                    case "2":
                        rentalService.displayAllRentals();
                        break;

                    case "3":
                        historyService.displayHistory();
                        break;

                    case "4":
                        for (User user : authService.getAllUsers()) {
                            user.displayInfo();
                            System.out.println("--------------------");
                        }
                        break;

                    case "5":
                        addCar();
                        break;

                    case "6":
                        updateCarPrice();
                        break;

                    case "7":
                        deleteCar();
                        break;

                    case "0":
                        loggedIn = false;
                        System.out.println("Logged out successfully.");
                        break;

                    default:
                        System.out.println("Invalid option.");
                }

            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // ================= ADD CAR =================

    private static void addCar() {

        System.out.println("\n===== ADD CAR =====");

        System.out.print("Car ID: ");
        String id = scanner.nextLine();

        System.out.print("Brand: ");
        String brand = scanner.nextLine();

        System.out.print("Model: ");
        String model = scanner.nextLine();

        System.out.print("Year: ");
        int year = Integer.parseInt(scanner.nextLine());

        System.out.print("Daily price: ");
        double price = Double.parseDouble(scanner.nextLine());

        System.out.print("Category (Economy/Luxury): ");
        String category = scanner.nextLine();

        Car car;

        if (category.equalsIgnoreCase("Economy")) {

            car = new EconomyCar(
                    id, brand, model, year, price
            );

        } else if (category.equalsIgnoreCase("Luxury")) {

            car = new LuxuryCar(
                    id, brand, model, year, price
            );

        } else {
            throw new IllegalArgumentException("Invalid category.");
        }

        carService.addCar(car);

        System.out.println("Car added successfully!");
    }

    // ================= UPDATE CAR PRICE =================

    private static void updateCarPrice() {

        System.out.println("\n===== UPDATE CAR PRICE =====");

        System.out.print("Enter car ID: ");
        String id = scanner.nextLine();

        System.out.print("Enter new daily price: ");
        double price = Double.parseDouble(scanner.nextLine());

        if (price <= 0) {
            throw new IllegalArgumentException(
                    "Price must be positive."
            );
        }

        carService.updateCarPrice(id, price);

        System.out.println("Car price updated successfully!");
    }

    // ================= DELETE CAR =================

    private static void deleteCar() {

        System.out.println("\n===== DELETE CAR =====");

        System.out.print("Enter car ID: ");
        String id = scanner.nextLine();

        carService.deleteCar(id);

        System.out.println("Car deleted successfully!");
    }
}
