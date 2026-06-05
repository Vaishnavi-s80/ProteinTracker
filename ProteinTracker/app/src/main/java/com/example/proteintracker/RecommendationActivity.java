package com.example.proteintracker;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class RecommendationActivity extends AppCompatActivity {

    private TextView tvDailyProtein, tvDailyCalories, tvMealTip;
    private LinearLayout llFoodList;
    private Button btnStartLogging;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recommendation);

        String userName = getIntent().getStringExtra("USER_NAME");
        int age         = getIntent().getIntExtra("AGE", 25);
        float weight    = getIntent().getFloatExtra("WEIGHT", 70);
        float height    = getIntent().getFloatExtra("HEIGHT", 170);
        String goal     = getIntent().getStringExtra("GOAL");

        tvDailyProtein  = findViewById(R.id.tvDailyProtein);
        tvDailyCalories = findViewById(R.id.tvDailyCalories);
        tvMealTip       = findViewById(R.id.tvMealTip);
        llFoodList      = findViewById(R.id.llFoodList);
        btnStartLogging = findViewById(R.id.btnStartLogging);

        // Calculate protein and calories
        float proteinPerKg, calMulti;
        if ("maintain".equals(goal))      { proteinPerKg = 1.6f; calMulti = 1.0f; }
        else if ("increase".equals(goal)) { proteinPerKg = 2.0f; calMulti = 1.15f; }
        else                              { proteinPerKg = 2.2f; calMulti = 0.85f; }

        int protein  = Math.round(proteinPerKg * weight);
        float baseCalories = 22 * weight + 6.25f * height - 5 * age + ("increase".equals(goal) ? 5 : -161);
        int calories = Math.round(baseCalories * calMulti);

        tvDailyProtein.setText(protein + "g");
        tvDailyCalories.setText(String.valueOf(calories));

        // Food recommendations
        String[][] foods;
        String tip;
        if ("maintain".equals(goal)) {
            foods = new String[][]{
                {"Chicken breast (100g)", "31g protein"},
                {"Eggs (2 large)", "12g protein"},
                {"Greek yogurt (200g)", "20g protein"},
                {"Lentils cooked (150g)", "14g protein"},
                {"Paneer (100g)", "18g protein"},
                {"Tuna (100g)", "29g protein"},
            };
            tip = "Spread protein evenly across 3–4 meals. Aim for 25–35g per meal. Include a protein source with every meal and snack.";
        } else if ("increase".equals(goal)) {
            foods = new String[][]{
                {"Chicken breast (150g)", "46g protein"},
                {"Eggs (3 large)", "18g protein"},
                {"Whey protein shake", "25g protein"},
                {"Salmon (150g)", "35g protein"},
                {"Cottage cheese (200g)", "22g protein"},
                {"Milk (500ml)", "17g protein"},
            };
            tip = "Eat protein every 3–4 hours. Have a protein-rich meal within 30 min after workout. A bedtime protein snack helps overnight muscle synthesis.";
        } else {
            foods = new String[][]{
                {"Chicken breast (120g)", "37g protein"},
                {"Egg whites (3)", "10g protein"},
                {"Greek yogurt (100g)", "10g protein"},
                {"Tuna (100g)", "29g protein"},
                {"Tofu (150g)", "18g protein"},
                {"Shrimp (100g)", "24g protein"},
            };
            tip = "High protein keeps you full during a calorie deficit. Prioritize lean sources. Start meals with protein to reduce overall calorie intake naturally.";
        }

        tvMealTip.setText(tip);
        populateFoodList(foods);

        btnStartLogging.setOnClickListener(v -> {
            Intent intent = new Intent(this, LogActivity.class);
            intent.putExtra("USER_NAME", userName);
            intent.putExtra("PROTEIN_GOAL", protein);
            intent.putExtra("CALORIE_GOAL", calories);
            intent.putExtra("GOAL", goal);
            startActivity(intent);
        });
    }

    private void populateFoodList(String[][] foods) {
        llFoodList.removeAllViews();
        for (String[] food : foods) {
            // Inflate a food row view dynamically
            android.view.View row = getLayoutInflater().inflate(R.layout.item_food, llFoodList, false);
            TextView tvFoodName   = row.findViewById(R.id.tvFoodName);
            TextView tvFoodProtein = row.findViewById(R.id.tvFoodProtein);
            tvFoodName.setText(food[0]);
            tvFoodProtein.setText(food[1]);
            llFoodList.addView(row);
        }
    }
}
