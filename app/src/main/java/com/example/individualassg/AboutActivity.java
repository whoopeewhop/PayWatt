
package com.example.individualassg;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        // Open How to Use page
        findViewById(R.id.btnHowToUse).setOnClickListener(v -> {
            Intent intent = new Intent(AboutActivity.this, HowToUseActivity.class);
            startActivity(intent);
        });

        // Bottom navigation
        findViewById(R.id.navCalculator).setOnClickListener(v -> {
            Intent intent = new Intent(AboutActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });

        findViewById(R.id.navHistory).setOnClickListener(v -> {
            Intent intent = new Intent(AboutActivity.this, HistoryActivity.class);
            startActivity(intent);
            finish();
        });

        findViewById(R.id.navAbout).setOnClickListener(v -> {
            // Already on About page
        });

        // Highlight About as the current page
        setNavigationActive(R.id.navAbout);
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
}
