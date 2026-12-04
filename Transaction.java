
import java.time.LocalDate;

public class Transaction {

    private String description;
    private String category;
    private double amount;
    private String type;
    private LocalDate date;

    public Transaction(String description, String category,
                       double amount, String type) {

        this.description = description;
        this.category = category;
        this.amount = amount;
        this.type = type;
        this.date = LocalDate.now();
    }

    public Transaction(String description, String category,
                       double amount, String type, LocalDate date) {

        this.description = description;
        this.category = category;
        this.amount = amount;
        this.type = type;
        this.date = date;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public double getAmount() {
        return amount;
    }

    public String getType() {
        return type;
    }

    public LocalDate getDate() {
        return date;
    }

    public void displayTransaction() {

        System.out.printf(
                "%-12s | %-10s | %-15s | $%.2f | %s%n",
                date, type, category, amount, description
        );
    }
}
