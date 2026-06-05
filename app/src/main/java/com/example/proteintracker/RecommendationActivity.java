package com.example.proteintracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class RecommendationActivity extends AppCompatActivity {

    private TextView tvDailyProtein, tvDailyCalories, tvMealTip;
    private LinearLayout llFoodList;
    private Button btnStartLogging;

    // FIXED: class-level variables so button click can access them
    private int proteinGoal;
    private int calorieGoal;
    private String userName;
    private String goal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recommendation);

        // Get data passed from BmiResultActivity
        userName       = getIntent().getStringExtra("USER_NAME");
        int age        = getIntent().getIntExtra("AGE", 25);
        float weight   = getIntent().getFloatExtra("WEIGHT", 70);
        float height   = getIntent().getFloatExtra("HEIGHT", 170);
        goal           = getIntent().getStringExtra("GOAL");

        // Bind views
        tvDailyProtein  = findViewById(R.id.tvDailyProtein);
        tvDailyCalories = findViewById(R.id.tvDailyCalories);
        tvMealTip       = findViewById(R.id.tvMealTip);
        llFoodList      = findViewById(R.id.llFoodList);
        btnStartLogging = findViewById(R.id.btnStartLogging);

        // Calculate protein and calories
        float proteinPerKg, calMulti;
        if ("maintain".equals(goal)) {
            proteinPerKg = 1.6f;
            calMulti = 1.0f;
        } else if ("increase".equals(goal)) {
            proteinPerKg = 2.0f;
            calMulti = 1.15f;
        } else {
            proteinPerKg = 2.2f;
            calMulti = 0.85f;
        }

        // Assign to class-level variables (no int/String keyword here)
        proteinGoal = Math.round(proteinPerKg * weight);
        float baseCalories = 22 * weight + 6.25f * height - 5 * age + ("increase".equals(goal) ? 5 : -161);
        calorieGoal = Math.round(baseCalories * calMulti);

        tvDailyProtein.setText(proteinGoal + "g");
        tvDailyCalories.setText(String.valueOf(calorieGoal));

        // Indian food recommendations per goal
        String[][] foods;
        String tip;

        if ("maintain".equals(goal)) {
            foods = new String[][]{
                    {"Chicken breast (100g)",       "31g protein"},
                    {"Paneer (100g)",               "18g protein"},
                    {"Moong dal cooked (150g)",     "14g protein"},
                    {"Eggs (2 large)",              "12g protein"},
                    {"Chana dal cooked (150g)",     "13g protein"},
                    {"Curd / Dahi (200g)",          "12g protein"},
                    {"Rajma cooked (150g)",         "12g protein"},
                    {"Roasted chana (30g)",         "6g protein"},
                    {"Soya chunks (50g dry)",       "25g protein"},
                    {"Toned milk (250ml)",          "8g protein"},
            };
            tip = "Eat 3 balanced meals with a protein source in each. Dal + rice + curd is a great combination. Have roasted chana or a boiled egg as a mid-meal snack.";

        } else if ("increase".equals(goal)) {
            foods = new String[][]{
                    {"Chicken breast (150g)",       "46g protein"},
                    {"Soya chunks (75g dry)",       "37g protein"},
                    {"Paneer (150g)",               "27g protein"},
                    {"Eggs (3 large)",              "18g protein"},
                    {"Moong dal + chana dal (200g)","22g protein"},
                    {"Buffalo milk (500ml)",        "17g protein"},
                    {"Rajma (200g cooked)",         "16g protein"},
                    {"Curd / Dahi (300g)",          "18g protein"},
                    {"Chicken curry (200g)",        "35g protein"},
                    {"Peanuts (50g)",               "13g protein"},
            };
            tip = "Eat every 3-4 hours. Add soya chunks or paneer to sabzis for extra protein. Have milk with a banana post-workout. Dal chawal with extra dal is a budget-friendly bulk meal.";

        } else {
            foods = new String[][]{
                    {"Chicken breast (120g)",       "37g protein"},
                    {"Egg whites (4)",              "14g protein"},
                    {"Low-fat dahi (200g)",         "12g protein"},
                    {"Moong dal (150g cooked)",     "14g protein"},
                    {"Soya chunks (50g dry)",       "25g protein"},
                    {"Fish curry - Rohu (150g)",    "28g protein"},
                    {"Sprouts (100g)",              "9g protein"},
                    {"Chana dal (150g cooked)",     "13g protein"},
                    {"Tofu (150g)",                 "18g protein"},
                    {"Skimmed milk (250ml)",        "9g protein"},
            };
            tip = "Start every meal with dal or protein first before eating roti/rice — this reduces overall calorie intake. Sprouts chaat and boiled chana are great low-calorie high-protein snacks.";
        }

        tvMealTip.setText(tip);
        populateFoodList(foods);

        // FIXED: uses class-level proteinGoal, calorieGoal, userName, goal
        btnStartLogging.setOnClickListener(v -> {
            Intent intent = new Intent(RecommendationActivity.this, LogActivity.class);
            intent.putExtra("USER_NAME", userName);
            intent.putExtra("PROTEIN_GOAL", proteinGoal);
            intent.putExtra("CALORIE_GOAL", calorieGoal);
            intent.putExtra("GOAL", goal);
            startActivity(intent);
        });
    }

    private void populateFoodList(String[][] foods) {
        llFoodList.removeAllViews();
        for (String[] food : foods) {
            View row = getLayoutInflater().inflate(R.layout.item_food, llFoodList, false);
            TextView tvFoodName    = row.findViewById(R.id.tvFoodName);
            TextView tvFoodProtein = row.findViewById(R.id.tvFoodProtein);
            tvFoodName.setText(food[0]);
            tvFoodProtein.setText(food[1]);
            llFoodList.addView(row);
        }
    }
}