import java.io.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

public class ExpenseManager {

    public static class Expense {
        private final int id;
        private final String description;
        private final String category;
        private final double amount;
        private final LocalDate date;

        public Expense(int id, String description, String category, double amount, LocalDate date) {
            this.id = id;
            this.description = description;
            this.category = category;
            this.amount = amount;
            this.date = date;
        }

        public int getId() {
            return id;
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

        public LocalDate getDate() {
            return date;
        }

        @Override
        public String toString() {
            return id + " | " + description + " | " + category
                + " | Rs. " + amount + " | " + date;
        }
    }

    private final ArrayList<Expense> expenses = new ArrayList<>();
    private final String FILE_NAME = "expenses.txt";

    public ExpenseManager() {
        loadExpenses();
    }

    public int getNextId() {
        int maxId = 0;
        for (Expense e : expenses) {
            if (e.getId() > maxId) {
                maxId = e.getId();
            }
        }
        return maxId + 1;
    }

    // Add expense
    public void addExpense(Expense expense) {
        expenses.add(expense);
        saveExpenses();
        System.out.println("Expense added successfully!");
    }

    // Display all expenses
    public void displayExpenses() {
        if (expenses.isEmpty()) {
            System.out.println("No expenses recorded.");
            return;
        }

        for (Expense e : expenses) {
            System.out.println(e);
        }
    }

    // Search expenses by category
    public void searchByCategory(String category) {
        boolean found = false;

        for (Expense e : expenses) {
            if (e.getCategory().equalsIgnoreCase(category)) {
                System.out.println(e);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No expenses found in this category.");
        }
    }

    // Calculate monthly spending
    public void monthlySpending(YearMonth month) {
        double total = 0;

        for (Expense e : expenses) {
            if (YearMonth.from(e.getDate()).equals(month)) {
                total += e.getAmount();
            }
        }

        System.out.println("Total spending for " + month + ": Rs. " + total);
    }

    // Category-wise spending
    public void categoryWiseSpending() {
        Map<String, Double> totals = new TreeMap<>();

        for (Expense e : expenses) {
            totals.merge(
                e.getCategory(),
                e.getAmount(),
                Double::sum
            );
        }

        if (totals.isEmpty()) {
            System.out.println("No expenses recorded.");
            return;
        }

        System.out.println("\nCategory-wise Spending:");

        for (Map.Entry<String, Double> entry : totals.entrySet()) {
            System.out.printf("%s : Rs. %.2f%n",
                entry.getKey(), entry.getValue());
        }
    }

    // Delete expense using ID
    public void deleteExpense(int id) {
        boolean removed = expenses.removeIf(e -> e.getId() == id);

        if (removed) {
            saveExpenses();
            System.out.println("Expense deleted successfully!");
        } else {
            System.out.println("Expense ID not found.");
        }
    }

    // Save expenses to file
    private void saveExpenses() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {

            for (Expense e : expenses) {
                writer.println(
                    e.getId() + "|" +
                    e.getDescription() + "|" +
                    e.getCategory() + "|" +
                    e.getAmount() + "|" +
                    e.getDate()
                );
            }

        } catch (IOException ex) {
            System.out.println("Error saving expenses: " + ex.getMessage());
        }
    }

    // Load expenses from file
    private void loadExpenses() {
        File file = new File(FILE_NAME);

        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = reader.readLine()) != null) {
                String[] data = line.split("\\|", -1);

                if (data.length == 5) {
                    try {
                        Expense expense = new Expense(
                            Integer.parseInt(data[0]),
                            data[1],
                            data[2],
                            Double.parseDouble(data[3]),
                            LocalDate.parse(data[4])
                        );

                        expenses.add(expense);

                    } catch (RuntimeException ex) {
                        System.out.println("Skipping invalid expense record.");
                    }
                }
            }

        } catch (IOException ex) {
            System.out.println("Error loading expenses: " + ex.getMessage());
        }
    }
}
