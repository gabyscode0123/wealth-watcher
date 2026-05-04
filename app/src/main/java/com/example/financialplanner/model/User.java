package com.example.financialplanner.model;

import static android.content.Context.MODE_PRIVATE;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.AssetManager;

import com.example.financialplanner.MainActivity;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;

/**
 * Represents a user with login capabilities, including username, password, and login status.
 */
public class User {
    private String username;
    private String password;
    private boolean loggedIn;

    /**
     * Partial constructor.
     * Initializes the user with a username and password.
     * Defaults 'loggedIn' to 'false.'
     *
     * @param username the username of the user.
     * @param password the password of the user.
     */
    public User (String username, String password) {
        this.username = username;
        this.password = password;
        this.loggedIn = false;
    }

    /**
     * Full constructor.
     * Initializes the user with a username and password.
     *
     * @param username the username of the user.
     * @param password the password of the user.
     * @param loggedIn the login status of the user.
     */
    public User(String username, String password, boolean loggedIn) {
        this.username = username;
        this.password = password;
        this.loggedIn = loggedIn;
    }

    /**
     * Retrieves the username of the user.
     *
     * @return the username.
     */
    public String getUsername() {
        return username;
    }

    /**
     * Updates the username of the user.
     *
     * @param username the new username.
     * @return the new username.
     */
    public String setUsername(String username) {
        this.username = username;
        return username;
    }

    /**
     * Retrieves the password of the user.
     *
     * @return the password.
     */
    public String getPassword() {
        return password;
    }

    /**
     * Updates the password of the user.
     *
     * @param password the updated password.
     * @return the updated password.
     */
    public String setPassword(String password) {
        this.password = password;
        return password;
    }

    /**
     * Retrieves the login status of the user.
     *
     * @return {@code true} if the user is logged in, otherwise {@code false}.
     */
    public boolean getLoggedIn() {
        return loggedIn;
    }

    /**
     * Updates the login status of the user.
     *
     * @param loggedIn the new login status.
     */
    public void setLoggedIn(boolean loggedIn) {
        this.loggedIn = loggedIn;
    }

    /**
     * Retrieves the username of the currently logged-in user from a list.
     *
     * @param userList the list of users.
     * @return the username of the logged-in user, or {@code null} if no one is logged in.
     */
    public static String getWhoIsLoggedIn(ArrayList<User> userList) {
        for(User user : userList) {
            if(user.getLoggedIn()) {
                return user.getUsername();
            }
        }

        return null;
    }

    /**
     * Retrieves the currently logged in user from a list.
     *
     * @param userList the list of users.
     * @return the username of the logged-in user, or {@code null} if no one is logged in.
     */
    public static User getCurrentUser(ArrayList<User> userList) {
        for(User user : userList) {
            if(user.getLoggedIn()) {
                return user;
            }
        }
        return null;
    }

    /**
     * Reads a list of users from a buffered reader in CSV format.
     *
     * @param reader The buffered reader containing user data.
     * @param fileName The name of the file being read.
     * @return A list of users passed from the reader.
     * @throws Exception If an error occurs while reading.
     */
    public static ArrayList<User> readInputStream(BufferedReader reader, String fileName) throws Exception {
        ArrayList<User> userList = new ArrayList<User>();

        String line;
        int numUserTokens = 3;

        while((line = reader.readLine()) != null) { // While inputStream still has data
            line = line.trim();
            String[] tokens = line.split(",");

            if(tokens.length == numUserTokens) {    // If correct # of tokens
                String username = tokens[0].trim(); // Assign variables to tokens
                String password = tokens[1].trim();
                boolean loggedIn = Boolean.parseBoolean(tokens[2].trim());

                userList.add(new User(username, password, loggedIn));   // Add user to the list
            } else {    // error
                System.out.println("ERROR: Invalid # of tokens in user csv: \'" +fileName+ "\"");
                System.out.println(line);
            }
        }

        reader.close();
        return userList;
    }

    /**
     * Loads a list of users from an asset file.
     *
     * @param sourceContext the context to access the asset manager.
     * @param fileName the name of the asset file.
     * @return a list of users loaded from the file.
     */
    public static ArrayList<User> loadFromAssets(Context sourceContext, String fileName) {
        ArrayList<User> userList = new ArrayList<User>();

        try {
            // Create buffered reader from assetManager
            Activity sourceActivity = (Activity) sourceContext;
            AssetManager assMan = sourceActivity.getAssets();
            InputStreamReader inputStreamReader = new InputStreamReader(assMan.open(fileName));
            BufferedReader reader = new BufferedReader(inputStreamReader);

            userList = User.readInputStream(reader, fileName);
            // Read into userList using asset inputStream

        } catch(Exception e) {  // Read failed
            e.printStackTrace();
        }

        return userList;
    }

