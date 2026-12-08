package com.chakib.moneytrack;
import android.content.Intent;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.database.Cursor;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView txtBalance;
    private TextView txtIncome;
    private TextView txtExpenses;

    private LinearLayout transactionsContainer;

    private Button btnAddTransaction;
    private Button btnStatistics;
    private Button btnHistory;

    private DatabaseHelper databaseHelper;

    private double balance = 2450.00;
    private double income = 3500.00;
    private double expenses = 1050.00;

    private static final double BASE_BALANCE = 2450.00;
    private static final double BASE_INCOME = 3500.00;
    private static final double BASE_EXPENSES = 1050.00;

    private final DecimalFormat formatter =
            new DecimalFormat("#,##0.00");

    private final String[] types = {"Expense", "Income"};

    private final String[] categories = {
            "Food & Drinks",
            "Transport",
            "Shopping",
            "Health",
            "Education",
            "Salary",
            "Other"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        databaseHelper = new DatabaseHelper(this);

        txtBalance = findViewById(R.id.txtBalance);
        txtIncome = findViewById(R.id.txtIncome);
        txtExpenses = findViewById(R.id.txtExpenses);

        transactionsContainer =
                findViewById(R.id.transactionsContainer);

        btnAddTransaction =
                findViewById(R.id.btnAddTransaction);

        btnStatistics = findViewById(R.id.btnStatistics);
        btnHistory = findViewById(R.id.btnHistory);

        View mainView = findViewById(R.id.main);
        // Dashboard entrance animation
        mainView.setAlpha(0f);
        mainView.setTranslationY(dpToPx(60));
        mainView.setScaleX(0.97f);
        mainView.setScaleY(0.97f);

        mainView.animate()
                .alpha(1f)
                .translationY(0f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(1100)
                .setInterpolator(
                        new android.view.animation.DecelerateInterpolator()
                )
                .start();

        ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {

            Insets systemBars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
            );

            v.setPadding(
                    systemBars.left,
                    systemBars.top,
                    systemBars.right,
                    systemBars.bottom
            );

            return insets;
        });

        loadTransactions();

        btnAddTransaction.setOnClickListener(v ->
                showAddTransactionDialog()
        );

        btnStatistics.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    StatisticsActivity.class
            );
            startActivity(intent);
        });

        btnHistory.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    TransactionsActivity.class
            );
            startActivity(intent);
        });
        Button btnBudget = findViewById(R.id.btnBudget);

        btnBudget.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, BudgetActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null && transactionsContainer != null) {
            loadTransactions();
        }
    }

    // Add Transaction Dialog
    private void showAddTransactionDialog() {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(45, 20, 45, 10);

        EditText amountInput = new EditText(this);
        amountInput.setHint("Enter amount (TND)");
        amountInput.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER
                        | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        layout.addView(amountInput);

        TextView typeLabel = new TextView(this);
        typeLabel.setText("Transaction Type");
        typeLabel.setPadding(0, 20, 0, 5);
        layout.addView(typeLabel);

        Spinner typeSpinner = new Spinner(this);

        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                types
        );

        typeAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        typeSpinner.setAdapter(typeAdapter);
        layout.addView(typeSpinner);

        TextView categoryLabel = new TextView(this);
        categoryLabel.setText("Category");
        categoryLabel.setPadding(0, 20, 0, 5);
        layout.addView(categoryLabel);

        Spinner categorySpinner = new Spinner(this);

        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );

        categoryAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        categorySpinner.setAdapter(categoryAdapter);
        layout.addView(categorySpinner);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Add Transaction")
                .setView(layout)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Add", null)
                .create();

        dialog.setOnShowListener(d -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        Double amount = readAmount(amountInput);

                        if (amount == null) {
                            return;
                        }

                        String type = typeSpinner
                                .getSelectedItem().toString();

                        String category = categorySpinner
                                .getSelectedItem().toString();

                        String date = getCurrentDate();

                        boolean saved = databaseHelper.insertTransaction(
                                amount, type, category, date
                        );

                        if (saved) {
                            loadTransactions();

                            Toast.makeText(
                                    this,
                                    "Transaction added successfully!",
                                    Toast.LENGTH_SHORT
                            ).show();

                            dialog.dismiss();

                        } else {
                            Toast.makeText(
                                    this,
                                    "Unable to save transaction!",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    });
        });

        dialog.show();
    }

    // Load transactions from SQLite
    private void loadTransactions() {

        balance = BASE_BALANCE;
        income = BASE_INCOME;
        expenses = BASE_EXPENSES;

        transactionsContainer.removeAllViews();

        Cursor cursor = databaseHelper.getAllTransactions();

        try {

            while (cursor.moveToNext()) {

                int id = cursor.getInt(
                        cursor.getColumnIndexOrThrow("id")
                );

                double amount = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("amount")
                );

                String type = cursor.getString(
                        cursor.getColumnIndexOrThrow("type")
                );

                String category = cursor.getString(
                        cursor.getColumnIndexOrThrow("category")
                );

                if (type.equals("Income")) {
                    income += amount;
                    balance += amount;
                } else {
                    expenses += amount;
                    balance -= amount;
                }

                addTransactionToList(
                        id, amount, type, category
                );
            }

        } finally {
            cursor.close();
        }

        updateDashboard();
    }

    // Update dashboard
    private void updateDashboard() {

        txtBalance.setText(
                formatter.format(balance) + " TND"
        );

        txtIncome.setText(
                "+ " + formatter.format(income) + " TND"
        );

        txtExpenses.setText(
                "- " + formatter.format(expenses) + " TND"
        );
    }

    // Display transaction

    private void addTransactionToList(
            int id,
            double amount,
            String type,
            String category
    ) {

        boolean isIncome = type.equals("Income");

        int transactionColor = Color.parseColor(
                isIncome ? "#21D6A3" : "#FF647C"
        );

        // Main card
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(
                dpToPx(14),
                dpToPx(12),
                dpToPx(14),
                dpToPx(12)
        );

        card.setBackground(new android.graphics.drawable.GradientDrawable() {{
            setColor(Color.parseColor("#172438"));
            setCornerRadius(dpToPx(16));
            setStroke(dpToPx(1), Color.parseColor("#26364B"));
        }});

        // Income on left, Expense on right
        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        dpToPx(245),
                        dpToPx(68)
                );

        cardParams.gravity = isIncome
                ? Gravity.START
                : Gravity.END;

        cardParams.setMargins(
                dpToPx(4),
                dpToPx(5),
                dpToPx(4),
                dpToPx(5)
        );

        // Icon
        TextView icon = new TextView(this);
        icon.setText(isIncome ? "↗" : "↘");
        icon.setTextColor(transactionColor);
        icon.setTextSize(23);
        icon.setGravity(Gravity.CENTER);

        // Category
        TextView categoryText = new TextView(this);
        categoryText.setText(category);
        categoryText.setTextColor(Color.WHITE);
        categoryText.setTextSize(14);
        categoryText.setMaxLines(1);

        // Amount
        TextView amountText = new TextView(this);
        amountText.setText(
                (isIncome ? "+" : "-")
                        + formatter.format(amount) + " TND"
        );
        amountText.setTextColor(transactionColor);
        amountText.setTextSize(13);
        amountText.setTypeface(null, android.graphics.Typeface.BOLD);
        amountText.setGravity(Gravity.CENTER_VERTICAL);

        // Content layout
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.HORIZONTAL);
        content.setGravity(Gravity.CENTER_VERTICAL);

        content.addView(icon);

        LinearLayout.LayoutParams categoryParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        categoryParams.setMargins(
                dpToPx(8), 0, dpToPx(5), 0
        );

        content.addView(categoryText, categoryParams);
        content.addView(amountText);

        card.addView(
                content,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.MATCH_PARENT
                )
        );

        card.setOnClickListener(v ->
                showTransactionOptions(id, category)
        );

        // Add card
        transactionsContainer.addView(card, 0, cardParams);

        // Entrance animation
        card.setAlpha(0f);
        card.setTranslationX(isIncome ? -dpToPx(35) : dpToPx(35));

        card.animate()
                .alpha(1f)
                .translationX(0f)
                .setDuration(450)
                .setInterpolator(
                        new android.view.animation.DecelerateInterpolator()
                )
                .start();
    }

    // Show Edit / Delete options
    private void showTransactionOptions(int id, String category) {

        String[] options = {
                "Edit Transaction",
                "Delete Transaction"
        };

        new AlertDialog.Builder(this)
                .setTitle(category)
                .setItems(options, (dialog, which) -> {

                    if (which == 0) {
                        showEditTransactionDialog(id);
                    } else {
                        showDeleteDialog(id, category);
                    }
                })
                .show();
    }

    // Edit Transaction Dialog
    private void showEditTransactionDialog(int id) {

        Cursor cursor = databaseHelper.getReadableDatabase().query(
                "transactions",
                null,
                "id = ?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        );

        if (!cursor.moveToFirst()) {
            cursor.close();
            return;
        }

        double oldAmount = cursor.getDouble(
                cursor.getColumnIndexOrThrow("amount")
        );

        String oldType = cursor.getString(
                cursor.getColumnIndexOrThrow("type")
        );

        String oldCategory = cursor.getString(
                cursor.getColumnIndexOrThrow("category")
        );

        cursor.close();

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(45, 20, 45, 10);

        EditText amountInput = new EditText(this);
        amountInput.setHint("Amount (TND)");
        amountInput.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER
                        | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        amountInput.setText(String.valueOf(oldAmount));
        layout.addView(amountInput);

        TextView typeLabel = new TextView(this);
        typeLabel.setText("Transaction Type");
        typeLabel.setPadding(0, 20, 0, 5);
        layout.addView(typeLabel);

        Spinner typeSpinner = new Spinner(this);

        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                types
        );

        typeAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        typeSpinner.setAdapter(typeAdapter);
        typeSpinner.setSelection(
                oldType.equals("Income") ? 1 : 0
        );

        layout.addView(typeSpinner);

        TextView categoryLabel = new TextView(this);
        categoryLabel.setText("Category");
        categoryLabel.setPadding(0, 20, 0, 5);
        layout.addView(categoryLabel);

        Spinner categorySpinner = new Spinner(this);

        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );

        categoryAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        categorySpinner.setAdapter(categoryAdapter);

        for (int i = 0; i < categories.length; i++) {
            if (categories[i].equals(oldCategory)) {
                categorySpinner.setSelection(i);
                break;
            }
        }

        layout.addView(categorySpinner);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Edit Transaction")
                .setView(layout)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", null)
                .create();

        dialog.setOnShowListener(d -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        Double newAmount = readAmount(amountInput);

                        if (newAmount == null) {
                            return;
                        }

                        String newType = typeSpinner
                                .getSelectedItem().toString();

                        String newCategory = categorySpinner
                                .getSelectedItem().toString();

                        boolean updated = databaseHelper.updateTransaction(
                                id,
                                newAmount,
                                newType,
                                newCategory,
                                getCurrentDate()
                        );

                        if (updated) {

                            loadTransactions();

                            Toast.makeText(
                                    this,
                                    "Transaction updated successfully!",
                                    Toast.LENGTH_SHORT
                            ).show();

                            dialog.dismiss();

                        } else {
                            Toast.makeText(
                                    this,
                                    "Unable to update transaction!",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    });
        });

        dialog.show();
    }

    // Delete Transaction Dialog
    private void showDeleteDialog(int id, String category) {

        new AlertDialog.Builder(this)
                .setTitle("Delete Transaction")
                .setMessage(
                        "Are you sure you want to delete "
                                + category + "?"
                )
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {

                    boolean deleted =
                            databaseHelper.deleteTransaction(id);

                    if (deleted) {

                        loadTransactions();

                        Toast.makeText(
                                this,
                                "Transaction deleted successfully!",
                                Toast.LENGTH_SHORT
                        ).show();

                    } else {
                        Toast.makeText(
                                this,
                                "Unable to delete transaction!",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .show();
    }

    // Validate amount
    private Double readAmount(EditText amountInput) {

        String amountText = amountInput.getText()
                .toString().trim();

        if (amountText.isEmpty()) {
            amountInput.setError("Enter an amount");
            return null;
        }

        try {

            double amount = Double.parseDouble(
                    amountText.replace(',', '.')
            );

            if (amount <= 0) {
                amountInput.setError(
                        "Amount must be greater than zero"
                );
                return null;
            }

            return amount;

        } catch (NumberFormatException e) {

            amountInput.setError("Invalid amount");
            return null;
        }
    }

    // Get current date
    private String getCurrentDate() {

        return new SimpleDateFormat(
                "yyyy-MM-dd HH:mm",
                Locale.getDefault()
        ).format(new Date());
    }

    // Convert dp to pixels
    private int dpToPx(int dp) {

        return (int) (dp * getResources()
                .getDisplayMetrics().density);
    }
}
