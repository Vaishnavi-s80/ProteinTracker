package com.example.proteintracker;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class LogActivity extends AppCompatActivity {

    private TextView tvConsumed, tvRemaining, tvProgressPct, tvProteinGoalLabel;
    private ProgressBar progressBar;
    private EditText etFoodName, etProteinAmount;
    private Button btnAddLog, btnTabToday, btnTabHistory;
    private RecyclerView rvTodayLogs;

    // FIXED: ScrollView instead of LinearLayout
    private ScrollView llTodayView, llHistoryView;
    private LinearLayout llHistoryList;

    private DatabaseHelper dbHelper;
    private MealLogAdapter adapter;
    private List<MealLog> todayLogs;

    private int proteinGoal;
    private String todayDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_log);

        // Get intent data
        proteinGoal = getIntent().getIntExtra("PROTEIN_GOAL", 100);
        String userName = getIntent().getStringExtra("USER_NAME");
        if (userName == null) userName = "User";

        // Today's date
        todayDate = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());

        // Init database
        dbHelper = new DatabaseHelper(this);

        // Bind views
        tvConsumed         = findViewById(R.id.tvConsumed);
        tvRemaining        = findViewById(R.id.tvRemaining);
        tvProgressPct      = findViewById(R.id.tvProgressPct);
        tvProteinGoalLabel = findViewById(R.id.tvProteinGoalLabel);
        progressBar        = findViewById(R.id.progressBar);
        etFoodName         = findViewById(R.id.etFoodName);
        etProteinAmount    = findViewById(R.id.etProteinAmount);
        btnAddLog          = findViewById(R.id.btnAddLog);
        btnTabToday        = findViewById(R.id.btnTabToday);
        btnTabHistory      = findViewById(R.id.btnTabHistory);
        rvTodayLogs        = findViewById(R.id.rvTodayLogs);
        llTodayView        = findViewById(R.id.llTodayView);
        llHistoryView      = findViewById(R.id.llHistoryView);
        llHistoryList      = findViewById(R.id.llHistoryList);

        // Set goal label
        tvProteinGoalLabel.setText("Daily goal: " + proteinGoal + "g protein");

        // Setup RecyclerView
        todayLogs = dbHelper.getLogsByDate(todayDate);
        adapter = new MealLogAdapter(todayLogs, (log, position) -> {
            dbHelper.deleteLog(log.getId());
            adapter.removeItem(position);
            updateProgressUI();
            Toast.makeText(this, "Entry removed", Toast.LENGTH_SHORT).show();
        });
        rvTodayLogs.setLayoutManager(new LinearLayoutManager(this));
        rvTodayLogs.setAdapter(adapter);

        // Update progress
        updateProgressUI();

        // Button listeners
        btnAddLog.setOnClickListener(v -> addMealLog());
        btnTabToday.setOnClickListener(v -> switchTab(true));
        btnTabHistory.setOnClickListener(v -> switchTab(false));
    }

    private void addMealLog() {
        String food = etFoodName.getText().toString().trim();
        String protStr = etProteinAmount.getText().toString().trim();

        // Validate food name
        if (TextUtils.isEmpty(food)) {
            Toast.makeText(this, "Please enter food name", Toast.LENGTH_SHORT).show();
            etFoodName.requestFocus();
            return;
        }

        // Validate protein amount
        if (TextUtils.isEmpty(protStr)) {
            Toast.makeText(this, "Please enter protein amount", Toast.LENGTH_SHORT).show();
            etProteinAmount.requestFocus();
            return;
        }

        // Parse protein safely
        float protein;
        try {
            protein = Float.parseFloat(protStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid protein amount", Toast.LENGTH_SHORT).show();
            return;
        }

        if (protein <= 0) {
            Toast.makeText(this, "Protein must be greater than 0", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create and save log entry
        String time = new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());
        MealLog log = new MealLog(food, protein, time, todayDate);
        long id = dbHelper.insertLog(log);

        if (id == -1) {
            Toast.makeText(this, "Failed to save. Try again.", Toast.LENGTH_SHORT).show();
            return;
        }

        log.setId((int) id);

        // Add to top of list
        todayLogs.add(0, log);
        adapter.notifyItemInserted(0);
        rvTodayLogs.scrollToPosition(0);

        // Clear fields
        etFoodName.setText("");
        etProteinAmount.setText("");

        // Hide keyboard
        android.view.inputmethod.InputMethodManager imm =
                (android.view.inputmethod.InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(etProteinAmount.getWindowToken(), 0);
        }

        // Update progress bar
        updateProgressUI();

        Toast.makeText(this, food + " added!", Toast.LENGTH_SHORT).show();
    }

    private void updateProgressUI() {
        float total = 0;
        for (MealLog l : todayLogs) total += l.getProtein();

        int pct = (proteinGoal > 0)
                ? (int) Math.min(100, (total / proteinGoal) * 100)
                : 0;
        float remaining = Math.max(0, proteinGoal - total);

        tvConsumed.setText(String.format("%.0fg", total));
        tvRemaining.setText(String.format("%.0fg", remaining));
        progressBar.setProgress(pct);
        tvProgressPct.setText(pct + "% of daily goal (" + proteinGoal + "g)");
    }

    private void switchTab(boolean showToday) {
        llTodayView.setVisibility(showToday ? View.VISIBLE : View.GONE);
        llHistoryView.setVisibility(showToday ? View.GONE : View.VISIBLE);

        if (showToday) {
            btnTabToday.setBackgroundResource(R.drawable.tab_selected);
            btnTabToday.setTextColor(getResources().getColor(android.R.color.white));
            btnTabHistory.setBackgroundResource(R.drawable.tab_unselected);
            btnTabHistory.setTextColor(getResources().getColor(android.R.color.black));
        } else {
            btnTabHistory.setBackgroundResource(R.drawable.tab_selected);
            btnTabHistory.setTextColor(getResources().getColor(android.R.color.white));
            btnTabToday.setBackgroundResource(R.drawable.tab_unselected);
            btnTabToday.setTextColor(getResources().getColor(android.R.color.black));
            loadHistory();
        }
    }

    private void loadHistory() {
        llHistoryList.removeAllViews();
        List<String> dates = dbHelper.getDistinctDates();

        if (dates.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No history yet. Start logging today!");
            empty.setTextSize(14);
            empty.setPadding(16, 32, 16, 16);
            empty.setTextColor(getResources().getColor(android.R.color.darker_gray));
            llHistoryList.addView(empty);
            return;
        }

        for (String date : dates) {
            float totalProt = dbHelper.getTotalProteinByDate(date);
            int pct = (proteinGoal > 0)
                    ? (int) Math.min(100, (totalProt / proteinGoal) * 100)
                    : 0;

            View historyRow = getLayoutInflater().inflate(
                    R.layout.item_history, llHistoryList, false);

            TextView tvDate  = historyRow.findViewById(R.id.tvHistoryDate);
            TextView tvTotal = historyRow.findViewById(R.id.tvHistoryTotal);
            ProgressBar pb   = historyRow.findViewById(R.id.pbHistory);
            TextView tvPct   = historyRow.findViewById(R.id.tvHistoryPct);

            tvDate.setText(date);
            tvTotal.setText(String.format("%.0fg / %dg protein", totalProt, proteinGoal));
            pb.setProgress(pct);
            tvPct.setText(pct + "% of goal" + (pct >= 100 ? " — Goal reached!" : ""));

            llHistoryList.addView(historyRow);
        }
    }
}