    /**
     * Loads a list of users from a file.
     *
     * @param sourceContext the context to access the asset manager.
     * @param fileName the name of the asset file.
     * @return a list of users loaded from the file.
     */
    public static ArrayList<User> loadFromFile(Context sourceContext, String fileName) {
        ArrayList<User> userList = new ArrayList<User>();

        try {
            // Create buffered reader from fileInputStream
            Activity sourceActivity = (Activity) sourceContext;
            FileInputStream fileInputStream = sourceActivity.openFileInput(fileName);
            InputStreamReader inputStreamReader = new InputStreamReader(fileInputStream);
            BufferedReader reader = new BufferedReader(inputStreamReader);

            userList = User.readInputStream(reader, fileName);
            // Read into userList using fileInputStream

        } catch(Exception e) {  // Read failed
            e.printStackTrace();
        }

        return userList;
    }

    /**
     * Loads a list of users from a CSV-formatted string.
     *
     * @param toCSV The CSV string containing the user data.
     * @return a list of users parsed from the CSV string.
     */
    public static ArrayList<User> loadFromString(String toCSV) {
        ArrayList<User> userList = new ArrayList<User>();

        try {
            // Create buffered reader from string inputStream
            InputStream inputStream = new ByteArrayInputStream(toCSV.getBytes());
            InputStreamReader inputStreamReader = new InputStreamReader(inputStream);
            BufferedReader reader = new BufferedReader(inputStreamReader);

            userList = User.readInputStream(reader, "User toCSV String");
            // Read into userList using string inputStream

        } catch(Exception e) {  // Read failed
            e.printStackTrace();
        }

        return userList;
    }

    /**
     * Writes a list of users to a file in CSV format.
     *
     * @param sourceContext the context of the activity calling the method.
     * @param fileName the name of the file to write to.
     * @param userList the list of users to save.
     */
    public static void writeToFile(MainActivity sourceContext, String fileName, ArrayList<User> userList) {
        try {
            // Open a file output stream in private mode
            Activity sourceActivity = (Activity) sourceContext;
            FileOutputStream outputStream = sourceActivity.openFileOutput(fileName, MODE_PRIVATE);

            // Convert the user list to CSV format
            String fileLines = "";
            for(User user : userList) {
                fileLines += user.toCSV();
            }

            // Write the CSV data to the file and close stream
            outputStream.write(fileLines.getBytes()); // save csv line
            System.out.println("User CSV File saved " + fileName);

            outputStream.close();

        } catch(Exception e) {
            e.printStackTrace(); // Handle and debug errors
        }
    }

    /**
     * Converts string to CSV.
     * @return a string representation of the user.
     */
    public String toCSV() {
        return getUsername() + "," +getPassword()+ "," +getLoggedIn()+ "\n";
    }

    /**
     * Converts the list of users unto a CSV string.
     *
     * @param userList the list of users.
     * @return a CSV-formatted string representation of the users.
     */
    public static String listToCSV(ArrayList<User> userList) {
        // Convert arraylist of users to csv format
        String output = "";
        for(User user : userList) {
            output += user.toCSV();
        }

        return output;
    }

    /**
     * Loads a list of users from an Intent's extra data (CSV format).
     *
     * @param sourceIntent the intent containing the CSv string as extra data.
     * @param userCSVName the key used to retrieve the CSV string from the Intent.
     * @return an ArrayList of User objects or null if input is invalid.
     */
    public static ArrayList<User> loadList(Intent sourceIntent, String userCSVName) {
//        String userCSV =
        if(sourceIntent.getStringExtra(userCSVName) == null) {
            System.out.println(userCSVName + " is NULL");
            return null;
        }

        String userCSV = sourceIntent.getStringExtra(userCSVName);   // get CSV string
        userCSV.trim();
        sourceIntent.removeExtra(userCSVName);

        ArrayList<User> userList = User.loadFromString(userCSV);    // create list

        System.out.println("[Loaded User from toCSV String]");  // print scanned list
        for(User user : userList) {
            System.out.println(user);
        }

        return userList;
    }

    /**
     * Converts the user into a formatted string for display.
     *
     * @return a string representation of the user.
     */
    public String toString() {
        String output = "";

        output += getUsername() + "\n";
        output += "  " +getPassword()+ ", Logged In: " +getLoggedIn()+ "\n";

        return output;
    }
}