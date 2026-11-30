
package com.example.individualassg;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.Button;
import android.widget.Toast;
import java.util.Calendar;
import android.widget.ImageView;
import android.graphics.Color;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.AdapterView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private Spinner spinnerYear;
    private int selectedYear;
    private EditText etUnits;
    private TextView tvRebate;
    private TextView tvTotal;
    private TextView tvFinal;
    private DatabaseHelper dbHelper;

    // Store the latest calculation for the SQLite step later
    private String selectedMonth;
    private int unitsUsed;
    private int rebatePercent;
    private double totalCharges;
    private double rebateAmount;
    private double finalCost;
    private boolean hasCalculated = false;
    private boolean isEditMode = false;
    private int editingBillId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        dbHelper = new DatabaseHelper(this);

        // Connect XML components
        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        tvTotal = findViewById(R.id.tvTotal);
        tvFinal = findViewById(R.id.tvFinal);
        tvRebate = findViewById(R.id.tvRebate);

        spinnerYear = findViewById(R.id.spinnerYear);

        int currentYear = Calendar.getInstance().get(Calendar.YEAR);

        String[] years = new String[16];

        for (int i = 0; i < years.length; i++) {
            years[i] = String.valueOf(2020 + i);
        }

        ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                years
        );

        yearAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerYear.setAdapter(yearAdapter);
        spinnerYear.setSelection(currentYear - 2020);

        // Bottom navigation
        findViewById(R.id.navCalculator).setOnClickListener(v -> {
            // Already on Calculator page
        });

        findViewById(R.id.navHistory).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, HistoryActivity.class));
        });

        findViewById(R.id.navAbout).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, AboutActivity.class));
        });

        // Highlight Calculator as the current page
        setNavigationActive(R.id.navCalculator);

        // Month dropdown
        String[] months = {
                "January", "February", "March",
                "April", "May", "June",
                "July", "August", "September",
                "October", "November", "December"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerMonth.setAdapter(adapter);
        // Automatically select the current month
        int currentMonth = Calendar.getInstance().get(Calendar.MONTH);
        spinnerMonth.setSelection(currentMonth);

        // Save button
        Button btnSave = findViewById(R.id.btnSave);

        btnSave.setOnClickListener(v -> {

            if (!hasCalculated) {
                Toast.makeText(this,
                        "Please calculate your bill first!",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Check that the current inputs match the calculation
            String currentInput = etUnits.getText().toString().trim();

            if (currentInput.isEmpty()
                    || !currentInput.equals(String.valueOf(unitsUsed))
                    || !spinnerMonth.getSelectedItem().toString().equals(selectedMonth)
                    || Integer.parseInt(spinnerYear.getSelectedItem().toString()) != selectedYear) {

                Toast.makeText(this,
                        "Your inputs have changed. Please calculate again.",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            boolean inserted;

            if (isEditMode) {

                inserted = dbHelper.updateBill(
                        editingBillId,
                        selectedMonth,
                        selectedYear,
                        unitsUsed,
                        totalCharges,
                        rebatePercent,
                        rebateAmount,
                        finalCost
                );

            } else {

                inserted = dbHelper.insertBill(
                        selectedMonth,
                        selectedYear,
                        unitsUsed,
                        totalCharges,
                        rebatePercent,
                        rebateAmount,
                        finalCost
                );
            }

            if (inserted) {
                Toast.makeText(this,
                        isEditMode ? "Bill updated successfully!"
                                : "Bill saved successfully!",
                        Toast.LENGTH_SHORT).show();

                hasCalculated = false;

                if (isEditMode) {

                    Intent intent = new Intent(
                            MainActivity.this,
                            DetailsActivity.class
                    );

                    intent.putExtra("BILL_ID", editingBillId);

                    startActivity(intent);
                    finish();
                }
            } else {
                Toast.makeText(this,
                        "Unable to save bill.",
                        Toast.LENGTH_SHORT).show();
            }
        });

        // Check whether an existing bill is being edited
        isEditMode = getIntent().getBooleanExtra("EDIT_MODE", false);

        if (isEditMode) {

            editingBillId = getIntent().getIntExtra("BILL_ID", -1);

            String month = getIntent().getStringExtra("MONTH");
            int units = getIntent().getIntExtra("UNITS", 0);
            int year = getIntent().getIntExtra("YEAR", 2026);

            if (month != null) {
                int monthPosition = ((ArrayAdapter<String>)
                        spinnerMonth.getAdapter()).getPosition(month);

                spinnerMonth.setSelection(monthPosition);
            }

            int yearPosition = ((ArrayAdapter<String>)
                    spinnerYear.getAdapter()).getPosition(String.valueOf(year));

            if (yearPosition >= 0) {
                spinnerYear.setSelection(yearPosition);
            }

            etUnits.setText(String.valueOf(units));
        }

        // Automatically calculate when electricity usage changes
        etUnits.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {
                updateAutomaticCalculation();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        // Automatically calculate when billing month changes
        spinnerMonth.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent, android.view.View view,
                            int position, long id) {
                        updateAutomaticCalculation();
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                });

        // Automatically calculate when billing year changes
        spinnerYear.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent, android.view.View view,
                            int position, long id) {
                        updateAutomaticCalculation();
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                });

        // Calculate initially if valid input is already available
        updateAutomaticCalculation();
    }

    private void setNavigationActive(int selectedId) {

        int activeColor = Color.WHITE;
        int inactiveColor = Color.parseColor("#AAB8CC");

        int[] navIds = {
                R.id.navCalculator,
                R.id.navHistory,
                R.id.navAbout
        };

        int[] iconIds = {
                R.id.ivNavCalculator,
                R.id.ivNavHistory,
                R.id.ivNavAbout
        };

        int[] textIds = {
                R.id.tvNavCalculator,
                R.id.tvNavHistory,
                R.id.tvNavAbout
        };

        for (int i = 0; i < navIds.length; i++) {

            int color = (navIds[i] == selectedId)
                    ? activeColor : inactiveColor;

            ImageView icon = findViewById(iconIds[i]);
            TextView label = findViewById(textIds[i]);

            icon.setColorFilter(color);
            label.setTextColor(color);
            label.setTypeface(null,
                    navIds[i] == selectedId
                            ? android.graphics.Typeface.BOLD
                            : android.graphics.Typeface.NORMAL);
        }
    }

    private void updateAutomaticCalculation() {

        String input = etUnits.getText().toString().trim();

        if (input.isEmpty()) {
            clearCalculationResults();
            return;
        }

        calculateBill();
    }

    private void calculateBill() {

        String input = etUnits.getText().toString().trim();

        if (input.isEmpty()) {
            clearCalculationResults();
            return;
        }

        int units;

        try {
            units = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            etUnits.setError("Please enter a valid number");
            clearCalculationResults();
            return;
        }

        if (units < 1 || units > 1000) {
            etUnits.setError("Usage must be between 1 and 1000 kWh");
            clearCalculationResults();
            return;
        }

        etUnits.setError(null);

        // Calculate charges using the electricity tariff
        double charges = 0;

        if (units <= 200) {
            charges = units * 0.218;
        } else if (units <= 300) {
            charges = (200 * 0.218)
                    + ((units - 200) * 0.334);
        } else if (units <= 600) {
            charges = (200 * 0.218)
                    + (100 * 0.334)
                    + ((units - 300) * 0.516);
        } else if (units <= 900) {
            charges = (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((units - 600) * 0.546);
        } else {
            charges = (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + (300 * 0.546)
                    + ((units - 900) * 0.546);
        }

        // Calculate rebate based on electricity usage
        int rebate;

        if (units <= 200) {
            rebate = 5;
        } else if (units <= 400) {
            rebate = 4;
        } else if (units <= 600) {
            rebate = 3;
        } else if (units <= 800) {
            rebate = 2;
        } else {
            rebate = 1;
        }

        // Calculate rebate amount and final cost
        double rebateValue = charges * rebate / 100.0;
        double finalAmount = charges - rebateValue;

        // Store calculation values
        selectedMonth = spinnerMonth.getSelectedItem().toString();
        selectedYear = Integer.parseInt(
                spinnerYear.getSelectedItem().toString()
        );
        unitsUsed = units;
        rebatePercent = rebate;
        totalCharges = charges;
        rebateAmount = rebateValue;
        finalCost = finalAmount;
        hasCalculated = true;

        // Display results
        tvRebate.setText(rebatePercent + "%");

        tvTotal.setText(String.format(
                Locale.US, "RM %.2f", totalCharges));

        tvFinal.setText(String.format(
                Locale.US, "RM %.2f", finalCost));
    }

    private void clearCalculationResults() {

        hasCalculated = false;

        unitsUsed = 0;
        rebatePercent = 0;
        totalCharges = 0;
        rebateAmount = 0;
        finalCost = 0;

        tvRebate.setText("0%");
        tvTotal.setText("RM 0.00");
        tvFinal.setText("RM 0.00");
    }

}