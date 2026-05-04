package com.example.financialplanner.model;

import static android.content.Context.MODE_PRIVATE;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.AssetManager;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;

/**
 * The {@code AllTime} class represents the user's entire financial history.
 * Provides methods to track transactions, calculate totals, and save/load the financial data from
 * files.
 */
public class AllTime {
    private static final int MY_PERMISSIONS_WRITE_EXTERNAL_STORAGE = 1;
    // Class Variables
    private String userName;
    private HashMap<Integer, TransactionYear> years;
    private int currentYearIndex;
    private double startingBalance;
    private double targetBalance;

    /**
     * Constructs new {@code AllTime} object with the given userName, startingBalance, and
     * targetBalance.
     *
     * @param userName the username of the user.
     * @param startingBalance the user's initial balance.
     * @param targetBalance the user's goal balance.
     */
    public AllTime(String userName, double startingBalance, double targetBalance) {
        this.userName = userName;
        this.years = new HashMap<Integer, TransactionYear>();
        this.currentYearIndex = 0;
        this.startingBalance = startingBalance;
        this.targetBalance = targetBalance;
    }

    /**
     * Gets the username of the user.
     *
     * @return userName the username of the user.
     */
    public String getUsername() {
        return userName;
    }

    /**
     * Sets the username of the user.
     *
     * @return userName the username of the user.
     */
    public void setUserName(String userName) {
        this.userName = userName;
    }

    /**
     * Gets all years stored in this {@code AllTime} object.
     *
     * @return a map of year indices to {@code TransactionYear} objects.
     */
    public HashMap<Integer, TransactionYear> getYears() {
        return years;
    }

    /**
     * Sets all years stored in this {@code AllTime}.
     *
     * @param years a map of year indices to {@code TransactionYear} objects.
     */
    public void setYears(HashMap<Integer, TransactionYear> years) {
        this.years = years;
    }

    /**
     * Gets the {@code TransactionYear} object  for the specified year index.
     * If the year doesn't yet exist, it will be created and added.
     *
     * @param yearKey the index of the year.
     * @return the {@code TransactionYear} object for the given year.
     */
    public TransactionYear getYear(int yearKey) {
        TransactionYear year = years.get(yearKey);

        if(year == null) {
            TransactionYear newYear = new TransactionYear();
            addYear(yearKey, newYear);
            year = years.get(yearKey);
        }

        return year;
    }

    /**
     * Gets the {@code TransactionYear} for the current year.
     *
     * @return the current {@code TransactionYear}.
     */
    public TransactionYear getCurrentYear() {
//        System.out.println("Current Year Index: " + getCurrentYearIndex());
        return getYear(getCurrentYearIndex());
    }

    /**
     * Adds a new {@code TransactionYear} for a given year index.
     *
     * @param yearKey the year index
     * @param year the {@code TransactionYear} object to add.
     */
    public void addYear(int yearKey, TransactionYear year) {
        years.put(yearKey, year);
        updateCurrentYearIndex();
    }

    /**
     * Removes a {@code TransactionYear} for a given year index.
     *
     * @param yearKey the year index to remove.
     */
    public void removeYear(int yearKey) { // using index
        years.remove(yearKey);
        updateCurrentYearIndex();
    }

    /**
     * Gets the index of the current year.
     *
     * @return the index of the current year.
     */
    public int getCurrentYearIndex() {
        return currentYearIndex;
    }

    /**
     * Sets the index of the current year.
     *
     * @param currentYearIndex the index of the current year.
     */
    public void setCurrentYearIndex(int currentYearIndex) {
        this.currentYearIndex = currentYearIndex;
    }

    /**
     * Updates the index of the current year to the most recent year.
     */
    public void updateCurrentYearIndex() {
        int newestYear = -1;
        for(int yearKey : getYears().keySet()) {
            if(yearKey > newestYear) {
                newestYear = yearKey;
            }
        }

        setCurrentYearIndex(newestYear);    // Finishes on greatest index (latest year)
    }

