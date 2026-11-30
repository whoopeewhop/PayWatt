package com.example.individualassg;

import android.content.Intent;
import android.os.Bundle;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.ImageView;
import android.graphics.Color;
import android.widget.AutoCompleteTextView;
import android.widget.ArrayAdapter;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private ListView listBills;
    private TextView tvEmpty;
    private AutoCompleteTextView spinnerHistoryYear;
    private TextView tvYearSummary;
    private int selectedYear;
    private DatabaseHelper dbHelper;
    private ArrayList<String> months = new ArrayList<>();
    private ArrayList<String> costs = new ArrayList<>();
    private ArrayList<Integer> billIds = new ArrayList<>();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        listBills = findViewById(R.id.listBills);
        tvEmpty = findViewById(R.id.tvEmpty);

        spinnerHistoryYear = findViewById(R.id.spinnerHistoryYear);
        tvYearSummary = findViewById(R.id.tvYearSummary);

        int currentYear = java.util.Calendar.getInstance()
                .get(java.util.Calendar.YEAR);

        String[] years = new String[16];

        for (int i = 0; i < years.length; i++) {
            years[i] = String.valueOf(2020 + i);
        }

        ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                years
        );

        spinnerHistoryYear.setAdapter(yearAdapter);
        spinnerHistoryYear.setOnClickListener(v -> {
            spinnerHistoryYear.showDropDown();

            spinnerHistoryYear.post(() -> {
                int startYear = currentYear - 2020 - 2;

                spinnerHistoryYear.setListSelection(
                        Math.max(0, startYear)
                );
            });
        });

        // Show approximately 5 years at a time
        spinnerHistoryYear.setDropDownHeight(
                (int) (240 * getResources().getDisplayMetrics().density)
        );

        // Automatically select current year
        spinnerHistoryYear.setText(
                String.valueOf(currentYear),
                false
        );

        selectedYear = currentYear;

        spinnerHistoryYear.setOnItemClickListener((parent, view, position, id) -> {

            selectedYear = Integer.parseInt(
                    parent.getItemAtPosition(position).toString()
            );

            loadBills();
        });

        dbHelper = new DatabaseHelper(this);

        // Bottom navigation
        findViewById(R.id.navCalculator).setOnClickListener(v -> {
            Intent intent = new Intent(HistoryActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });

        findViewById(R.id.navHistory).setOnClickListener(v -> {
            // Already on History page
        });

        findViewById(R.id.navAbout).setOnClickListener(v -> {
            startActivity(new Intent(HistoryActivity.this, AboutActivity.class));
        });

        // Highlight History as the current page
        setNavigationActive(R.id.navHistory);

        loadBills();
    }

    private void loadBills() {

        months.clear();
        costs.clear();
        billIds.clear();

        Cursor cursor = dbHelper.getBillsByYear(selectedYear);

        if (cursor != null) {

            while (cursor.moveToNext()) {

                String month = cursor.getString(
                        cursor.getColumnIndexOrThrow("month"));

                double finalCost = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("final_cost"));

                int id = cursor.getInt(
                        cursor.getColumnIndexOrThrow("id"));

                billIds.add(id);

                months.add(month);

                costs.add(String.format(
                        Locale.US, "RM %.2f", finalCost));
            }

            cursor.close();

            tvYearSummary.setText(
                    months.size() + (months.size() == 1
                            ? " saved bill"
                            : " saved bills")
            );
        }

        if (months.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            listBills.setVisibility(View.GONE);
        } else {

            tvEmpty.setVisibility(View.GONE);
            listBills.setVisibility(View.VISIBLE);

            listBills.setAdapter(new BaseAdapter() {

                @Override
                public int getCount() {
                    return months.size();
                }

                @Override
                public Object getItem(int position) {
                    return months.get(position);
                }

                @Override
                public long getItemId(int position) {
                    return position;
                }

                @Override
                public View getView(int position,
                                    View convertView,
                                    ViewGroup parent) {

                    View row = convertView;

                    if (row == null) {
                        row = LayoutInflater.from(HistoryActivity.this)
                                .inflate(R.layout.item_history,
                                        parent, false);
                    }

                    TextView tvMonth =
                            row.findViewById(R.id.tvItemMonth);

                    TextView tvCost =
                            row.findViewById(R.id.tvItemCost);

                    tvMonth.setText(months.get(position));
                    tvCost.setText(costs.get(position));

                    return row;
                }
            });

            listBills.setOnItemClickListener((parent, view, position, id) -> {

                Intent intent = new Intent(
                        HistoryActivity.this,
                        DetailsActivity.class
                );

                intent.putExtra("BILL_ID", billIds.get(position));

                startActivity(intent);
            });
        }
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

            boolean isActive = navIds[i] == selectedId;
            int color = isActive ? activeColor : inactiveColor;

            ImageView icon = findViewById(iconIds[i]);
            TextView label = findViewById(textIds[i]);

            icon.setColorFilter(color);
            label.setTextColor(color);

            label.setTypeface(null, isActive
                    ? android.graphics.Typeface.BOLD
                    : android.graphics.Typeface.NORMAL);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBills();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}
