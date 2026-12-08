
package com.chakib.moneytrack;

import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import android.database.Cursor;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Locale;

public class BudgetActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;

    private TextView txtTotalBudget;
    private TextView txtTotalSpent;
    private TextView txtRemaining;

    private ProgressBar totalBudgetProgress;

    private LinearLayout budgetContainer;
    private Button btnAddBudget;

    private final DecimalFormat formatter =
            new DecimalFormat("#,##0.00");

    private final String[] categories = {
            "Food & Drinks",
            "Transport",
            "Shopping",
            "Health",
            "Education",
            "Salary",
            "Other"
    };

    private final int GREEN = Color.parseColor("#21D6A3");
    private final int RED = Color.parseColor("#FF647C");
    private final int ORANGE = Color.parseColor("#FFC857");
    private final int WHITE = Color.WHITE;
    private final int GREY = Color.parseColor("#9BA9BB");
    private final int CARD = Color.parseColor("#172438");

    private static class BudgetItem {
        int id;
        String category;
        double amount;

        BudgetItem(int id, String category, double amount) {
            this.id = id;
            this.category = category;
            this.amount = amount;
        }
    }

    private final ArrayList<BudgetItem> budgets =
            new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_budget);

        databaseHelper = new DatabaseHelper(this);

        txtTotalBudget = findViewById(R.id.txtTotalBudget);
        txtTotalSpent = findViewById(R.id.txtTotalSpent);
        txtRemaining = findViewById(R.id.txtRemaining);

        totalBudgetProgress =
                findViewById(R.id.totalBudgetProgress);

        budgetContainer = findViewById(R.id.budgetContainer);
        btnAddBudget = findViewById(R.id.btnAddBudget);

        TextView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        btnAddBudget.setOnClickListener(v ->
                showAddBudgetDialog()
        );

        loadBudgets();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null) {
            loadBudgets();
        }
    }

    // Load budgets from SQLite
    private void loadBudgets() {

        budgets.clear();

        Cursor cursor = databaseHelper.getAllBudgets();

        try {
            while (cursor.moveToNext()) {

                int id = cursor.getInt(
                        cursor.getColumnIndexOrThrow("id"));

                String category = cursor.getString(
                        cursor.getColumnIndexOrThrow("category"));

                double amount = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("amount"));

                budgets.add(new BudgetItem(
                        id, category, amount
                ));
            }
        } finally {
            cursor.close();
        }

        displayBudgets();
    }

    // Add budget dialog
    private void showAddBudgetDialog() {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(45, 20, 45, 10);

        TextView categoryLabel = new TextView(this);
        categoryLabel.setText("Select Category");
        categoryLabel.setTextSize(15);
        layout.addView(categoryLabel);

        Spinner categorySpinner = new Spinner(this);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        categorySpinner.setAdapter(adapter);
        layout.addView(categorySpinner);

        TextView amountLabel = new TextView(this);
        amountLabel.setText("Monthly Budget Amount (TND)");
        amountLabel.setPadding(0, 20, 0, 5);
        amountLabel.setTextSize(15);
        layout.addView(amountLabel);

        EditText amountInput = new EditText(this);
        amountInput.setHint("Enter budget amount");
        amountInput.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER
                        | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        );
        layout.addView(amountInput);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Set Category Budget")
                .setView(layout)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", null)
                .create();

        dialog.setOnShowListener(d -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        Double amount = readAmount(amountInput);

                        if (amount == null) {
                            return;
                        }

                        String category = categorySpinner
                                .getSelectedItem().toString();

                        boolean saved =
                                databaseHelper.insertOrUpdateBudget(
                                        category, amount
                                );

                        if (saved) {

                            loadBudgets();

                            Toast.makeText(
                                    this,
                                    "Budget saved successfully!",
                                    Toast.LENGTH_SHORT
                            ).show();

                            dialog.dismiss();

                        } else {

                            Toast.makeText(
                                    this,
                                    "Unable to save budget!",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    });
        });

        dialog.show();
    }

    // Display budgets
    private void displayBudgets() {

        budgetContainer.removeAllViews();

        double totalBudget = 0;
        double totalSpent = 0;

        for (BudgetItem item : budgets) {

            double spent = getCategoryExpenses(item.category);

            totalBudget += item.amount;
            totalSpent += spent;

            addBudgetCard(item, spent);
        }

        double remaining = totalBudget - totalSpent;

        txtTotalBudget.setText(
                formatter.format(totalBudget) + " TND"
        );

        txtTotalSpent.setText(
                "Spent: " + formatter.format(totalSpent) + " TND"
        );

        txtRemaining.setText(
                "Remaining: " + formatter.format(remaining) + " TND"
        );

        if (totalBudget > 0) {
            int progress = (int) Math.min(
                    100, (totalSpent / totalBudget) * 100
            );
            totalBudgetProgress.setProgress(progress);
        } else {
            totalBudgetProgress.setProgress(0);
        }

        if (budgets.isEmpty()) {
            TextView empty = createText(
                    "No budgets yet. Set your first category budget!",
                    14, GREY
            );
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(15, 35, 15, 35);
            budgetContainer.addView(empty);
        }
    }

    // Category budget card
    private void addBudgetCard(BudgetItem item, double spent) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(15), dp(15), dp(15), dp(15));
        card.setBackground(makeBackground(CARD, dp(14)));

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.bottomMargin = dp(12);
        card.setLayoutParams(cardParams);

        double remaining = item.amount - spent;

        int color = GREEN;

        if (spent >= item.amount) {
            color = RED;
        } else if (spent >= item.amount * 0.75) {
            color = ORANGE;
        }

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView category = createText(
                item.category, 16, WHITE
        );
        category.setTypeface(null, Typeface.BOLD);

        header.addView(category, new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1
        ));

        TextView amount = createText(
                formatter.format(item.amount) + " TND",
                14, GREEN
        );
        amount.setTypeface(null, Typeface.BOLD);

        header.addView(amount);
        card.addView(header);

        TextView spentText = createText(
                "Spent: " + formatter.format(spent) + " TND",
                13, GREY
        );

        LinearLayout.LayoutParams spentParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        spentParams.topMargin = dp(10);
        card.addView(spentText, spentParams);

        ProgressBar progressBar = new ProgressBar(
                this, null,
                android.R.attr.progressBarStyleHorizontal
        );

        progressBar.setMax(100);

        int progress = (int) Math.min(
                100, (spent / item.amount) * 100
        );

        progressBar.setProgress(progress);
        progressBar.setProgressTintList(
                android.content.res.ColorStateList.valueOf(color)
        );

        progressBar.setProgressBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.parseColor("#26364B")
                )
        );

        LinearLayout.LayoutParams progressParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(10)
                );

        progressParams.topMargin = dp(12);
        card.addView(progressBar, progressParams);

        TextView remainingText = createText(
                remaining >= 0
                        ? "Remaining: " + formatter.format(remaining) + " TND"
                        : "Exceeded by: " + formatter.format(-remaining) + " TND",
                13, color
        );

        LinearLayout.LayoutParams remainingParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        remainingParams.topMargin = dp(10);
        card.addView(remainingText, remainingParams);

        TextView editButton = createText(
                "✏  Edit Budget     🗑  Delete Budget",
                13, GREEN
        );

        editButton.setGravity(Gravity.CENTER);
        editButton.setPadding(0, dp(15), 0, dp(5));

        editButton.setOnClickListener(v ->
                showBudgetOptions(item)
        );

        card.addView(editButton);

        budgetContainer.addView(card);
    }

    // Edit / Delete options
    private void showBudgetOptions(BudgetItem item) {

        String[] options = {
                "Edit Budget",
                "Delete Budget"
        };

        new AlertDialog.Builder(this)
                .setTitle(item.category)
                .setItems(options, (dialog, which) -> {

                    if (which == 0) {
                        showEditBudgetDialog(item);
                    } else {
                        confirmDeleteBudget(item);
                    }
                })
                .show();
    }

    // Edit budget
    private void showEditBudgetDialog(BudgetItem item) {

        EditText amountInput = new EditText(this);
        amountInput.setHint("Budget amount");
        amountInput.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER
                        | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        amountInput.setText(String.valueOf(item.amount));

        new AlertDialog.Builder(this)
                .setTitle("Edit Budget")
                .setView(amountInput)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, which) -> {

                    Double amount = readAmount(amountInput);

                    if (amount == null) {
                        Toast.makeText(
                                this,
                                "Invalid budget amount",
                                Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }

                    boolean updated =
                            databaseHelper.updateBudget(
                                    item.id, amount
                            );

                    if (updated) {
                        loadBudgets();

                        Toast.makeText(
                                this,
                                "Budget updated!",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .show();
    }

    // Delete budget
    private void confirmDeleteBudget(BudgetItem item) {

        new AlertDialog.Builder(this)
                .setTitle("Delete Budget")
                .setMessage(
                        "Delete budget for " + item.category + "?"
                )
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {

                    boolean deleted =
                            databaseHelper.deleteBudget(item.id);

                    if (deleted) {
                        loadBudgets();

                        Toast.makeText(
                                this,
                                "Budget deleted!",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .show();
    }

    // Calculate expenses for category
    private double getCategoryExpenses(String category) {

        double total = 0;

        Cursor cursor = databaseHelper.getReadableDatabase().rawQuery(
                "SELECT SUM(amount) FROM transactions " +
                        "WHERE type = 'Expense' AND category = ?",
                new String[]{category}
        );

        try {
            if (cursor.moveToFirst()) {
                if (!cursor.isNull(0)) {
                    total = cursor.getDouble(0);
                }
            }
        } finally {
            cursor.close();
        }

        return total;
    }

    // Validate amount
    private Double readAmount(EditText input) {

        String value = input.getText().toString().trim();

        if (value.isEmpty()) {
            input.setError("Enter an amount");
            return null;
        }

        try {
            double amount = Double.parseDouble(
                    value.replace(',', '.')
            );

            if (amount <= 0) {
                input.setError("Amount must be greater than zero");
                return null;
            }

            return amount;

        } catch (NumberFormatException e) {
            input.setError("Invalid amount");
            return null;
        }
    }

    private TextView createText(
            String value, int size, int color) {

        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);
        return text;
    }

    private GradientDrawable makeBackground(
            int color, float radius) {

        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        return drawable;
    }

    private int dp(float value) {
        return (int) (value *
                getResources().getDisplayMetrics().density + 0.5f);
    }
}