    /**
     * Gets the index of the previous month.
     *
     * @return the index of the previous month.
     */
    public TransactionMonth getPreviousMonth(int yearIndex, int monthIndex) {
        int previousYearIndex = yearIndex;
        int previousMonthIndex = monthIndex - 1;

        if(previousMonthIndex < 0) {
            previousMonthIndex = 11;
            previousYearIndex--;
        }

        return getYear(previousYearIndex).getMonth(previousMonthIndex);
    }

    /**
     * Gets user's starting balance.
     *
     * @return starting balance.
     */
    public double getStartingBalance() {
        return startingBalance;
    }

    /**
     * Set user's starting balance.
     *
     * @param startingBalance The user's starting balance.
     */
    public void setStartingBalance(double startingBalance) {
        this.startingBalance = startingBalance;
    }

    /**
     * Get user's target balance.
     *
     * @return user's target balance.
     */
    public double getTargetBalance() {
        return targetBalance;
    }

    /**
     * Set user's target balance.
     *
     * @param targetBalance user's new target balance.
     */
    public void setTargetBalance(double targetBalance) {
        this.targetBalance = targetBalance;
    }

    //  FUNCTIONAL METHODS
    // Get Current AllTime
//    public static AllTime getCurrentAllTime(ArrayList<AllTime> allTimeList, User currentUser) {
//        for(AllTime allTime : allTimeList) {
//            if(allTime.getUsername().equals(currentUser.getUsername())) {
//                return allTime;
//            }
//        }
//        return null;
//    }

    /**
     * Get user's total income (initialized at $0.0).
     *
     * @return total income.
     */
    public double getTotalIncome() {
        double totalIncome = 0.0;

        // Loop through every income transaction in every year
        for(TransactionYear year : getYears().values()) {
            for(TransactionMonth month : year.getMonths()) {
                for(Transaction income : month.getIncomeList()) {
                    totalIncome += income.getAmount();
                }
            }
        }

        return totalIncome;
    }

    /**
     * Get user's total expenses (initialized at $0.0).
     *
     * @return total expenses.
     */
    public double getTotalExpense() {
        double totalExpense = 0.0;

        // Loop through every expense transaction in every year
        for(TransactionYear year : getYears().values()) {
            for(TransactionMonth month : year.getMonths()) {
                for(Transaction expense : month.getExpenseList()) {
                    totalExpense += expense.getAmount();
                }
            }
        }

        return totalExpense;
    }

    /**
     * Get user's disposable income, which is calculated as the starting balance minus expenses.
     *
     * @return displosable income.
     */
    public double getDisposableIncome() {
        double disposableIncome = 0.0;

        disposableIncome += getStartingBalance(); // Add to disposable income
        disposableIncome += getTotalIncome();

        disposableIncome -= getTotalExpense();  // Subtract from disposable income
        disposableIncome -= getTargetBalance();

        return disposableIncome;
    }

    /**
     * Get user's goal estimate based on disposable income and average income.
     * Subtracts rent from the goal.
     *
     * @return the estimated goal.
     */
    public double getGoalEstimate() {
        double goal = 0.0;
        double rent = 0.0;
        int currentMonthIndex = Calendar.getInstance().get(Calendar.MONTH);
        TransactionMonth previousMonth = getPreviousMonth(getCurrentYearIndex(), currentMonthIndex - 1);

        for(Transaction expense : previousMonth.getExpenseList()) { // For every expense transaction in the previous month
            if(expense.getRecurring()) {
                rent += expense.getAmount();    // Add expense to rent if it is recurring
            }
        }

        goal += getDisposableIncome();  // Add to goal
        goal += getAvgIncome();

        goal -= rent;   // Subtract from goal

        return goal;
    }

    /**
     * Gets the average income from the last 3 months.
     *
     * @return the average income.
     */
    public double getAvgIncome() {
        double totalIncome = 0.0;
        int numMonths = 3;
        int currentMonthIndex = Calendar.getInstance().get(Calendar.MONTH);
        TransactionMonth previousMonth;

        for(int i = 0; i < numMonths; i++) {    // Add previous months income to total income
            previousMonth = getPreviousMonth(getCurrentYearIndex(), currentMonthIndex - i);
            totalIncome += previousMonth.getTotalMonthlyIncome();
        }

        return totalIncome / numMonths;     // Avg income over 3 months
    }

