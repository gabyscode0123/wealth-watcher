package com.example.financialplanner;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.financialplanner.model.AllTime;
import com.example.financialplanner.model.Transaction;
import com.example.financialplanner.model.TransactionMonth;
import com.example.financialplanner.model.TransactionYear;
import com.example.financialplanner.model.User;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;

public class AnalysisActivity extends AppCompatActivity {

    private static final int INCOME_COLOR = Color.parseColor("#71AB23");
    private static final int EXPENSE_COLOR = Color.parseColor("#D55E0F");
    private static final int CHART_BACKGROUND_COLOR = Color.TRANSPARENT;
    private static final String[] MONTH_LABELS = {
            "JAN", "FEB", "MAR", "APR", "MAY", "JUN",
            "JUL", "AUG", "SEP", "OCT", "NOV", "DEC"
    };

    private final String allTimeCSVName = "allTimeCSV";
    private final String userCSVName = "userCSV";

    private BarChart incomeBarChart;
    private PieChart incomePieChart;
    private View barChartPanel;
    private View pieChartPanel;
    private TextView insightsTitleTextView;
    private TextView remainingLabelTextView;
    private TextView remainingAmountTextView;
    private TextView noDataPromptTextView;

    private ArrayList<AllTime> allTimeList = new ArrayList<>();
    private ArrayList<User> userList = new ArrayList<>();
    private AllTime userAllTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_analysis);

        applyEdgeToEdgePadding();
        loadUserData();

        if (userAllTime == null) {
            System.out.println("ERROR: No Registered User in AnalysisActivity");
            return;
        }

        setupEmptyStateViews();

        if (!hasFinancialData()) {
            showEmptyState();
            return;
        }

        setupRemainingAmount();
        setupBarChart();
        setupPieChart();
    }

    private void applyEdgeToEdgePadding() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void loadUserData() {
        Intent sourceIntent = getIntent();

        allTimeList = AllTime.loadList(sourceIntent, allTimeCSVName);
        userList = User.loadList(sourceIntent, userCSVName);

        sourceIntent.removeExtra(allTimeCSVName);
        sourceIntent.removeExtra(userCSVName);

        String currentUsername = User.getWhoIsLoggedIn(userList);

        if (currentUsername != null) {
            userAllTime = AllTime.getUserAllTime(allTimeList, currentUsername);
        }
    }

    private void setupRemainingAmount() {
        remainingAmountTextView = findViewById(R.id.remainingAmount_textView);
        remainingAmountTextView.setText(getString(
                R.string.currency_amount,
                formatAmount(userAllTime.getDisposableIncome())
        ));
    }

    private void setupEmptyStateViews() {
        insightsTitleTextView = findViewById(R.id.financialInsightsTitle_textView);
        barChartPanel = findViewById(R.id.barChartPanel);
        pieChartPanel = findViewById(R.id.pieChartPanel);
        remainingLabelTextView = findViewById(R.id.remainingLabel_textView);
        remainingAmountTextView = findViewById(R.id.remainingAmount_textView);
        noDataPromptTextView = findViewById(R.id.noDataPrompt_textView);
    }

    private boolean hasFinancialData() {
        return !getChartMonths(-1).isEmpty();
    }

    private void showEmptyState() {
        insightsTitleTextView.setVisibility(View.GONE);
        barChartPanel.setVisibility(View.GONE);
        pieChartPanel.setVisibility(View.GONE);
        remainingLabelTextView.setVisibility(View.GONE);
        remainingAmountTextView.setVisibility(View.GONE);
        noDataPromptTextView.setVisibility(View.VISIBLE);
    }

    private void setupBarChart() {
        incomeBarChart = findViewById(R.id.income_bar_chart);

        ArrayList<BarEntry> incomeEntries = new ArrayList<>();
        ArrayList<BarEntry> expenseEntries = new ArrayList<>();
        ArrayList<ChartMonth> chartMonths = getChartMonths(4);
        ArrayList<String> chartMonthLabels = new ArrayList<>();

        int index = 0;
        for (ChartMonth chartMonth : chartMonths) {
            incomeEntries.add(new BarEntry(index, getTotalIncome(chartMonth.month)));
            expenseEntries.add(new BarEntry(index, getTotalExpenses(chartMonth.month)));
            chartMonthLabels.add(chartMonth.label);
            index++;
        }

        BarDataSet incomeDataSet = createBarDataSet(incomeEntries, "Monthly Income", INCOME_COLOR);
        BarDataSet expenseDataSet = createBarDataSet(expenseEntries, "Monthly Expenses", EXPENSE_COLOR);

        BarData barData = new BarData(incomeDataSet, expenseDataSet);
        barData.setBarWidth(0.32f);

        incomeBarChart.setData(barData);
        incomeBarChart.groupBars(0f, 0.28f, 0.04f);

        incomeBarChart.setBackgroundColor(CHART_BACKGROUND_COLOR);
        incomeBarChart.setDrawGridBackground(false);
        incomeBarChart.setDrawBorders(false);
        incomeBarChart.getDescription().setEnabled(false);

        Legend legend = incomeBarChart.getLegend();
        legend.setForm(Legend.LegendForm.CIRCLE);
        legend.setTextSize(18f);
        legend.setXEntrySpace(18f);
        legend.setTextColor(Color.parseColor("#0479CC"));
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        legend.setDrawInside(false);

        incomeBarChart.getAxisRight().setEnabled(false);

        incomeBarChart.getAxisLeft().setAxisMinimum(0f);
        incomeBarChart.getAxisLeft().setAxisMaximum(2000f);
        incomeBarChart.getAxisLeft().setGranularity(500f);
        incomeBarChart.getAxisLeft().setLabelCount(5, true);
        incomeBarChart.getAxisLeft().setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                if (value >= 1000f) {
                    float thousands = value / 1000f;

                    if (thousands == (int) thousands) {
                        return (int) thousands + "K";
                    }

                    return formatThousands(thousands);
                }

                return String.valueOf((int) value);
            }
        });
        incomeBarChart.getAxisLeft().setTypeface(Typeface.DEFAULT_BOLD);
        incomeBarChart.getXAxis().setTypeface(Typeface.DEFAULT_BOLD);
        legend.setTypeface(Typeface.DEFAULT_BOLD);

        incomeBarChart.getXAxis().setGranularity(1f);
        incomeBarChart.getXAxis().setCenterAxisLabels(true);
        incomeBarChart.getXAxis().setAxisMinimum(0f);
        incomeBarChart.getXAxis().setAxisMaximum(Math.max(1, chartMonthLabels.size()));
        incomeBarChart.getXAxis().setLabelCount(Math.max(1, chartMonthLabels.size()), false);
        incomeBarChart.getXAxis().setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                int index = (int) value;

                if (index >= 0 && index < chartMonthLabels.size()) {
                    return chartMonthLabels.get(index);
                }

                return "";
            }
        });

        incomeBarChart.invalidate();
    }

    private ArrayList<ChartMonth> getChartMonths(int numMonths) {
        ArrayList<ChartMonth> monthsWithData = new ArrayList<>();
        ArrayList<Integer> yearKeys = new ArrayList<>(userAllTime.getYears().keySet());
        Collections.sort(yearKeys);

        for (int yearKey : yearKeys) {
            TransactionYear year = userAllTime.getYear(yearKey);

            for (int monthIndex = 0; monthIndex < MONTH_LABELS.length; monthIndex++) {
                TransactionMonth month = year.getMonth(monthIndex);

                if (month != null && !month.isEmpty()) {
                    monthsWithData.add(new ChartMonth(MONTH_LABELS[monthIndex], month));
                }
            }
        }

        if (numMonths < 0 || monthsWithData.size() <= numMonths) {
            return monthsWithData;
        }

        return new ArrayList<>(
                monthsWithData.subList(monthsWithData.size() - numMonths, monthsWithData.size())
        );
    }

    private BarDataSet createBarDataSet(ArrayList<BarEntry> entries, String label, int color) {
        BarDataSet dataSet = new BarDataSet(entries, label);
        dataSet.setColor(color);
        dataSet.setValueTextSize(10f);
        dataSet.setValueTypeface(Typeface.DEFAULT_BOLD);
        dataSet.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return formatAmount(value);
            }
        });
        return dataSet;
    }

    private String formatAmount(double amount) {
        return BigDecimal.valueOf(amount).stripTrailingZeros().toPlainString();
    }

    private String formatThousands(float thousands) {
        String formatted = String.format(Locale.US, "%.2f", thousands);

        while (formatted.contains(".") && formatted.endsWith("0")) {
            formatted = formatted.substring(0, formatted.length() - 1);
        }

        if (formatted.endsWith(".")) {
            formatted = formatted.substring(0, formatted.length() - 1);
        }

        return formatted + "K";
    }

    private void setupPieChart() {
        incomePieChart = findViewById(R.id.income_pie_chart);

        PieDataSet pieDataSet = new PieDataSet(pieDataValues(), "");
        pieDataSet.setColors(pieColors());
        pieDataSet.setDrawValues(false);

        incomePieChart.setData(new PieData(pieDataSet));
        incomePieChart.setBackgroundColor(CHART_BACKGROUND_COLOR);

        incomePieChart.setDrawEntryLabels(false);
        incomePieChart.setUsePercentValues(false);
        incomePieChart.setCenterText("");
        incomePieChart.getLegend().setEnabled(false);

        incomePieChart.setDrawHoleEnabled(false);
        incomePieChart.setTransparentCircleRadius(0f);

        Description description = new Description();
        description.setText("");
        incomePieChart.setDescription(description);

        incomePieChart.invalidate();
    }

    private ArrayList<Integer> pieColors() {
        ArrayList<Integer> colors = new ArrayList<>();

        TransactionMonth currentMonth = userAllTime.getCurrentYear().getCurrentMonth();

        for (int i = 0; i < currentMonth.getIncomeList().size(); i++) {
            colors.add(INCOME_COLOR);
        }

        for (int i = 0; i < currentMonth.getExpenseList().size(); i++) {
            colors.add(EXPENSE_COLOR);
        }

        return colors;
    }

    private float getTotalIncome(TransactionMonth month) {
        float total = 0;

        for (Transaction transaction : month.getIncomeList()) {
            total += (float) transaction.getAmount();
        }

        return total;
    }

    private float getTotalExpenses(TransactionMonth month) {
        float total = 0;

        for (Transaction transaction : month.getExpenseList()) {
            total += (float) transaction.getAmount();
        }

        return total;
    }

    private ArrayList<PieEntry> pieDataValues() {
        TransactionMonth currentMonth = userAllTime.getCurrentYear().getCurrentMonth();
        ArrayList<PieEntry> entries = new ArrayList<>();

        for (Transaction income : currentMonth.getIncomeList()) {
            entries.add(new PieEntry((float) income.getAmount(), income.getDescription()));
        }

        for (Transaction expense : currentMonth.getExpenseList()) {
            entries.add(new PieEntry((float) expense.getAmount(), expense.getDescription()));
        }

        return entries;
    }

    private static class ChartMonth {
        private final String label;
        private final TransactionMonth month;

        private ChartMonth(String label, TransactionMonth month) {
            this.label = label;
            this.month = month;
        }
    }
}
