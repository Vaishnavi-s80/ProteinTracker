package com.example.proteintracker;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    private EditText etAge, etWeight, etHeight;
    private Button btnCalculate;
    private TextView tvGreet;
    private String userName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        userName = getIntent().getStringExtra("USER_NAME");

        tvGreet    = findViewById(R.id.tvGreet);
        etAge      = findViewById(R.id.etAge);
        etWeight   = findViewById(R.id.etWeight);
        etHeight   = findViewById(R.id.etHeight);
        btnCalculate = findViewById(R.id.btnCalculate);

        tvGreet.setText("Hi, " + userName + "!");

        btnCalculate.setOnClickListener(v -> {
            String ageStr    = etAge.getText().toString().trim();
            String weightStr = etWeight.getText().toString().trim();
            String heightStr = etHeight.getText().toString().trim();

            if (TextUtils.isEmpty(ageStr) || TextUtils.isEmpty(weightStr) || TextUtils.isEmpty(heightStr)) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            int age      = Integer.parseInt(ageStr);
            float weight = Float.parseFloat(weightStr);
            float height = Float.parseFloat(heightStr);

            if (age < 10 || age > 100) { Toast.makeText(this, "Enter valid age (10-100)", Toast.LENGTH_SHORT).show(); return; }
            if (weight < 20 || weight > 300) { Toast.makeText(this, "Enter valid weight (20-300 kg)", Toast.LENGTH_SHORT).show(); return; }
            if (height < 100 || height > 250) { Toast.makeText(this, "Enter valid height (100-250 cm)", Toast.LENGTH_SHORT).show(); return; }

            float bmi = weight / (float) Math.pow(height / 100.0, 2);

            Intent intent = new Intent(this, BmiResultActivity.class);
            intent.putExtra("USER_NAME", userName);
            intent.putExtra("AGE", age);
            intent.putExtra("WEIGHT", weight);
            intent.putExtra("HEIGHT", height);
            intent.putExtra("BMI", bmi);
            startActivity(intent);
        });
    }
}