    /**
     * Retrieves a user's AllTime data from a list using the username.
     *
     * @param allTimeList The list of AllTime objects.
     * @param username The username to search for.
     * @return the {@code AllTime} object associated with the username, or {@code null} if not found.
     */
    public static AllTime getUserAllTime(ArrayList<AllTime> allTimeList, String username) {
        for(AllTime allTime : allTimeList) {
            if(allTime.getUsername().equals(username)) {
                return allTime;
            }
        }

        return null;
    }

    /**
     * Retrieves the transaction data for the last three months, including the current month.
     * This method calculates the last three months by considering the current month
     * and handles transitions across years if necessary.
     *
     * @return An {@code ArrayList<TransactionMonth>} containing transaction data
     * for the last three months in chronological order.
     */
    public ArrayList<TransactionMonth> getLast3Months() {
        ArrayList<TransactionMonth> previousMonths = new ArrayList<TransactionMonth>();

        updateCurrentYearIndex();
        int yearIndex = getCurrentYearIndex();

        getYears().get(yearIndex).updateCurrentMonthIndex();
        int monthIndex = getYears().get(yearIndex).getCurrentMonthIndex();

        if(monthIndex > 1) {    // add last 3 months
            previousMonths.add(getCurrentYear().getMonth(monthIndex - 2));
            previousMonths.add(getCurrentYear().getMonth(monthIndex - 1));
            previousMonths.add(getCurrentYear().getCurrentMonth());
        } else {
            int startIndex = monthIndex + 12 - 2;   // start at previous year's months
            System.out.println(startIndex);
            for(int i = 0; i < 3; i++) {
                if(startIndex + i < 12) {   // add previous year's months
                    System.out.println("Last Year: " +(yearIndex - 1)+ ", Month: " +(startIndex + i));
                    previousMonths.add(getYear(yearIndex - 1).getMonth(startIndex + i));
                } else {    // add this year's months
                    System.out.println("Current Year: " +(yearIndex)+ ", Month: " +((startIndex + i) % 12));
                    previousMonths.add(getCurrentYear().getMonth((startIndex + i) % 12));
                }
            }
        }
        Collections.reverse(previousMonths);
        return previousMonths;
    }

    /**
     * Retrieves the transaction data for a specified number of previous months.
     * If {@code numMonths} is negative, all available months with data are retrieved.
     * Handles transitions across years and skips months without data if necessary.
     *
     * @param numMonths The number of previous months to retrieve. If negative,
     *                  all months with data are returned.
     * @return An {@code ArrayList<TransactionMonth>} containing transaction data
     *         for the specified number of previous months in chronological order.
     */
    public ArrayList<TransactionMonth> getPreviousMonths(int numMonths) {
        ArrayList<TransactionMonth> monthsWithData = new ArrayList<TransactionMonth>();
        ArrayList<Integer> yearKeys = new ArrayList<Integer>(getYears().keySet());
        Collections.sort(yearKeys);

        for(int yearKey : yearKeys) {
            TransactionYear year = getYear(yearKey);

            for(int monthIndex = 0; monthIndex < 12; monthIndex++) {
                TransactionMonth month = year.getMonth(monthIndex);

                if(month != null && !month.isEmpty()) {
                    monthsWithData.add(month);
                }
            }
        }

        if(numMonths < 0 || monthsWithData.size() <= numMonths) {
            return monthsWithData;
        }

        return new ArrayList<TransactionMonth>(
                monthsWithData.subList(monthsWithData.size() - numMonths, monthsWithData.size())
        );

    }

