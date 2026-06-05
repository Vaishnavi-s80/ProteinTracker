package com.example.proteintracker;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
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
    private LinearLayout llTodayView, llHistoryView, llHistoryList;

    private DatabaseHelper dbHelper;
    private MealLogAdapter adapter;
    private List<MealLog> todayLogs;

    private int proteinGoal;
    private String todayDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_log);

        proteinGoal = getIntent().getIntExtra("PROTEIN_GOAL", 100);
        String userName = getIntent().getStringExtra("USER_NAME");

        todayDate = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());

        dbHelper = new DatabaseHelper(this);

        // Bind views
        tvConsumed       = findViewById(R.id.tvConsumed);
        tvRemaining      = findViewById(R.id.tvRemaining);
        tvProgressPct    = findViewById(R.id.tvProgressPct);
        tvProteinGoalLabel = findViewById(R.id.tvProteinGoalLabel);
        progressBar      = findViewById(R.id.progressBar);
        etFoodName       = findViewById(R.id.etFoodName);
        etProteinAmount  = findViewById(R.id.etProteinAmount);
        btnAddLog        = findViewById(R.id.btnAddLog);
        btnTabToday      = findViewById(R.id.btnTabToday);
        btnTabHistory    = findViewById(R.id.btnTabHistory);
        rvTodayLogs      = findViewById(R.id.rvTodayLogs);
        llTodayView      = findViewById(R.id.llTodayView);
        llHistoryView    = findViewById(R.id.llHistoryView);
        llHistoryList    = findViewById(R.id.llHistoryList);

        tvProteinGoalLabel.setText("Daily goal: " + proteinGoal + "g protein");

        // Setup RecyclerView
        todayLogs = dbHelper.getLogsByDate(todayDate);
        adapter = new MealLogAdapter(todayLogs, (log, position) -> {
            dbHelper.deleteLog(log.getId());
            adapter.removeItem(position);
            updateProgressUI();
        });
        rvTodayLogs.setLayoutManager(new LinearLayoutManager(this));
        rvTodayLogs.setAdapter(adapter);

        updateProgressUI();

        btnAddLog.setOnClickListener(v -> addMealLog());

        btnTabToday.setOnClickListener(v -> switchTab(true));
        btnTabHistory.setOnClickListener(v -> switchTab(false));
    }

    private void addMealLog() {
        String food = etFoodName.getText().toString().trim();
        String protStr = etProteinAmount.getText().toString().trim();

        if (TextUtils.isEmpty(food) || TextUtils.isEmpty(protStr)) {
            Toast.makeText(this, "Enter food name and protein amount", Toast.LENGTH_SHORT).show();
            return;
        }

        float protein = Float.parseFloat(protStr);
        String time = new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());

        MealLog log = new MealLog(food, protein, time, todayDate);
        long id = dbHelper.insertLog(log);
        log.setId((int) id);

        todayLogs.add(0, log);
        adapter.notifyItemInserted(0);
        rvTodayLogs.scrollToPosition(0);

        etFoodName.setText("");
        etProteinAmount.setText("");
        updateProgressUI();
    }

    private void updateProgressUI() {
        float total = 0;
        for (MealLog l : todayLogs) total += l.getProtein();

        int pct = (int) Math.min(100, (total / proteinGoal) * 100);
        float remaining = Math.max(0, proteinGoal - total);

        tvConsumed.setText(String.format("%.0fg", total));
        tvRemaining.setText(String.format("%.0fg", remaining));
        progressBar.setProgress(pct);
        tvProgressPct.setText(pct + "% of daily goal");
    }

    private void switchTab(boolean showToday) {
        llTodayView.setVisibility(showToday ? View.VISIBLE : View.GONE);
        llHistoryView.setVisibility(showToday ? View.GONE : View.VISIBLE);
        btnTabToday.setSelected(showToday);
        btnTabHistory.setSelected(!showToday);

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
            llHistoryList.addView(empty);
            return;
        }

        for (String date : dates) {
            float totalProt = dbHelper.getTotalProteinByDate(date);
            int pct = (int) Math.min(100, (totalProt / proteinGoal) * 100);

            View historyRow = getLayoutInflater().inflate(R.layout.item_history, llHistoryList, false);
            TextView tvDate  = historyRow.findViewById(R.id.tvHistoryDate);
            TextView tvTotal = historyRow.findViewById(R.id.tvHistoryTotal);
            ProgressBar pb   = historyRow.findViewById(R.id.pbHistory);
            TextView tvPct   = historyRow.findViewById(R.id.tvHistoryPct);

            tvDate.setText(date);
            tvTotal.setText(String.format("%.0fg / %dg", totalProt, proteinGoal));
            pb.setProgress(pct);
            tvPct.setText(pct + "% of goal");

            llHistoryList.addView(historyRow);
        }
    }
}
