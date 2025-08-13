package paymentsystem;

import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

// Abstract base class
abstract class Payment {
    private final String transactionId;
    private final LocalDateTime dateTime;
    protected double amount;

    public Payment(double amount) {
        this.transactionId = UUID.randomUUID().toString();
        this.dateTime = LocalDateTime.now();
        this.amount = amount;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getFormattedDateTime() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return dateTime.format(formatter);
    }

    public String formatAmount(double amt) {
        return NumberFormat.getCurrencyInstance(Locale.US).format(amt);
    }

    public abstract boolean processPayment();

    public void generateReceipt(String method, boolean status) {
        System.out.println("\n===== PAYMENT RECEIPT =====");
        System.out.println("Transaction ID: " + getTransactionId());
        System.out.println("Date/Time: " + getFormattedDateTime());
        System.out.println("Payment Method: " + method);
        System.out.println("Amount: " + formatAmount(amount));
        System.out.println("Status: " + (status ? "SUCCESS" : "FAILED"));
        System.out.println("===========================\n");
    }
}

// Derived class: Credit Card
class CreditCardPayment extends Payment {
    public CreditCardPayment(double amount) {
        super(amount);
    }

    @Override
    public boolean processPayment() {
        System.out.println("\nProcessing Credit Card payment of " + formatAmount(amount) + "...");
        System.out.println("Step 1: Validating card number.");
        System.out.println("Step 2: Checking available credit.");
        System.out.println("Step 3: Charging the card.");
        return new Random().nextInt(100) < 90; // 90% success rate
    }
}

// Derived class: PayPal
class PayPalPayment extends Payment {
    public PayPalPayment(double amount) {
        super(amount);
    }

    @Override
    public boolean processPayment() {
        System.out.println("\nProcessing PayPal payment of " + formatAmount(amount) + "...");
        System.out.println("Step 1: Logging into PayPal account.");
        System.out.println("Step 2: Verifying linked bank or card.");
        System.out.println("Step 3: Transferring funds.");
        return new Random().nextInt(100) < 95; // 95% success rate
    }
}

// Derived class: UPI
class UPIPayment extends Payment {
    public UPIPayment(double amount) {
        super(amount);
    }

    @Override
    public boolean processPayment() {
        System.out.println("\nProcessing UPI payment of " + formatAmount(amount) + "...");
        System.out.println("Step 1: Opening UPI app.");
        System.out.println("Step 2: Verifying UPI ID and PIN.");
        System.out.println("Step 3: Sending payment request.");
        return new Random().nextInt(100) < 98; // 98% success rate
    }
}

// Main Class
public class PaymentDemo {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        List<Payment> history = new ArrayList<>();
        boolean running = true;

        System.out.println("===== Welcome to the Advanced Payment System =====");

        while (running) {
            System.out.println("\nSelect Payment Method:");
            System.out.println("1. Credit Card");
            System.out.println("2. PayPal");
            System.out.println("3. UPI");
            System.out.println("4. View Transaction History");
            System.out.println("5. Exit");
            System.out.print("Enter choice: ");
            int choice = scanner.nextInt();

            if (choice == 5) {
                running = false;
                break;
            }

            if (choice == 4) {
                if (history.isEmpty()) {
                    System.out.println("\nNo transactions yet.");
                } else {
                    System.out.println("\n===== TRANSACTION HISTORY =====");
                    for (Payment p : history) {
                        System.out.println(p.getTransactionId() + " | " + p.getFormattedDateTime() + " | " 
                                + p.getClass().getSimpleName().replace("Payment", "") + " | " 
                                + p.formatAmount(p.amount));
                    }
                }
                continue;
            }

            System.out.print("Enter payment amount: $");
            double amount = scanner.nextDouble();

            if (amount <= 0) {
                System.out.println("Invalid amount. Please enter a value greater than 0.");
                continue;
            }

            // Apply discount for large amounts
            if (amount > 500) {
                System.out.println("🎉 You are eligible for a 10% discount!");
                amount *= 0.9;
            }

            Payment payment;
            switch (choice) {
                case 1 -> payment = new CreditCardPayment(amount);
                case 2 -> payment = new PayPalPayment(amount);
                case 3 -> payment = new UPIPayment(amount);
                default -> {
                    System.out.println("Invalid choice. Try again.");
                    continue;
                }
            }

            boolean success = payment.processPayment();
            if (!success) {
                System.out.println("⚠ Payment failed! Retrying...");
                success = payment.processPayment();
            }

            payment.generateReceipt(payment.getClass().getSimpleName().replace("Payment", ""), success);
            if (success) {
                history.add(payment);
            }
        }

        System.out.println("\nThank you for using our payment system!");
        scanner.close();
    }
}
