
package com.chakib.moneytrack;

import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TransactionsActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;

    private EditText edtSearch;
    private Spinner spinnerFilter;
    private LinearLayout historyContainer;
    private TextView txtTransactionCount;

    private final List<TransactionItem> allTransactions =
            new ArrayList<>();

    private final int GREEN = Color.parseColor("#21D6A3");
    private final int RED = Color.parseColor("#FF647C");
    private final int WHITE = Color.WHITE;
    private final int GREY = Color.parseColor("#9BA9BB");
    private final int BACKGROUND = Color.parseColor("#172438");
    private final int DIVIDER = Color.parseColor("#26364B");

    private static class TransactionItem {

        int id;
        double amount;
        String type;
        String category;
        String date;

        TransactionItem(
                int id,
                double amount,
                String type,
                String category,
                String date) {

            this.id = id;
            this.amount = amount;
            this.type = type;
            this.category = category;
            this.date = date;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transactions);

        databaseHelper = new DatabaseHelper(this);

        edtSearch = findViewById(R.id.edtSearch);
        spinnerFilter = findViewById(R.id.spinnerFilter);
        historyContainer = findViewById(R.id.historyContainer);
        txtTransactionCount = findViewById(R.id.txtTransactionCount);

        TextView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        setupFilter();
        setupSearch();

        loadTransactions();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null) {
            loadTransactions();
        }
    }

    private void setupFilter() {

        String[] filters = {
                "All",
                "Income",
                "Expense"
        };

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        filters
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerFilter.setAdapter(adapter);

        spinnerFilter.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        displayTransactions();
                    }

                    @Override
                    public void onNothingSelected(
                            AdapterView<?> parent) {
                    }
                }
        );
    }

    private void setupSearch() {

        edtSearch.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s,
                    int start,
                    int count,
                    int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s,
                    int start,
                    int before,
                    int count) {

                displayTransactions();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void loadTransactions() {

        allTransactions.clear();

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

                String date = cursor.getString(
                        cursor.getColumnIndexOrThrow("date")
                );

                allTransactions.add(
                        new TransactionItem(
                                id,
                                amount,
                                type,
                                category,
                                date
                        )
                );
            }

        } finally {
            cursor.close();
        }

        txtTransactionCount.setText(
                String.valueOf(allTransactions.size())
        );

        displayTransactions();
    }

    private void displayTransactions() {

        historyContainer.removeAllViews();

        String searchText = edtSearch.getText()
                .toString()
                .trim()
                .toLowerCase(Locale.ROOT);

        String selectedFilter =
                spinnerFilter.getSelectedItem() != null
                        ? spinnerFilter.getSelectedItem().toString()
                        : "All";

        int displayedCount = 0;

        for (TransactionItem transaction : allTransactions) {

            boolean matchesSearch =
                    transaction.category.toLowerCase(Locale.ROOT)
                            .contains(searchText);

            boolean matchesFilter =
                    selectedFilter.equals("All")
                            || transaction.type.equalsIgnoreCase(
                            selectedFilter
                    );

            if (matchesSearch && matchesFilter) {

                addTransactionCard(transaction);
                displayedCount++;
            }
        }

        if (displayedCount == 0) {

            TextView empty = createText(
                    allTransactions.isEmpty()
                            ? "No transactions found"
                            : "No matching transactions",
                    14,
                    GREY
            );

            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(15), dp(35), dp(15), dp(35));

            historyContainer.addView(empty);
        }
    }

    private void addTransactionCard(TransactionItem transaction) {

        int typeColor =
                transaction.type.equalsIgnoreCase("Income")
                        ? GREEN
                        : RED;

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(15), dp(15), dp(15), dp(15));
        card.setBackground(makeBackground(BACKGROUND, dp(15)));

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.bottomMargin = dp(12);
        card.setLayoutParams(cardParams);

        // First row: Category and amount

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView category = createText(
                transaction.category,
                16,
                WHITE
        );

        category.setTypeface(null, Typeface.BOLD);

        header.addView(category, new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1
        ));

        String sign =
                transaction.type.equalsIgnoreCase("Income")
                        ? "+"
                        : "-";

        TextView amount = createText(
                sign + String.format(
                        Locale.US,
                        "%.2f TND",
                        transaction.amount
                ),
                15,
                typeColor
        );

        amount.setTypeface(null, Typeface.BOLD);

        header.addView(amount);
        card.addView(header);

        // Second row: Type and date

        LinearLayout details = new LinearLayout(this);
        details.setGravity(Gravity.CENTER_VERTICAL);
        details.setPadding(0, dp(10), 0, 0);

        TextView type = createText(
                transaction.type,
                12,
                typeColor
        );

        details.addView(type, new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1
        ));

        TextView date = createText(
                transaction.date,
                12,
                GREY
        );

        details.addView(date);
        card.addView(details);

        // Divider

        View divider = new View(this);
        divider.setBackgroundColor(DIVIDER);

        LinearLayout.LayoutParams dividerParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(1)
                );

        dividerParams.topMargin = dp(13);
        dividerParams.bottomMargin = dp(10);

        card.addView(divider, dividerParams);

        // Delete button

        TextView deleteButton = createText(
                "🗑  Delete Transaction",
                13,
                RED
        );

        deleteButton.setGravity(Gravity.CENTER);
        deleteButton.setPadding(0, dp(5), 0, dp(5));

        deleteButton.setOnClickListener(v ->
                confirmDelete(transaction)
        );

        card.addView(deleteButton);

        historyContainer.addView(card);
    }

    private void confirmDelete(TransactionItem transaction) {

        new AlertDialog.Builder(this)
                .setTitle("Delete Transaction")
                .setMessage(
                        "Are you sure you want to delete this transaction?"
                )
                .setNegativeButton("Cancel", (dialog, which) ->
                        dialog.dismiss()
                )
                .setPositiveButton("Delete", (dialog, which) -> {

                    boolean deleted =
                            databaseHelper.deleteTransaction(
                                    transaction.id
                            );

                    if (deleted) {

                        Toast.makeText(
                                this,
                                "Transaction deleted successfully",
                                Toast.LENGTH_SHORT
                        ).show();

                        loadTransactions();

                    } else {

                        Toast.makeText(
                                this,
                                "Could not delete transaction",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .show();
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

    private GradientDrawable makeBackground(
            int color,
            float radius) {

        GradientDrawable drawable = new GradientDrawable();

        drawable.setColor(color);
        drawable.setCornerRadius(radius);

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
