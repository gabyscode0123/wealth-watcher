package com.example.financialplanner;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.financialplanner.model.User;

import java.util.ArrayList;

public class LoginActivity extends AppCompatActivity {

    private static final int INCOME_COLOR = Color.parseColor("#71AB23");
    private static final int EXPENSE_COLOR = Color.parseColor("#D55E0F");
    private static final int TEXT_COLOR = Color.WHITE;

    private static final String USER_CSV_KEY = "userCSV";

    private EditText usernameEditText;
    private EditText passwordEditText;
    private Button loginButton;
    private TextView registerLink;

    private ArrayList<User> userList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_login);

        applyEdgeToEdgePadding();
        loadUsers();
        setupViews();
        setupClickListeners();

        if (isUserLoggedIn()) {
            goToMainActivity();
        }
    }

    private void applyEdgeToEdgePadding() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void loadUsers() {
        ArrayList<User> loadedUsers = User.loadList(getIntent(), USER_CSV_KEY);

        if (loadedUsers != null) {
            userList = loadedUsers;
        }
    }

    private void setupViews() {
        usernameEditText = findViewById(R.id.usernameEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        loginButton = findViewById(R.id.loginButton);
        registerLink = findViewById(R.id.registerLink);

        loginButton.setBackgroundTintList(ColorStateList.valueOf(INCOME_COLOR));
        loginButton.setTextColor(TEXT_COLOR);
        registerLink.setTextColor(EXPENSE_COLOR);
    }

    private void setupClickListeners() {
        loginButton.setOnClickListener(view -> handleLogin());
        registerLink.setOnClickListener(view -> goToCreateLoginActivity());
    }

    private boolean isUserLoggedIn() {
        for (User user : userList) {
            if (user.getLoggedIn()) {
                return true;
            }
        }

        return false;
    }

    private void handleLogin() {
        String username = usernameEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        if (username.isEmpty() || password.isEmpty()) {
            showToast("Please enter both username and password");
            return;
        }

        if (userList.isEmpty()) {
            showToast("No users found. Please create an account.");
            return;
        }

        for (User user : userList) {
            if (username.equals(user.getUsername()) && password.equals(user.getPassword())) {
                user.setLoggedIn(true);
                goToMainActivity();
                return;
            }
        }

        showToast("Invalid username or password");
    }

    private void goToCreateLoginActivity() {
        Intent intent = new Intent(LoginActivity.this, CreateLoginActivity.class);
        intent.putExtra(USER_CSV_KEY, User.listToCSV(userList));
        startActivity(intent);
    }

    private void goToMainActivity() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.putExtra(USER_CSV_KEY, User.listToCSV(userList));
        startActivity(intent);
        finish();
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
