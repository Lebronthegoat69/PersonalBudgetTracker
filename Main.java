
import java.util.ArrayList;
import java.util.Scanner;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class Main {

    static ArrayList<Transaction> transactions = new ArrayList<>();
    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        loadTransactions();

        boolean running = true;

        System.out.println("=================================");
        System.out.println("      PERSONAL BUDGET TRACKER");
        System.out.println("=================================");

        while (running) {

            System.out.println("\nMAIN MENU");
            System.out.println("1. Add Income");
            System.out.println("2. Add Expense");
            System.out.println("3. View Transactions");
            System.out.println("4. View Budget Summary");
            System.out.println("5. Search by Category");
            System.out.println("6. Spending by Category");
            System.out.println("7. Delete Transaction");
            System.out.println("8. Save Transactions");
            System.out.println("9. Exit");

            System.out.print("\nChoose an option: ");

            String choice = scanner.nextLine();

            switch (choice) {

                case "1":
                    addTransaction("Income");
                    break;

                case "2":
                    addTransaction("Expense");
                    break;

                case "3":
                    viewTransactions();
                    break;

                case "4":
                    viewBudgetSummary();
                    break;

                case "5":
                    searchByCategory();
                    break;

                case "6":
                    viewSpendingByCategory();
                    break;

                case "7":
                    deleteTransaction();
                    break;

                case "8":
                    saveTransactions();
                    break;

                case "9":
                    saveTransactions();
                    running = false;
                    System.out.println(
                            "Thank you for using Personal Budget Tracker!"
                    );
                    break;

                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }

        scanner.close();
    }

    public static void addTransaction(String type) {

        System.out.println("\n===== ADD " + type.toUpperCase() + " =====");

        System.out.print("Enter description: ");
        String description = scanner.nextLine();

        if (description.trim().isEmpty()) {
            System.out.println("Description cannot be empty.");
            return;
        }

        System.out.print("Enter category: ");
        String category = scanner.nextLine();

        if (category.trim().isEmpty()) {
            System.out.println("Category cannot be empty.");
            return;
        }

        double amount;

        try {
            System.out.print("Enter amount: $");
            amount = Double.parseDouble(scanner.nextLine());

            if (amount <= 0) {
                System.out.println("Amount must be greater than zero.");
                return;
            }

        } catch (NumberFormatException e) {
            System.out.println("Invalid amount. Please enter a number.");
            return;
        }

        Transaction transaction = new Transaction(
                description, category, amount, type
        );

        transactions.add(transaction);

        System.out.println(type + " added successfully!");
    }

    public static void viewTransactions() {

        System.out.println("\n===== TRANSACTION HISTORY =====");

        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }

        System.out.printf(
                "%-12s | %-10s | %-15s | %-12s | %s%n",
                "DATE", "TYPE", "CATEGORY", "AMOUNT", "DESCRIPTION"
        );

        System.out.println(
                "--------------------------------------------------------------------------"
        );

        for (Transaction transaction : transactions) {
            transaction.displayTransaction();
        }
    }

    public static void viewBudgetSummary() {

        double totalIncome = 0;
        double totalExpenses = 0;

        for (Transaction transaction : transactions) {

            if (transaction.getType().equalsIgnoreCase("Income")) {
                totalIncome += transaction.getAmount();
            } else if (transaction.getType().equalsIgnoreCase("Expense")) {
                totalExpenses += transaction.getAmount();
            }
        }

        double balance = totalIncome - totalExpenses;

        System.out.println("\n===== BUDGET SUMMARY =====");

        System.out.printf("Total Income:       $%.2f%n", totalIncome);
        System.out.printf("Total Expenses:     $%.2f%n", totalExpenses);

        System.out.println("-----------------------------");

        System.out.printf("Remaining Balance:  $%.2f%n", balance);
    }

    public static void searchByCategory() {

        System.out.println("\n===== SEARCH BY CATEGORY =====");

        System.out.print("Enter category to search: ");
        String searchCategory = scanner.nextLine();

        boolean found = false;

        for (Transaction transaction : transactions) {

            if (transaction.getCategory().equalsIgnoreCase(searchCategory)) {
                transaction.displayTransaction();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No transactions found in that category.");
        }
    }

    public static void viewSpendingByCategory() {

        System.out.println("\n===== SPENDING BY CATEGORY =====");

        Map<String, Double> categoryTotals = transactions.stream()
                .filter(transaction ->
                        transaction.getType().equalsIgnoreCase("Expense"))
                .collect(Collectors.groupingBy(
                        Transaction::getCategory,
                        TreeMap::new,
                        Collectors.summingDouble(Transaction::getAmount)
                ));

        if (categoryTotals.isEmpty()) {
            System.out.println("No expenses found.");
            return;
        }

        for (Map.Entry<String, Double> entry : categoryTotals.entrySet()) {

            System.out.printf(
                    "%-20s $%.2f%n",
                    entry.getKey(),
                    entry.getValue()
            );
        }
    }

    public static void deleteTransaction() {

        System.out.println("\n===== DELETE TRANSACTION =====");

        if (transactions.isEmpty()) {
            System.out.println("There are no transactions to delete.");
            return;
        }

        for (int i = 0; i < transactions.size(); i++) {

            System.out.print((i + 1) + ". ");
            transactions.get(i).displayTransaction();
        }

        System.out.print("\nEnter the transaction number to delete: ");

        try {
            int number = Integer.parseInt(scanner.nextLine());

            if (number < 1 || number > transactions.size()) {
                System.out.println("Invalid transaction number.");
                return;
            }

            Transaction removed = transactions.remove(number - 1);

            System.out.println(
                    "Deleted transaction: " + removed.getDescription()
            );

            saveTransactions();

        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }
    }

    public static void saveTransactions() {

        try (PrintWriter writer = new PrintWriter(
                new FileWriter("transactions.csv"))) {

            for (Transaction transaction : transactions) {

                writer.println(
                        transaction.getDate() + "," +
                                transaction.getType() + "," +
                                transaction.getCategory() + "," +
                                transaction.getAmount() + "," +
                                transaction.getDescription()
                );
            }

            System.out.println("Transactions saved successfully!");

        } catch (IOException e) {
            System.out.println("Error saving transactions: " + e.getMessage());
        }
    }

    public static void loadTransactions() {

        File file = new File("transactions.csv");

        if (!file.exists()) {
            System.out.println("No saved transactions found. Starting fresh.");
            return;
        }

        try (Scanner fileScanner = new Scanner(file)) {

            while (fileScanner.hasNextLine()) {

                String line = fileScanner.nextLine();
                String[] data = line.split(",", 5);

                if (data.length == 5) {

                    LocalDate date = LocalDate.parse(data[0]);
                    String type = data[1];
                    String category = data[2];
                    double amount = Double.parseDouble(data[3]);
                    String description = data[4];

                    Transaction transaction = new Transaction(
                            description, category, amount, type, date
                    );

                    transactions.add(transaction);
                }
            }

            System.out.println("Saved transactions loaded successfully!");

        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Error loading transactions: " + e.getMessage());
        }
    }
}
