
package carrental;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Payment {
    private final String paymentId;
    private final double amount;
    private final String method;
    private final String status;
    private final LocalDateTime paymentDate;

    public Payment(String paymentId, double amount, String method) {
        if (paymentId == null || paymentId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Payment ID cannot be empty."
            );
        }

        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "Payment amount must be positive."
            );
        }

        if (method == null || method.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Payment method cannot be empty."
            );
        }

        this.paymentId = paymentId;
        this.amount = amount;
        this.method = method;
        this.status = "PAID";
        this.paymentDate = LocalDateTime.now();
    }

    public String getPaymentId() {
        return paymentId;
    }

    public double getAmount() {
        return amount;
    }

    public String getMethod() {
        return method;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public void displayPayment() {
        System.out.println("\n===== PAYMENT DETAILS =====");
        System.out.println("Payment ID: " + paymentId);
        System.out.println("Amount: " + amount + " KZT");
        System.out.println("Method: " + method);
        System.out.println("Status: " + status);
        System.out.println(
                "Date: " + paymentDate.format(
                        DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")
                )
        );
    }
}
