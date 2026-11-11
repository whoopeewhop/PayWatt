package com.example.individualassg;

import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.view.View;
import android.view.ViewGroup;
import android.view.LayoutInflater;

import androidx.appcompat.app.AppCompatActivity;

public class HistoryActivity extends AppCompatActivity {

    ListView listBills;
    TextView tvEmpty;

    String[] months = {
            "January", "February", "March"
    };

    String[] costs = {
            "RM 45.60", "RM 62.30", "RM 38.90"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        listBills = findViewById(R.id.listBills);
        tvEmpty = findViewById(R.id.tvEmpty);

        listBills.setAdapter(new BaseAdapter() {

            @Override
            public int getCount() {
                return months.length;
            }

            @Override
            public Object getItem(int position) {
                return months[position];
            }

            @Override
            public long getItemId(int position) {
                return position;
            }

            @Override
            public View getView(int position, View convertView,
                                ViewGroup parent) {

                View row = LayoutInflater.from(HistoryActivity.this)
                        .inflate(R.layout.item_history, parent, false);

                TextView tvMonth = row.findViewById(R.id.tvItemMonth);
                TextView tvCost = row.findViewById(R.id.tvItemCost);

                tvMonth.setText(months[position]);
                tvCost.setText(costs[position]);

                return row;
            }
        });

        tvEmpty.setVisibility(months.length == 0 ? View.VISIBLE : View.GONE);
    }
}
