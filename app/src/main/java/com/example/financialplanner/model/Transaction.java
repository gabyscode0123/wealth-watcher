package com.example.financialplanner.model;

/**
 * Represents a financial transaction with description, amount, and whether or not it is recurring.
 */
public class Transaction {
    private String description;
    private double amount;
    private boolean recurring;

    /**
     * Constructs a new Transaction.
     *
     * @param description concise description of the transaction.
     * @param amount the amount associated with the transaction.
     * @param recurring indicates whether or not the transaction is recurring.
     */
    public Transaction(String description, double amount, boolean recurring ) {
        this.description = description;
        this.amount = amount;
        this.recurring = recurring;
    }

    /**
     * Retrieves the description of the transaction.
     *
     * @return the description of the transaction.
     */
    public String getDescription(){
        return description;
    }

    /**
     * Sets the description of the transaction.
     *
     * @param description the description of the transaction.
     */
    public void setDescription(String description){
        this.description = description;
    }

    /**
     * Retrieves the amount associated with the transaction.
     *
     * @return amount associated with the transaction.
     */
    public double getAmount(){
        return amount;
    }

    /**
     * Sets the amount associated with the transaction.
     *
     * @param amount the amount associated with the transaction.
     */
    public void setAmount(double amount){
        this.amount = amount;
    }

    /**
     * Checks if the amount is recurring.
     *
     * @return {@code true} if the transaction is recurring, otherwise {@code false}.
     */
    public boolean getRecurring() {
        return recurring;
    }

    /**
     * Sets whether the amount is recurring.
     *
     * @param recurring variable that determine whether transaction is recurring or not.
     */
    public void setRecurring(boolean recurring){
        this.recurring = recurring;
    }

    /**
     * Converts transaction details to CSV format.
     *
     * @return a string representation of the transaction in CSV format.
     */
    public String toCSV() {
        String output = "";

        output += "," +getDescription()+ "," +getAmount()+ "," + getRecurring();

        return output;
    }

    /**
     * Returns a string representation of the transaction, formatted for display.
     *
     * @return a string containing the transaction details.
     */
    public String toString() {
        String output = "\t\t";

        output += "Transaction: ";
        output += getDescription() + ", ";
        output += getAmount() + ", ";
        output += getRecurring() + "\n";

        return output;
    }
}
