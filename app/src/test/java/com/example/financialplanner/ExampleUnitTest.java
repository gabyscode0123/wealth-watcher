package com.example.financialplanner;

import com.example.financialplanner.model.AllTime;
import com.example.financialplanner.model.Transaction;
import com.example.financialplanner.model.TransactionMonth;

import java.util.ArrayList;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
public class ExampleUnitTest {
    @Test
    public void addition_isCorrect() {
        assertEquals(4, 2 + 2);
    }

    @Test
    public void previousMonths_returnsEnteredMonthsThroughMarch() {
        AllTime allTime = new AllTime("test-user", 0, 0);

        addIncomeMonth(allTime, 2026, 0, "January job", 1000);
        addIncomeMonth(allTime, 2026, 1, "February job", 1100);
        addIncomeMonth(allTime, 2026, 2, "March job", 1200);

        ArrayList<TransactionMonth> months = allTime.getPreviousMonths(4);

        assertEquals(3, months.size());
        assertEquals("January job", months.get(0).getIncomeList().get(0).getDescription());
        assertEquals("February job", months.get(1).getIncomeList().get(0).getDescription());
        assertEquals("March job", months.get(2).getIncomeList().get(0).getDescription());
    }

    private void addIncomeMonth(AllTime allTime, int year, int monthIndex, String description, double amount) {
        TransactionMonth month = allTime.getYear(year).getMonth(monthIndex);
        month.addIncome(new Transaction(description, amount, false));
        allTime.getYear(year).setMonth(monthIndex, month);
    }
}
