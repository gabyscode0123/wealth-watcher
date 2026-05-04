package com.example.financialplanner.model;

/**
 * Represents a year of financial transactions, consisting of 12 months.
 * Each month is stored as a {@link TransactionMonth} object.
 */
public class TransactionYear {
    private TransactionMonth[] months;
    private int currentMonthIndex;

    /**
     * Constructs a new {@code TransactionYear} object.
     * Initializes an array of 12 {@link TransactionMonth} objects.
     * The {@code currentMonthIndex} is set to 0 by default.
     */
    public TransactionYear() {
        this.months = new TransactionMonth[12];
        for (int i = 0; i < 12; i++) {
            months[i] = new TransactionMonth();
        }
        currentMonthIndex = 0;
    }

    /**
     * @return An array of {@link TransactionMonth} objects representing the months of the year.
     */
    public TransactionMonth[] getMonths() {
        return months;
    }

    /**
     * Sets a specific month in the year to the given {@link TransactionMonth} object.
     * Updates the {@code currentMonthIndex} to the specified index.
     *
     * @param monthIndex the index of the month to set (valid range: 0-11).
     * @param month the {@link TransactionMonth} object to set at the specified index.
     * @throws IllegalArgumentException if {@code monthIndex} is out of range.
     */
    public void setMonth(int monthIndex, TransactionMonth month) {
        if (monthIndex >= 0 && monthIndex < 12) {
            months[monthIndex] = month;
            setCurrentMonthIndex(monthIndex);
        } else {
            System.out.println("ERROR: Month index is out of range: " + monthIndex);
        }
//      updateCurrentMonthIndex();
    }

    /**
     * Retrieves specific month in the year by index.
     *
     * @param monthIndex the index of the month to retrieve (valid range: 0-11).
     * @return the {@link TransactionMonth} object at the specified index, or {@code null} if the
     * index is invalid.
     */
    public TransactionMonth getMonth(int monthIndex) {
        if (monthIndex >= 0 && monthIndex < 12) {
            return months[monthIndex];
        }
        return null;
    }

    /**
     * Retrieves the current month based on {@code currentMonthIndex}.
     *
     * @return the {@link TransactionMonth} object corresponding to the current month.
     */
    public TransactionMonth getCurrentMonth() {
//      System.out.println("Current Month Index: " + getCurrentMonthIndex());
        return getMonth(getCurrentMonthIndex());
    }

    /**
     * Retrieves the index of the current month.
     *
     * @return the current month index (valid range: 0-11).
     */
    public int getCurrentMonthIndex() {
        return currentMonthIndex;
    }

    /**
     * Sets the current month index.
     * @param currentMonthIndex the new current month index (valid range: 0-11).
     */
    public void setCurrentMonthIndex(int currentMonthIndex) {
        this.currentMonthIndex = currentMonthIndex;
    }

    /**
     * Updates the {@code currentMonthIndex} to the first non-empty month in the year.
     * A month is considered non-empty if {@link TransactionMonth#isEmpty()} returns {@code false}.
     * Prints the updated index to the console.
     */
    public void updateCurrentMonthIndex() {
        TransactionMonth[] arrMonths = getMonths();
        for(int i = 0; i < arrMonths.length; i++) {
            if(!arrMonths[i].isEmpty()) {
                setCurrentMonthIndex(i);
            }
        }
        System.out.println("Updated Current Month Index to: " + getCurrentMonthIndex());
    }

    /**
     * Converts the {@code TransactionYear} object to a CSV string.
     * Only non-empty months are included in the output.
     * @return a CSV string representing the year's transactions.
     */
    public String toCSV() {
        String output = "";
        TransactionMonth[] allMonths = getMonths();

        for(int i = 0; i < allMonths.length; i++) {
            if(!allMonths[i].isEmpty()) {
                output += "month," +i+ "\n";
                output += allMonths[i].toCSV();
            }
        }

        return output;
    }

    /**
     * Returns a string representation of the {@code TransactionYear} object.
     * Includes the {@code currentMonthIndex} and details of all non-empty months.
     * @return a string representation of the year's transactions.
     */
    public String toString() {
        String output = "\n";

//      output += "Transaction Year\n";
        output += "    Current Month Index: " +currentMonthIndex+ "\n";

        for(int i = 0; i < 12; i++) {
            if(!getMonth(i).isEmpty()) {
                output += "   Month: " +i+ "\n";
                output += getMonth(i);
            }
        }

        return output;
    }
}