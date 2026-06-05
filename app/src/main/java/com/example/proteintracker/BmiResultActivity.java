package com.example.proteintracker;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class BmiResultActivity extends AppCompatActivity {

    private TextView tvBmiValue, tvBmiCategory, tvBmiAdvice, tvBmiSubtitle;
    private CardView cardMaintain, cardIncrease, cardDecrease;
    private Button btnNextGoal;
    private String selectedGoal = null;

    private String userName;
    private int age;
    private float weight, height, bmi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bmi_result);

        userName = getIntent().getStringExtra("USER_NAME");
        age      = getIntent().getIntExtra("AGE", 25);
        weight   = getIntent().getFloatExtra("WEIGHT", 70);
        height   = getIntent().getFloatExtra("HEIGHT", 170);
        bmi      = getIntent().getFloatExtra("BMI", 22);

        tvBmiValue    = findViewById(R.id.tvBmiValue);
        tvBmiCategory = findViewById(R.id.tvBmiCategory);
        tvBmiAdvice   = findViewById(R.id.tvBmiAdvice);
        tvBmiSubtitle = findViewById(R.id.tvBmiSubtitle);
        cardMaintain  = findViewById(R.id.cardMaintain);
        cardIncrease  = findViewById(R.id.cardIncrease);
        cardDecrease  = findViewById(R.id.cardDecrease);
        btnNextGoal   = findViewById(R.id.btnNextGoal);

        displayBmiResult();
        setupGoalCards();

        btnNextGoal.setOnClickListener(v -> {
            if (selectedGoal == null) {
                Toast.makeText(this, "Please select a goal", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(this, RecommendationActivity.class);
            intent.putExtra("USER_NAME", userName);
            intent.putExtra("AGE", age);
            intent.putExtra("WEIGHT", weight);
            intent.putExtra("HEIGHT", height);
            intent.putExtra("BMI", bmi);
            intent.putExtra("GOAL", selectedGoal);
            startActivity(intent);
        });
    }

    private void displayBmiResult() {
        tvBmiSubtitle.setText(userName + ", here are your results:");
        tvBmiValue.setText(String.format("%.1f", bmi));

        String category, advice, colorHex;

        if (bmi < 18.5) {
            category = "Underweight";
            colorHex = "#2196F3";
            advice = "You are underweight. Focus on nutrient-dense foods and increasing overall calorie intake alongside your protein goals.";
        } else if (bmi < 25) {
            category = "Normal";
            colorHex = "#4CAF50";
            advice = "Your BMI is in the healthy range. Focus on maintaining this with balanced nutrition and consistent protein intake.";
        } else if (bmi < 30) {
            category = "Overweight";
            colorHex = "#FF9800";
            advice = "You are slightly overweight. High protein intake helps preserve muscle while in a calorie deficit for fat loss.";
        } else {
            category = "Obese";
            colorHex = "#F44336";
            advice = "Focus on gradual weight loss through a moderate calorie deficit. High protein diet will protect muscle mass during this process.";
        }

        tvBmiCategory.setText(category);
        tvBmiCategory.setTextColor(Color.parseColor(colorHex));
        tvBmiAdvice.setText(advice);
    }

    private void setupGoalCards() {
        View.OnClickListener listener = v -> {
            // Reset all cards back to normal
            cardMaintain.setCardElevation(2);
            cardIncrease.setCardElevation(2);
            cardDecrease.setCardElevation(2);
            cardMaintain.setCardBackgroundColor(Color.parseColor("#FFFFFF"));
            cardIncrease.setCardBackgroundColor(Color.parseColor("#FFFFFF"));
            cardDecrease.setCardBackgroundColor(Color.parseColor("#FFFFFF"));

            // Highlight the selected card
            CardView selected = (CardView) v;
            selected.setCardElevation(8);
            selected.setCardBackgroundColor(Color.parseColor("#F0F0F0"));

            if (v.getId() == R.id.cardMaintain) selectedGoal = "maintain";
            else if (v.getId() == R.id.cardIncrease) selectedGoal = "increase";
            else if (v.getId() == R.id.cardDecrease) selectedGoal = "decrease";

            btnNextGoal.setVisibility(View.VISIBLE);
        };

        cardMaintain.setOnClickListener(listener);
        cardIncrease.setOnClickListener(listener);
        cardDecrease.setOnClickListener(listener);
    }
    }

