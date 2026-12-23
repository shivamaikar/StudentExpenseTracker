import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        ExpenseManager manager = new ExpenseManager();

        int nextId = manager.getNextId();

        System.out.println("================================");
        System.out.println("     PERSONAL EXPENSE TRACKER");
        System.out.println("================================");

        while (true) {

            System.out.println("\n1. Add Expense");
            System.out.println("2. View All Expenses");
            System.out.println("3. Search by Category");
            System.out.println("4. Monthly Spending");
            System.out.println("5. Category-wise Spending");
            System.out.println("6. Delete Expense");
            System.out.println("7. Exit");

            System.out.print("\nEnter your choice: ");

            try {
                int choice = Integer.parseInt(sc.nextLine().trim());

                switch (choice) {

                    case 1 -> {
                        System.out.print("Enter description: ");
                        String description = sc.nextLine().trim();

                        System.out.print("Enter category: ");
                        String category = sc.nextLine().trim();

                        System.out.print("Enter amount: ");
                        double amount = Double.parseDouble(sc.nextLine().trim());

                        if (description.isEmpty() || category.isEmpty()
                                || description.contains("|")
                                || category.contains("|")
                                || !Double.isFinite(amount) || amount <= 0) {
                            System.out.println("Invalid expense details.");
                            break;
                        }

                        Expense expense = new Expense(
                            nextId,
                            description,
                            category,
                            amount,
                            LocalDate.now()
                        );

                        if (manager.addExpense(expense)) {
                            nextId++;
                        }
                    }

                    case 2 -> {
                        System.out.println("\n--- ALL EXPENSES ---");
                        manager.displayExpenses();
                    }

                    case 3 -> {
                        System.out.print("Enter category to search: ");
                        String search = sc.nextLine().trim();

                        manager.searchByCategory(search);
                    }

                    case 4 -> {
                        System.out.print("Enter month (YYYY-MM): ");
                        YearMonth month = YearMonth.parse(sc.nextLine().trim());

                        manager.monthlySpending(month);
                    }

                    case 5 -> manager.categoryWiseSpending();

                    case 6 -> {
                        System.out.print("Enter Expense ID to delete: ");
                        int id = Integer.parseInt(sc.nextLine().trim());

                        manager.deleteExpense(id);
                    }

                    case 7 -> {
                        System.out.println("Thank you for using Expense Tracker!");
                        sc.close();
                        return;
                    }

                    default -> System.out.println("Invalid choice. Try again.");
                }

            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid number.");
            } catch (DateTimeParseException ex) {
                System.out.println("Invalid date. Use YYYY-MM format.");
            }
        }
    }

    static class Expense {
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

        public int getId() { return id; }
        public String getDescription() { return description; }
        public String getCategory() { return category; }
        public double getAmount() { return amount; }
        public LocalDate getDate() { return date; }

        @Override
        public String toString() {
            return String.format(
                "ID: %d | Description: %s | Category: %s | Amount: Rs. %.2f | Date: %s",
                id, description, category, amount, date
            );
        }
    }

    static class ExpenseManager {
        private final List<Expense> expenses = new ArrayList<>();

        public int getNextId() {
            int max = 0;
            for (Expense e : expenses) {
                if (e.getId() > max) {
                    max = e.getId();
                }
            }
            return max + 1;
        }

        public boolean addExpense(Expense expense) {
            return expenses.add(expense);
        }

        public void displayExpenses() {
            if (expenses.isEmpty()) {
                System.out.println("No expenses found.");
                return;
            }
            for (Expense e : expenses) {
                System.out.println(e);
            }
        }

        public void searchByCategory(String category) {
            boolean found = false;
            for (Expense e : expenses) {
                if (e.getCategory().equalsIgnoreCase(category)) {
                    System.out.println(e);
                    found = true;
                }
            }
            if (!found) {
                System.out.println("No expenses in category: " + category);
            }
        }

        public void monthlySpending(YearMonth month) {
            double total = 0;
            for (Expense e : expenses) {
                if (YearMonth.from(e.getDate()).equals(month)) {
                    total += e.getAmount();
                }
            }
            System.out.printf("Total for %s: Rs. %.2f%n", month, total);
        }

        public void categoryWiseSpending() {
            Map<String, Double> totals = new HashMap<>();
            for (Expense e : expenses) {
                totals.merge(e.getCategory(), e.getAmount(), Double::sum);
            }
            if (totals.isEmpty()) {
                System.out.println("No expenses recorded.");
                return;
            }
            totals.forEach((cat, sum) -> System.out.printf("%s: Rs. %.2f%n", cat, sum));
        }

        public void deleteExpense(int id) {
            boolean removed = expenses.removeIf(e -> e.getId() == id);
            System.out.println(removed ? "Expense deleted." : "Expense ID not found.");
        }
    }
}
