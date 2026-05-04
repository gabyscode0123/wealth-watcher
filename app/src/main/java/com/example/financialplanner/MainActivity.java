package com.example.financialplanner;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.financialplanner.model.AllTime;
import com.example.financialplanner.model.User;

import java.io.FileInputStream;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private static final int INCOME_EXPENSES_BUTTON_COLOR = Color.parseColor("#0479CC");
    private static final int ANALYSIS_BUTTON_COLOR = Color.parseColor("#71AB23");
    private static final int LOGOUT_BUTTON_COLOR = Color.parseColor("#D55E0F");
    private static final int TEXT_COLOR = Color.WHITE;

    private static final String ALL_TIME_ASSETS_FILE = "all_time.csv";
    private static final String ALL_TIME_LOCAL_FILE = "newAllTime.csv";
    private static final String ALL_TIME_CSV_KEY = "allTimeCSV";

    private static final String USER_ASSETS_FILE = "user.csv";
    private static final String USER_LOCAL_FILE = "userNew.csv";
    private static final String USER_CSV_KEY = "userCSV";

    private ArrayList<AllTime> allTimeList = new ArrayList<>();
    private ArrayList<User> userList = new ArrayList<>();

    private String allTimeCSV = "";
    private String userCSV = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_main);

        applyEdgeToEdgePadding();

        loadAllTimeList();
        loadUserList();

        if (!isUserLoggedIn()) {
            goToLogin();
            return;
        }

        setupButtons();
    }

    private void applyEdgeToEdgePadding() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void setupButtons() {
        Button incomeExpensesButton = findViewById(R.id.IncomeExpensesBtn);
        Button analysisButton = findViewById(R.id.AnalysisBtn);
        Button logoutButton = findViewById(R.id.LogOutBtn);

        styleButton(incomeExpensesButton, INCOME_EXPENSES_BUTTON_COLOR);
        styleButton(analysisButton, ANALYSIS_BUTTON_COLOR);
        styleButton(logoutButton, LOGOUT_BUTTON_COLOR);

        incomeExpensesButton.setOnClickListener(view -> openIncomeExpenseActivity());
        analysisButton.setOnClickListener(view -> openAnalysisActivity());
        logoutButton.setOnClickListener(view -> logOut());
    }

    private void styleButton(Button button, int backgroundColor) {
        button.setBackgroundTintList(ColorStateList.valueOf(backgroundColor));
        button.setTextColor(TEXT_COLOR);
    }

    private boolean isUserLoggedIn() {
        for (User user : userList) {
            if (user.getLoggedIn()) {
                return true;
            }
        }

        return false;
    }

    private void openIncomeExpenseActivity() {
        saveCurrentData();

        Intent intent = new Intent(MainActivity.this, IncomeExpenseActivity.class);
        intent.putExtra(ALL_TIME_CSV_KEY, allTimeCSV);
        intent.putExtra(USER_CSV_KEY, userCSV);

        startActivity(intent);
    }

    private void openAnalysisActivity() {
        saveCurrentData();

        Intent intent = new Intent(MainActivity.this, AnalysisActivity.class);
        intent.putExtra(ALL_TIME_CSV_KEY, allTimeCSV);
        intent.putExtra(USER_CSV_KEY, userCSV);

        startActivity(intent);
    }

    private void logOut() {
        for (User user : userList) {
            user.setLoggedIn(false);
        }

        saveCurrentData();
        goToLogin();
    }

    private void goToLogin() {
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        intent.putExtra(USER_CSV_KEY, userCSV);

        startActivity(intent);
    }

    private void saveCurrentData() {
        allTimeCSV = AllTime.listToCSV(allTimeList);
        userCSV = User.listToCSV(userList);

        AllTime.writeToFile(this, ALL_TIME_LOCAL_FILE, allTimeList);
        User.writeToFile(this, USER_LOCAL_FILE, userList);
    }

    private void loadAllTimeList() {
        if (getIntent().getStringExtra(ALL_TIME_CSV_KEY) != null) {
            allTimeCSV = getIntent().getStringExtra(ALL_TIME_CSV_KEY).trim();
            allTimeList = AllTime.loadFromString(allTimeCSV);
        } else if (localFileExists(ALL_TIME_LOCAL_FILE)) {
            allTimeList = AllTime.loadFromFile(this, ALL_TIME_LOCAL_FILE);
        } else {
            allTimeList = AllTime.loadFromAssets(this, ALL_TIME_ASSETS_FILE);
        }

        if (allTimeList == null) {
            allTimeList = new ArrayList<>();
        }

        allTimeCSV = AllTime.listToCSV(allTimeList);
    }

    private void loadUserList() {
        if (getIntent().getStringExtra(USER_CSV_KEY) != null) {
            userCSV = getIntent().getStringExtra(USER_CSV_KEY).trim();
            userList = User.loadFromString(userCSV);
        } else if (localFileExists(USER_LOCAL_FILE)) {
            userList = User.loadFromFile(this, USER_LOCAL_FILE);
        } else {
            userList = User.loadFromAssets(this, USER_ASSETS_FILE);
        }

        if (userList == null) {
            userList = new ArrayList<>();
        }

        userCSV = User.listToCSV(userList);
    }

    private boolean localFileExists(String fileName) {
        try {
            FileInputStream fileInputStream = openFileInput(fileName);
            fileInputStream.close();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
