package com.example.financialplanner;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.financialplanner.model.AllTime;
import com.example.financialplanner.model.Transaction;
import com.example.financialplanner.model.TransactionMonth;
import com.example.financialplanner.model.User;
import com.google.android.material.textfield.TextInputEditText;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;

public class IncomeExpenseActivity extends AppCompatActivity {

    private static final int INCOME_COLOR = Color.parseColor("#71AB23");
    private static final int EXPENSE_COLOR = Color.parseColor("#D55E0F");
    private static final int TEXT_COLOR = Color.WHITE;
    private static final int INPUT_TEXT_COLOR = Color.parseColor("#0479CC");
    private static final int INPUT_HINT_COLOR = Color.parseColor("#50B6EA");

    private static final String ALL_TIME_CSV_KEY = "allTimeCSV";
    private static final String USER_CSV_KEY = "userCSV";

    private ArrayList<AllTime> allTimeList = new ArrayList<>();
    private ArrayList<User> userList = new ArrayList<>();

    private TableLayout incomeTableLayout;
    private TableLayout expenseTableLayout;

    private EditText startingIncomeEditText;
    private EditText goalEditText;

    private int selectedYearIndex;
    private int selectedMonthIndex;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_income_expense);

        applyEdgeToEdgePadding();
        loadData();
        setupViews();
        setupSpinners();
        updateTransactionTables();
    }

    private void applyEdgeToEdgePadding() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void loadData() {
        ArrayList<AllTime> loadedAllTime = AllTime.loadList(getIntent(), ALL_TIME_CSV_KEY);
        ArrayList<User> loadedUsers = User.loadList(getIntent(), USER_CSV_KEY);

        if (loadedAllTime != null) {
            allTimeList = loadedAllTime;
        }

        if (loadedUsers != null) {
            userList = loadedUsers;
        }

        AllTime userAllTime = getUserAllTime();

        if (!userAllTime.getYears().isEmpty()) {
            userAllTime.updateCurrentYearIndex();
            selectedYearIndex = userAllTime.getCurrentYearIndex();
            userAllTime.getCurrentYear().updateCurrentMonthIndex();
            selectedMonthIndex = userAllTime.getCurrentYear().getCurrentMonthIndex();
        } else {
            selectedYearIndex = Calendar.getInstance().get(Calendar.YEAR);
            selectedMonthIndex = Calendar.getInstance().get(Calendar.MONTH);
        }
    }

    private void setupViews() {
        Spinner monthSpinner = findViewById(R.id.month_dropdown);
        Spinner yearSpinner = findViewById(R.id.year_dropdown);
        Button saveButton = findViewById(R.id.save_btn);
        Button addIncomeButton = findViewById(R.id.addIncomeButton);
        Button addExpenseButton = findViewById(R.id.addExpenseButton);

        startingIncomeEditText = findViewById(R.id.startingIncome_editText);
        goalEditText = findViewById(R.id.goal_editText);

        incomeTableLayout = findViewById(R.id.income_tableLayout);
        expenseTableLayout = findViewById(R.id.expense_tableLayout);

        styleButton(saveButton, INCOME_COLOR);
        styleButton(addIncomeButton, INCOME_COLOR);
        styleButton(addExpenseButton, EXPENSE_COLOR);

        saveButton.setOnClickListener(view -> saveAndReturnToMain());
        addIncomeButton.setOnClickListener(view -> addTransactionRow(incomeTableLayout));
        addExpenseButton.setOnClickListener(view -> addTransactionRow(expenseTableLayout));
    }

    private void styleButton(Button button, int backgroundColor) {
        button.setBackgroundTintList(ColorStateList.valueOf(backgroundColor));
        button.setTextColor(TEXT_COLOR);
    }

    private void setupSpinners() {
        Spinner monthSpinner = findViewById(R.id.month_dropdown);
        Spinner yearSpinner = findViewById(R.id.year_dropdown);

        setupMonthSpinner(monthSpinner);
        setupYearSpinner(yearSpinner);
    }

    private void setupMonthSpinner(Spinner monthSpinner) {
        ArrayList<String> months = new ArrayList<>();

        months.add("JAN");
        months.add("FEB");
        months.add("MAR");
        months.add("APR");
        months.add("MAY");
        months.add("JUN");
        months.add("JUL");
        months.add("AUG");
        months.add("SEP");
        months.add("OCT");
        months.add("NOV");
        months.add("DEC");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                months
        );

        monthSpinner.setAdapter(adapter);
        monthSpinner.setSelection(selectedMonthIndex);

        monthSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                if (position == selectedMonthIndex) {
                    return;
                }

                saveAllTime();
                selectedMonthIndex = position;
                updateTransactionTables();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void setupYearSpinner(Spinner yearSpinner) {
        ArrayList<String> years = new ArrayList<>();
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);

        for (int i = 0; i <= 10; i++) {
            years.add(String.valueOf(currentYear - i));
        }

        if (!years.contains(String.valueOf(selectedYearIndex))) {
            years.add(String.valueOf(selectedYearIndex));
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                years
        );

        yearSpinner.setAdapter(adapter);

        int selectedYearPosition = years.indexOf(String.valueOf(selectedYearIndex));

        if (selectedYearPosition >= 0) {
            yearSpinner.setSelection(selectedYearPosition);
        }

        yearSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                int newYear = Integer.parseInt(parent.getItemAtPosition(position).toString());

                if (newYear == selectedYearIndex) {
                    return;
                }

                saveAllTime();
                selectedYearIndex = newYear;
                updateTransactionTables();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void saveAndReturnToMain() {
        saveAllTime();

        Intent intent = new Intent(IncomeExpenseActivity.this, MainActivity.class);
        intent.putExtra(ALL_TIME_CSV_KEY, AllTime.listToCSV(allTimeList));
        intent.putExtra(USER_CSV_KEY, User.listToCSV(userList));

        startActivity(intent);
        finish();
    }

    private int getUserAllTimeIndex() {
        User loggedInUser = getLoggedInUser();

        if (loggedInUser == null) {
            return -1;
        }

        for (int i = 0; i < allTimeList.size(); i++) {
            if (loggedInUser.getUsername().equals(allTimeList.get(i).getUsername())) {
                return i;
            }
        }

        return -1;
    }

    private AllTime getUserAllTime() {
        int index = getUserAllTimeIndex();

        if (index >= 0) {
            return allTimeList.get(index);
        }

        User loggedInUser = getLoggedInUser();

        if (loggedInUser == null) {
            return null;
        }

        AllTime newAllTime = new AllTime(loggedInUser.getUsername(), 0, 0);
        allTimeList.add(newAllTime);

        return newAllTime;
    }

    private User getLoggedInUser() {
        for (User user : userList) {
            if (user.getLoggedIn()) {
                return user;
            }
        }

        return null;
    }

    private TransactionMonth getSelectedMonth() {
        AllTime userAllTime = getUserAllTime();

        if (userAllTime == null) {
            return null;
        }

        return userAllTime.getYear(selectedYearIndex).getMonth(selectedMonthIndex);
    }

    private void updateTransactionTables() {
        TransactionMonth selectedMonth = getSelectedMonth();

        if (selectedMonth == null) {
            return;
        }

        clearTable(incomeTableLayout);
        clearTable(expenseTableLayout);

        fillTransactionTable(incomeTableLayout, selectedMonth.getIncomeList());
        fillTransactionTable(expenseTableLayout, selectedMonth.getExpenseList());

        startingIncomeEditText.setText(formatAmount(getUserAllTime().getStartingBalance()));
        goalEditText.setText(formatAmount(getUserAllTime().getTargetBalance()));
    }

    private void clearTable(TableLayout tableLayout) {
        for (int i = tableLayout.getChildCount() - 1; i > 0; i--) {
            tableLayout.removeViewAt(i);
        }

        TableRow firstRow = (TableRow) tableLayout.getChildAt(0);
        clearRow(firstRow);
    }

    private void clearRow(TableRow row) {
        getDescriptionInput(row).setText("");
        getAmountInput(row).setText("");
    }

    private void fillTransactionTable(TableLayout tableLayout, ArrayList<Transaction> transactions) {
        TableRow firstRow = (TableRow) tableLayout.getChildAt(0);

        if (transactions.isEmpty()) {
            return;
        }

        for (int i = 0; i < transactions.size(); i++) {
            TableRow row;

            if (i == 0) {
                row = firstRow;
            } else {
                row = createBlankRow(firstRow);
                tableLayout.addView(row);
            }

            Transaction transaction = transactions.get(i);
            getDescriptionInput(row).setText(transaction.getDescription());
            getAmountInput(row).setText(formatAmount(transaction.getAmount()));
        }
    }

    private void addTransactionRow(TableLayout tableLayout) {
        TableRow firstRow = (TableRow) tableLayout.getChildAt(0);
        tableLayout.addView(createBlankRow(firstRow));
    }

    private TableRow createBlankRow(TableRow firstRow) {
        TableRow row = new TableRow(this);

        TextInputEditText descriptionInput = new TextInputEditText(this);
        descriptionInput.setLayoutParams(createInputLayoutParams(2f));
        descriptionInput.setGravity(getDescriptionInput(firstRow).getGravity());
        descriptionInput.setHint(getDescriptionInput(firstRow).getHint());
        descriptionInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        descriptionInput.setSingleLine(true);
        styleTransactionInput(descriptionInput);

        TextInputEditText amountInput = new TextInputEditText(this);
        amountInput.setLayoutParams(createInputLayoutParams(1f));
        amountInput.setGravity(getAmountInput(firstRow).getGravity());
        amountInput.setHint(getAmountInput(firstRow).getHint());
        amountInput.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        amountInput.setSingleLine(true);
        styleTransactionInput(amountInput);

        row.addView(descriptionInput);
        row.addView(amountInput);

        return row;
    }

    private void styleTransactionInput(TextInputEditText input) {
        input.setBackgroundColor(Color.TRANSPARENT);
        input.setPadding(dpToPx(10), dpToPx(4), dpToPx(10), dpToPx(4));
        input.setTextColor(INPUT_TEXT_COLOR);
        input.setHintTextColor(INPUT_HINT_COLOR);
        input.setTypeface(Typeface.DEFAULT_BOLD);
    }

    private TableRow.LayoutParams createInputLayoutParams(float weight) {
        return new TableRow.LayoutParams(0, dpToPx(48), weight);
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return (int) (dp * density + 0.5f);
    }

    private void saveAllTime() {
        AllTime userAllTime = getUserAllTime();

        if (userAllTime == null) {
            Toast.makeText(this, "No logged-in user found.", Toast.LENGTH_SHORT).show();
            return;
        }

        TransactionMonth month = userAllTime.getYear(selectedYearIndex).getMonth(selectedMonthIndex);

        month.setIncomeList(readTransactionRows(incomeTableLayout));
        month.setExpenseList(readTransactionRows(expenseTableLayout));

        userAllTime.getYear(selectedYearIndex).setMonth(selectedMonthIndex, month);
        userAllTime.setStartingBalance(parseDoubleOrZero(startingIncomeEditText.getText().toString()));
        userAllTime.setTargetBalance(parseDoubleOrZero(goalEditText.getText().toString()));
    }

    private ArrayList<Transaction> readTransactionRows(TableLayout tableLayout) {
        ArrayList<Transaction> transactions = new ArrayList<>();

        for (int i = 0; i < tableLayout.getChildCount(); i++) {
            TableRow row = (TableRow) tableLayout.getChildAt(i);

            String description = getDescriptionInput(row).getText().toString().trim();
            String amountText = getAmountInput(row).getText().toString().trim();

            if (description.isEmpty() && amountText.isEmpty()) {
                continue;
            }

            double amount = parseDoubleOrZero(amountText);
            transactions.add(new Transaction(description, amount, false));
        }

        return transactions;
    }

    private TextInputEditText getDescriptionInput(TableRow row) {
        return (TextInputEditText) row.getChildAt(0);
    }

    private TextInputEditText getAmountInput(TableRow row) {
        return (TextInputEditText) row.getChildAt(1);
    }

    private double parseDoubleOrZero(String text) {
        if (text == null || text.trim().isEmpty()) {
            return 0.0;
        }

        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private String formatAmount(double amount) {
        return BigDecimal.valueOf(amount).stripTrailingZeros().toPlainString();
    }
}