    //  FILE OPERATION METHODS
    // Read Input Stream
    /**
     * Reads data from an input stream and parses it into an {@code AllTime} list.
     *
     * @param reader the reader to read from the input stream.
     * @param fileName the name of the file being read.
     * @return an {@code ArrayList} of {@code AllTime} objects
     * @throws Exception if an error occurs during reading
     */
    public static ArrayList<AllTime> readInputStream(BufferedReader reader, String fileName) throws Exception {
        ArrayList<AllTime> allTimeList = new ArrayList<AllTime>();

        int numAllTimeTokens = 3;
        int numYearTokens = 1;
        int numMonthTokens = 1;
        int numTransactionTokens = 3;

        int listIndex = -1;

        String line;
        while ((line = reader.readLine()) != null) { // while there are still AllTime lines
            line = line.trim();
            String[] tokens = line.split(",");  // split values on commas
//            System.out.println("Line: \"" +line+ "\"");

            switch (tokens[0]) {
                case "allTime":
                    if (tokens.length - 1 == numAllTimeTokens) {
                        String userName = tokens[1].trim();
                        double startingBalance = Double.parseDouble(tokens[2].trim());
                        double targetBalance = Double.parseDouble(tokens[3].trim());
                        allTimeList.add(new AllTime(userName, startingBalance, targetBalance));
                        listIndex++;
                    } else {
                        System.out.println("ERROR: Invalid # of tokens for AllTime in: " + fileName + ", \n\"" + line + "\"");
                    }
                    break;

                case "year":
                    if (tokens.length - 1 == numYearTokens && allTimeList.get(listIndex) != null) {
                        TransactionYear newYear = new TransactionYear();
                        int yearKey = Integer.parseInt(tokens[1].trim());
                        allTimeList.get(listIndex).addYear(yearKey, newYear);

                    } else {    // ERROR
                        if (allTimeList.get(listIndex) == null) {
                            System.out.println("ERROR: AllTime is null before year read in: " + fileName + ", \n\t" + line + "\"");
                        } else {
                            System.out.println("ERROR: Invalid # of tokens for Year in: " + fileName + ", \n\"" + line + "\"");
                        }
                    }
                    break;

                case "month":
                    if (tokens.length - 1 == numMonthTokens && allTimeList.get(listIndex) != null) {
                        int monthIndex = Integer.parseInt(tokens[1].trim());
                        TransactionMonth newMonth = new TransactionMonth();
                        allTimeList.get(listIndex).getCurrentYear().setMonth(monthIndex, newMonth);

                    } else {
                        if (allTimeList.get(listIndex) == null) {
                            System.out.println("ERROR: AllTime is null before month read in: " + fileName + ", \n\t" + line + "\"");
                        } else {
                            System.out.println("ERROR: Invalid # of tokens for Month in: " + fileName + ", \n\"" + line + "\"");
                        }
                    }
                    break;

                case "incomeList":
                    if ((tokens.length - 1) % numTransactionTokens == 0 && allTimeList.get(listIndex) != null) {
//                        System.out.println("Starting incomeList token loop");
                        for (int i = 0; i < (tokens.length - 1) / numTransactionTokens; i++) {   // add each income
//                            System.out.println("Tokens 1, 2, & 3: " +tokens[(i*numTransactionTokens)+1]+ ", "
//                                    +tokens[(i*numTransactionTokens)+2]+ ", " + tokens[(i*numTransactionTokens)+3]);
                            String desc = tokens[(i * numTransactionTokens) + 1].trim();
                            double amount = Double.parseDouble(tokens[(i * numTransactionTokens) + 2].trim());
                            boolean recurring = Boolean.parseBoolean(tokens[(i * numTransactionTokens) + 3].trim());

//                            System.out.println("Desc: " +desc+ ", Amount: " +amount+ ", Recurring: " + recurring);  // debug

                            Transaction income = new Transaction(desc, amount, recurring);

                            allTimeList.get(listIndex).getCurrentYear().getCurrentMonth().addIncome(income);
                        }
                    } else {
                        if (allTimeList.get(listIndex) == null) {
                            System.out.println("ERROR: AllTime is null before incomeList read in: " + fileName + ", \n\t" + line + "\"");
                        } else {
                            System.out.println("ERROR: Invalid # of tokens for incomeList in: " + fileName + ", \n\"" + line + "\"");
                        }
                    }
                    break;

                case "expenseList":
                    if ((tokens.length - 1) % numTransactionTokens == 0 && allTimeList.get(listIndex) != null) {

                        for (int i = 0; i < (tokens.length - 1) / numTransactionTokens; i++) {   // add each expense
                            String desc = tokens[(i * numTransactionTokens) + 1].trim();
                            double amount = Double.parseDouble(tokens[(i * numTransactionTokens) + 2].trim());
                            boolean recurring = Boolean.parseBoolean(tokens[(i * numTransactionTokens) + 3].trim());

                            Transaction expense = new Transaction(desc, amount, recurring);
                            allTimeList.get(listIndex).getCurrentYear().getCurrentMonth().addExpense(expense);
                        }
                    } else {
                        if (allTimeList.get(listIndex) == null) {
                            System.out.println("ERROR: AllTime is null before expenseList read in: " + fileName + ", \n\t" + line + "\"");
                        } else {
                            System.out.println("ERROR: Invalid # of tokens for expenseList in: " + fileName + ", \n\"" + line + "\"");
                        }
                    }
                    break;

                default:
                    System.out.println("ERROR: Unrecognized csv starter in: " + fileName + ", \"" + tokens[0] + "\"");
                    break;
            }
        }

        reader.close();
        return allTimeList;
    }

