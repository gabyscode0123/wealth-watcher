package com.example.financialplanner.model;

import java.util.ArrayList;

/**
 * Represents a month of financial transactions, including separate lists for income and expenses.
 */
public class TransactionMonth {
    private ArrayList<Transaction> incomeList;
    private ArrayList<Transaction> expenseList;

    /**
     * Constructs empty TransactionMonth object with initialized income and expense lists.
     */
    public TransactionMonth() {
        this.incomeList = new ArrayList<>();
        this.expenseList = new ArrayList<>();
    }

    /**
     * Retrieves the list of income transactions for the month.
     *
     * @return an ArrayList of income transactions.
     */
    public ArrayList<Transaction> getIncomeList() {
        return incomeList;
    }
    public void setIncomeList(ArrayList<Transaction> incomeList) {
        this.incomeList.removeAll(this.incomeList);

        for(Transaction income : incomeList) {
            this.addIncome(income);
        }
    }

    /**
     * Retrieves the list of expense transactions for the month.
     *
     * @return an ArrayList of expense transactions.
     */
    public ArrayList<Transaction> getExpenseList() {
        return expenseList;
    }
    public void setExpenseList(ArrayList<Transaction> expenseList) {
        this.expenseList.removeAll(this.expenseList);

        for(Transaction expense : expenseList) {
            this.addExpense(expense);   // add 1 by 1 to verify valid transaction entries
        }
    }

    /**
     * Adds an income transaction after validating its description and amount.
     *
     * @param transaction the income transaction to be added.
     */
    public void addIncome(Transaction transaction) {
        if(transaction.getDescription().isEmpty() || transaction.getDescription().isBlank()) {
            System.out.println("ERROR: Skipped adding income transaction because its description is blank");   // blank description
            System.out.println("Income" + transaction);
        } else if (transaction.getAmount() == 0) {  // 0 amount
            System.out.println("ERROR: Skipped adding income transaction because its amount is 0");
            System.out.println("Income" + transaction);
        } else {
            if (transaction.getAmount() < 0) {  // amount is negative
                transaction.setAmount(Math.abs(transaction.getAmount()));
            }
            incomeList.add(transaction);
        }
    }

    /**
     * Adds an expense transaction after validating its description and amount.
     *
     * @param transaction the expense transaction to be added.
     */
    public void addExpense(Transaction transaction) {
        if(transaction.getDescription().isEmpty() || transaction.getDescription().isBlank()) {
            System.out.println("ERROR: Skipped adding expense transaction because its description is blank");   // blank description
            System.out.println("Expense " + transaction);
        } else if (transaction.getAmount() == 0) {  // 0 amount
            System.out.println("ERROR: Skipped adding expense transaction because its amount is 0");
            System.out.println("Expense " + transaction);
        } else {
            if (transaction.getAmount() < 0) {  // amount is negative
                transaction.setAmount(Math.abs(transaction.getAmount()));
            }
            expenseList.add(transaction);
        }
    }

    /**
     * Removes an income transaction from the list.
     *
     * @param transaction the income transaction to be removed.
     */
    public void removeIncome(Transaction transaction) {
        incomeList.remove(transaction);
    }

    /**
     * Removes an expense transaction from the list.
     *
     * @param transaction the expense transaction to be removed.
     */
    public void removeExpense(Transaction transaction) {
        expenseList.remove(transaction);
    }

    /**
     * Calculated the net balance for the months by subtracting total expenses from total income.
     *
     * @return the net balance for the month.
     */
    public double getNetBalance() {
        double incomeTotal = incomeList.stream().mapToDouble(Transaction::getAmount).sum();
        double expenseTotal = expenseList.stream().mapToDouble(Transaction::getAmount).sum();
        return incomeTotal - expenseTotal;
    }

    /**
     * Calculates total monthly income by summing all income expenses.
     * @return the total income for the month.
     */
    public double getTotalMonthlyIncome() {
        double totalMonthlyIncome = 0.0;
        for(Transaction income : getIncomeList()) { // loop through each income transaction
            totalMonthlyIncome += income.getAmount();
        }

        return totalMonthlyIncome;
    }

    /**
     * Checks if the transaction lists for the month are empty.
     * @return {@code true} if both income and expense lists are empty, otherwise {@code false}.
     */
    public boolean isEmpty() {
        return getIncomeList().isEmpty() && getExpenseList().isEmpty();
    }

    /**
     * Converts transaction details to CSV format, including income and expense lists.
     * @return t string representation of the transactions in CSV format.
     */
    public String toCSV() {
        String output = "";

        // Income List Line
        output += "incomeList";
        for(Transaction income : getIncomeList()) {
            output += income.toCSV();
        }
        output += "\n";

        // Expense List Line
        output += "expenseList";
        for(Transaction expense : getExpenseList()) {
            output += expense.toCSV();
        }
        output += "\n";

        // Both lines
        return output;
    }

    /**
     * Returns a string representation of the transactions for display, organized by income and
     * expense lists.
     *
     * @return A string containing the transaction details.
     */
    public String toString() {
        String output = "\n";

//      output += "Transaction Month\n";
        output += "\tIncome List (" +getIncomeList().size()+ "):\n";
        for(Transaction income : getIncomeList()) {
            output += "  " + income;
        }

        output += "\n\tExpense List (" +getExpenseList().size()+ "):\n";
        for(Transaction expense : getExpenseList()) {
            output += "  " + expense;
        }

        return output;
    }
}