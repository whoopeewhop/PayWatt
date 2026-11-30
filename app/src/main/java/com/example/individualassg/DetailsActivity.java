package com.example.individualassg;

import android.content.Intent;
import android.os.Bundle;
import android.database.Cursor;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class DetailsActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private int billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);

        // Back arrow navigation
        TextView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);

        billId = getIntent().getIntExtra("BILL_ID", -1);

        if (billId == -1) {
            finish();
            return;
        }

        loadBillDetails();

        Button btnDelete = findViewById(R.id.btnDelete);
        btnDelete.setBackgroundTintList(null);
        btnDelete.setBackgroundResource(R.drawable.bg_button_delete);
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    private void loadBillDetails() {

        Cursor cursor = dbHelper.getBillById(billId);

        if (cursor != null && cursor.moveToFirst()) {

            String month = cursor.getString(
                    cursor.getColumnIndexOrThrow("month"));

            int billingYear = cursor.getInt(
                    cursor.getColumnIndexOrThrow("billing_year"));

            int units = cursor.getInt(
                    cursor.getColumnIndexOrThrow("units"));

            double total = cursor.getDouble(
                    cursor.getColumnIndexOrThrow("total_charges"));

            int rebatePercent = cursor.getInt(
                    cursor.getColumnIndexOrThrow("rebate_percent"));

            double rebateAmount = cursor.getDouble(
                    cursor.getColumnIndexOrThrow("rebate_amount"));

            double finalCost = cursor.getDouble(
                    cursor.getColumnIndexOrThrow("final_cost"));

            ((TextView) findViewById(R.id.tvDetailMonth))
                    .setText(month);

            ((TextView) findViewById(R.id.tvDetailUnits))
                    .setText(units + " kWh");

            ((TextView) findViewById(R.id.tvDetailTotal))
                    .setText(String.format(Locale.US, "RM %.2f", total));

            ((TextView) findViewById(R.id.tvDetailRebate))
                    .setText(String.format(
                            Locale.US, "%d%% (RM %.2f)",
                            rebatePercent, rebateAmount));

            ((TextView) findViewById(R.id.tvDetailFinal))
                    .setText(String.format(
                            Locale.US, "RM %.2f", finalCost));

            // Edit button
            Button btnEdit = findViewById(R.id.btnEdit);

            btnEdit.setOnClickListener(v -> {

                Intent intent = new Intent(
                        DetailsActivity.this,
                        MainActivity.class
                );

                intent.putExtra("EDIT_MODE", true);
                intent.putExtra("BILL_ID", billId);
                intent.putExtra("MONTH", month);
                intent.putExtra("YEAR", billingYear);
                intent.putExtra("UNITS", units);
                intent.putExtra("REBATE", rebatePercent);

                startActivity(intent);
                finish();
            });

        } else {
            Toast.makeText(this,
                    "Bill record not found.",
                    Toast.LENGTH_SHORT).show();
            finish();
        }

        if (cursor != null) {
            cursor.close();
        }
    }

    private void confirmDelete() {

        new android.app.AlertDialog.Builder(this)
                .setTitle("Delete Bill")
                .setMessage("Are you sure you want to delete this record?")
                .setPositiveButton("Delete", (dialog, which) -> {

                    boolean deleted = dbHelper.deleteBill(billId);

                    if (deleted) {
                        Toast.makeText(this,
                                "Bill deleted successfully.",
                                Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this,
                                "Unable to delete bill.",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}