    /**
     * Loads financial data from a CSV file located in assets folder.
     *
     * @param context the application context used to access assets.
     * @param fileName the name of the CSV file in the assets folder.
     * @return a list of {@code AllTime} objects containing the parsed data.
     */
    public static ArrayList<AllTime> loadFromAssets(Context context, String fileName) {

        ArrayList<AllTime> allTimeList = new ArrayList<AllTime>();

        try {
            // File reading objects
            Activity activity = (Activity) context;
            AssetManager assMan = activity.getAssets();
            InputStream assetStream = assMan.open(fileName);
            BufferedReader reader = new BufferedReader(new InputStreamReader(assetStream)); // reader using assets file

            allTimeList = AllTime.readInputStream(reader, fileName);

        } catch(Exception e) {
            e.printStackTrace();
        }
        return allTimeList;
    }

    /**
     * Loads financial data from a file stored in the app's internal storage.
     * The data is parsed into a list of {@code AllTime} objects.
     *
     * @param context the application context used to access assets.
     * @param fileName the name of the CSV file in the assets folder.
     * @return a list of {@code AllTime} objects containing the parsed data.
     * @throws IOException if an error occurs during reading or parsing the file.
     */
    public static ArrayList<AllTime> loadFromFile(Context context, String fileName) {
        ArrayList<AllTime> allTimeList = new ArrayList<AllTime>();

        System.out.println("Reading from file: " + fileName);

        try {
            // File reading objects
            Activity activity = (Activity) context;
            FileInputStream fileInputStream = activity.openFileInput(fileName);
            InputStreamReader inputStreamReader = new InputStreamReader(fileInputStream);
            BufferedReader reader = new BufferedReader(inputStreamReader);  // reader using an app-created file

            allTimeList = AllTime.readInputStream(reader, fileName);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return allTimeList;
    }

    /**
     * Loads financial data from a string containing CSV data.
     * The string is parsed into a list of {@code AllTime} objects.
     *
     * @param toCSV a string containing the parsed data.
     * @return a list of {@code AllTime} objects containing the parsed data.
     * @throws IOException if an error occurs during reading or parsing the CSV string.
     */
    public static ArrayList<AllTime> loadFromString(String toCSV) {

        ArrayList<AllTime> allTimeList = new ArrayList<AllTime>();

        try {
            // File reading objects
            InputStream inputStream = new ByteArrayInputStream(toCSV.getBytes());
            InputStreamReader inputStreamReader = new InputStreamReader(inputStream);
            BufferedReader reader = new BufferedReader(inputStreamReader); // reader using string inputStream

            allTimeList = AllTime.readInputStream(reader, "AllTimeList toCSV String");    // read into allTimeList using string inputStream

        } catch(Exception e) {
            e.printStackTrace();
        }
        return allTimeList;
    }

    /**
     * Writes the provided list of {@code AllTime} objects to a file in CSV format.
     * The CSV data is saved in an internal app file using the specified filename.
     *
     * @param context The context from which the method is called.
     * @param saveFileName The name of the file where the data will be saved.
     * @param allTimeList The list of {@code AllTime} objects to be written to the file.
     */
    public static void writeToFile(Context context, String saveFileName, ArrayList<AllTime> allTimeList) {

        System.out.println("Saving to: \"" + saveFileName + "\"...");

        try {
            Activity thisActivity = (Activity) context;

            FileOutputStream outputStream = null;
            outputStream = thisActivity.openFileOutput(saveFileName, MODE_PRIVATE);

            String line = "";

            for(AllTime allTime : allTimeList) {
                line += allTime.toCSV();
            }

            outputStream.write(line.getBytes()); // save csv line
            System.out.println("CSV File saved " + saveFileName);

            outputStream.close();
        } catch(IOException e) {
            e.printStackTrace();
        }

    }

    /**
     * Converts the {@code AllTime} object into a CSV string representation.
     * This string includes the user's financial data, including the starting balance,
     * target balance, and all years and months of transactions in the object.
     *
     * @return A CSV string representing the {@code AllTime} object and its data.
     */
    public String toCSV() {
        String output = "";

        output += "allTime," +getUsername()+ "," +getStartingBalance()+ "," + getTargetBalance() + "\n";

        for(int yearKey : getYears().keySet()) {
            output += "year," +yearKey+ "\n";
            output += getYear(yearKey).toCSV();
        }

        return output;
    }

    /**
     * Converts a list of {@code AllTime} objects into a CSV string.
     * This string concatenates the CSV representation of each {@code AllTime} object in the list.
     *
     * @param allTimeList The list of {@code AllTime} objects to be converted.
     * @return a CSV string representing all {@code AllTime} objects in the list.
     */
    public static String listToCSV(ArrayList<AllTime> allTimeList) {    // convert list of alltimes to a CSV file
        String output = "";
        for(AllTime allTime : allTimeList) {
            output += allTime.toCSV();
        }

        return output;
    }

    /**
     * Loads a list of {@code AllTime} objects from a CSV string passed as an extra in a
     * {@code Intent}.
     * The method looks for the CSV string in the provided intent under the specified key and then
     * parses.
     *
     * @param sourceIntent The {@code Intent} containing the CSV string as an extra.
     * @param allTimeCSVName The key used to retrieve the CSV string from the {@code Intent}.
     * @return a list of {@code AllTime} objects parsed from the CSV string, or null is CSV is not
     * found.
     */
    public static ArrayList<AllTime> loadList(Intent sourceIntent, String allTimeCSVName) {
        // Get CSV String from intent string extra
        if(sourceIntent.getStringExtra(allTimeCSVName) == null) {
            System.out.println(allTimeCSVName + " is null");
            return null;
        }
        String allTimeCSV = sourceIntent.getStringExtra(allTimeCSVName);
        allTimeCSV.trim();
        sourceIntent.removeExtra(allTimeCSVName);

        // load list using CSV string
        ArrayList<AllTime> allTimeList = AllTime.loadFromString(allTimeCSV);
        System.out.println("[Loaded AllTime from toCSV String]");
//        for(AllTime allTime : allTimeList) {
//            System.out.println(allTime);
//        }

        return allTimeList;
    }

    /**
     * Returns a string representation of the {@code AllTime} object.
     * Provides a detailed view of the user's financial data in human-readable format.
     * @return a string representation of the {@code AllTime} object.
     */
    public String toString() {
        String output = "\n";

        output += "[AllTime]: \n";
        output += " Username: " +getUsername()+ "\n";
        output += " Starting Balance: " +getStartingBalance()+ "\n";
        output += " Target Balance: " +getTargetBalance()+ "\n";

        for(int yearKey : getYears().keySet()) {
            output += "  Year: " +yearKey+ "\n";
            output += getYear(yearKey);
        }

        return output;
    }
}
