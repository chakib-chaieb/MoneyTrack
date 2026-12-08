
package com.chakib.moneytrack;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class StatisticsActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;

    private TextView txtTotalIncome;
    private TextView txtTotalExpenses;
    private TextView txtNetBalance;

    private LinearLayout categoryContainer;
    private LinearLayout comparisonContainer;

    private DonutChartView donutChart;

    private double totalIncome = 0;
    private double totalExpenses = 0;

    private final int GREEN = Color.parseColor("#21D6A3");
    private final int RED = Color.parseColor("#FF647C");
    private final int WHITE = Color.WHITE;
    private final int GREY = Color.parseColor("#9BA9BB");
    private final int BACKGROUND = Color.parseColor("#26364B");

    private final int[] CATEGORY_COLORS = {
            0xFF21D6A3,
            0xFFFF647C,
            0xFFFFC857,
            0xFF579BFF,
            0xFFB58AFF,
            0xFFFF9F5A,
            0xFF48C9B0
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        databaseHelper = new DatabaseHelper(this);

        txtTotalIncome = findViewById(R.id.txtTotalIncome);
        txtTotalExpenses = findViewById(R.id.txtTotalExpenses);
        txtNetBalance = findViewById(R.id.txtNetBalance);

        categoryContainer = findViewById(R.id.categoryContainer);
        comparisonContainer = findViewById(R.id.comparisonContainer);

        donutChart = findViewById(R.id.donutChart);

        TextView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        loadStatistics();
    }

    private void loadStatistics() {

        totalIncome = 0;
        totalExpenses = 0;

        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT type, SUM(amount) FROM transactions GROUP BY type",
                null
        );

        while (cursor.moveToNext()) {

            String type = cursor.getString(0);
            double amount = cursor.getDouble(1);

            if ("Income".equalsIgnoreCase(type)) {
                totalIncome = amount;
            } else if ("Expense".equalsIgnoreCase(type)) {
                totalExpenses = amount;
            }
        }

        cursor.close();

        txtTotalIncome.setText(
                String.format(Locale.US, "%.2f TND", totalIncome)
        );

        txtTotalExpenses.setText(
                String.format(Locale.US, "%.2f TND", totalExpenses)
        );

        txtNetBalance.setText(
                String.format(
                        Locale.US,
                        "%.2f TND",
                        totalIncome - totalExpenses
                )
        );

        loadCategories(db);
        loadComparison();
    }

    private void loadCategories(SQLiteDatabase db) {

        categoryContainer.removeAllViews();

        Cursor cursor = db.rawQuery(
                "SELECT category, SUM(amount) AS total " +
                        "FROM transactions " +
                        "WHERE type = 'Expense' " +
                        "GROUP BY category " +
                        "ORDER BY total DESC",
                null
        );

        List<String> labels = new ArrayList<>();
        List<Double> amounts = new ArrayList<>();

        while (cursor.moveToNext()) {

            labels.add(cursor.getString(0));
            amounts.add(cursor.getDouble(1));
        }

        cursor.close();

        double[] chartValues = new double[amounts.size()];

        for (int i = 0; i < amounts.size(); i++) {
            chartValues[i] = amounts.get(i);
        }

        // Update Donut Chart

        donutChart.setData(
                labels.toArray(new String[0]),
                chartValues
        );

        if (labels.isEmpty()) {

            TextView empty = createText(
                    "No expense data yet",
                    14,
                    GREY
            );

            empty.setGravity(Gravity.CENTER);
            empty.setPadding(10, 25, 10, 25);

            categoryContainer.addView(empty);
            return;
        }

        // Display categories with matching chart colors

        for (int i = 0; i < labels.size(); i++) {

            String category = labels.get(i);
            double amount = amounts.get(i);

            double percentage = totalExpenses > 0
                    ? (amount / totalExpenses) * 100
                    : 0;

            int categoryColor =
                    CATEGORY_COLORS[i % CATEGORY_COLORS.length];

            addCategoryRow(
                    category,
                    amount,
                    percentage,
                    categoryColor
            );
        }
    }

    private void addCategoryRow(
            String category,
            double amount,
            double percentage,
            int categoryColor) {

        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);

        LinearLayout.LayoutParams itemParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        itemParams.bottomMargin = dp(18);
        item.setLayoutParams(itemParams);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        // Category name

        TextView name = createText(category, 14, WHITE);
        name.setTypeface(null, Typeface.BOLD);

        header.addView(name, new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1
        ));

        // Category amount

        TextView value = createText(
                String.format(Locale.US, "%.2f TND", amount),
                13,
                categoryColor
        );

        header.addView(value);
        item.addView(header);

        // Category progress bar

        LinearLayout barContainer = new LinearLayout(this);
        barContainer.setBackground(makeBackground(BACKGROUND));
        barContainer.setClipToOutline(true);

        View progress = new View(this);
        progress.setBackground(makeBackground(categoryColor));

        barContainer.addView(progress, new LinearLayout.LayoutParams(
                0,
                dp(8)
        ));

        LinearLayout.LayoutParams barParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(8)
                );

        barParams.topMargin = dp(10);

        barContainer.post(() -> {

            int width = barContainer.getWidth();

            int progressWidth = (int) (
                    width * percentage / 100.0
            );

            LinearLayout.LayoutParams params =
                    (LinearLayout.LayoutParams)
                            progress.getLayoutParams();

            params.width = progressWidth;
            params.height = dp(8);

            progress.setLayoutParams(params);
        });

        item.addView(barContainer, barParams);

        // Percentage

        TextView percent = createText(
                String.format(Locale.US, "%.1f%%", percentage),
                12,
                GREY
        );

        percent.setGravity(Gravity.END);
        percent.setPadding(0, dp(5), 0, 0);

        item.addView(percent);

        categoryContainer.addView(item);
    }

    private void loadComparison() {

        comparisonContainer.removeAllViews();

        if (totalIncome == 0 && totalExpenses == 0) {

            TextView empty = createText(
                    "Your comparison will appear here",
                    14,
                    GREY
            );

            empty.setGravity(Gravity.CENTER);
            empty.setPadding(10, 25, 10, 25);

            comparisonContainer.addView(empty);
            return;
        }

        double maximum = Math.max(totalIncome, totalExpenses);

        addComparisonRow("Income", totalIncome, GREEN, maximum);
        addComparisonRow("Expenses", totalExpenses, RED, maximum);
    }

    private void addComparisonRow(
            String title,
            double amount,
            int color,
            double maximum) {

        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.bottomMargin = dp(20);
        item.setLayoutParams(params);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView name = createText(title, 14, WHITE);
        name.setTypeface(null, Typeface.BOLD);

        header.addView(name, new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1
        ));

        TextView value = createText(
                String.format(Locale.US, "%.2f TND", amount),
                13,
                color
        );

        header.addView(value);
        item.addView(header);

        LinearLayout bar = new LinearLayout(this);
        bar.setBackground(makeBackground(BACKGROUND));
        bar.setClipToOutline(true);

        View progress = new View(this);
        progress.setBackground(makeBackground(color));

        bar.addView(progress, new LinearLayout.LayoutParams(
                0,
                dp(9)
        ));

        item.addView(bar, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(9)
        ));

        bar.post(() -> {

            int width = bar.getWidth();

            int progressWidth = maximum > 0
                    ? (int) (width * amount / maximum)
                    : 0;

            LinearLayout.LayoutParams barWidth =
                    (LinearLayout.LayoutParams)
                            progress.getLayoutParams();

            barWidth.width = progressWidth;
            barWidth.height = dp(9);

            progress.setLayoutParams(barWidth);
        });

        comparisonContainer.addView(item);
    }

    private TextView createText(
            String value,
            int size,
            int color) {

        TextView textView = new TextView(this);

        textView.setText(value);
        textView.setTextSize(size);
        textView.setTextColor(color);

        return textView;
    }

    private GradientDrawable makeBackground(int color) {

        GradientDrawable drawable = new GradientDrawable();

        drawable.setColor(color);
        drawable.setCornerRadius(dp(20));

        return drawable;
    }

    private int dp(float value) {

        return (int) (
                value *
                        getResources().getDisplayMetrics().density
                        + 0.5f
        );
    }
}
