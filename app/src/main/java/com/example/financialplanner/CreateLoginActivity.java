package com.example.financialplanner;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.financialplanner.model.User;

import java.util.ArrayList;

public class CreateLoginActivity extends AppCompatActivity {

    private static final int INCOME_COLOR = Color.parseColor("#71AB23");
    private static final int TEXT_COLOR = Color.WHITE;

    private static final String USER_CSV_KEY = "userCSV";

    private EditText usernameEditText;
    private EditText passwordEditText;
    private EditText confirmPasswordEditText;
    private Button createAccountButton;

    private ArrayList<User> userList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_create_login);

        applyEdgeToEdgePadding();
        loadUsers();
        setupViews();
        setupClickListeners();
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
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText);
        createAccountButton = findViewById(R.id.createAccountButton);

        createAccountButton.setBackgroundTintList(ColorStateList.valueOf(INCOME_COLOR));
        createAccountButton.setTextColor(TEXT_COLOR);
    }

    private void setupClickListeners() {
        createAccountButton.setOnClickListener(view -> handleCreateAccount());
    }

    private void handleCreateAccount() {
        String username = usernameEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        String confirmPassword = confirmPasswordEditText.getText().toString().trim();

        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            showToast("All fields are required");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showToast("Passwords do not match");
            return;
        }

        if (usernameAlreadyExists(username)) {
            showToast("Account already exists");
            return;
        }

        userList.add(new User(username, password));

        showToast("Account created successfully");
        goToLoginActivity();
    }

    private boolean usernameAlreadyExists(String username) {
        for (User user : userList) {
            if (username.equals(user.getUsername())) {
                return true;
            }
        }

        return false;
    }

    private void goToLoginActivity() {
        Intent intent = new Intent(CreateLoginActivity.this, LoginActivity.class);
        intent.putExtra(USER_CSV_KEY, User.listToCSV(userList));

        startActivity(intent);
        finish();
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
