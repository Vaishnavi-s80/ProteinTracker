# Protein Tracker — Android Studio Java Project

A complete Android app that tracks daily protein intake with BMI calculation,
personalized goals, food recommendations, and a daily meal log.

---

## App Flow

WelcomeActivity → ProfileActivity → BmiResultActivity → RecommendationActivity → LogActivity

---

## File Structure

```
ProteinTracker/
├── build.gradle                          ← Project-level Gradle
├── settings.gradle
└── app/
    ├── build.gradle                      ← App-level Gradle (dependencies here)
    └── src/main/
        ├── AndroidManifest.xml           ← All activities registered here
        ├── java/com/example/proteintracker/
        │   ├── WelcomeActivity.java      ← Screen 1: Enter name
        │   ├── ProfileActivity.java      ← Screen 2: Age, weight, height
        │   ├── BmiResultActivity.java    ← Screen 3: BMI result + goal choice
        │   ├── RecommendationActivity.java ← Screen 4: Protein plan + food list
        │   ├── LogActivity.java          ← Screen 5: Daily log + history tabs
        │   ├── DatabaseHelper.java       ← SQLite database operations
        │   ├── MealLog.java              ← Data model
        │   └── MealLogAdapter.java       ← RecyclerView adapter
        └── res/
            ├── layout/
            │   ├── activity_welcome.xml
            │   ├── activity_profile.xml
            │   ├── activity_bmi_result.xml
            │   ├── activity_recommendation.xml
            │   ├── activity_log.xml
            │   ├── item_food.xml         ← Food list row
            │   ├── item_meal_log.xml     ← Meal log RecyclerView row
            │   └── item_history.xml     ← History day card
            ├── drawable/
            │   ├── btn_primary.xml       ← Black rounded button
            │   ├── input_background.xml  ← Input field style
            │   ├── metric_box.xml        ← Gray stat box
            │   ├── badge_background.xml  ← Protein label badge
            │   ├── tab_selected.xml      ← Active tab style
            │   ├── tab_unselected.xml    ← Inactive tab style
            │   ├── progress_bar_drawable.xml ← Custom progress bar
            │   ├── card_goal_selected.xml ← Highlighted goal card
            │   └── divider_line.xml      ← Separator line
            └── values/
                ├── colors.xml
                ├── strings.xml
                └── styles.xml
```

---

## Setup Steps in Android Studio

### Step 1 — Create a new project
1. Open Android Studio → **New Project**
2. Choose **Empty Activity**
3. Set:
   - **Name**: ProteinTracker
   - **Package**: com.example.proteintracker
   - **Language**: Java
   - **Min SDK**: API 21 (Android 5.0)
4. Click **Finish**

### Step 2 — Add all files
Copy each file from this project into the matching path in Android Studio.
You can use File Explorer or drag-and-drop into the Project panel.

### Step 3 — Sync Gradle
Open `app/build.gradle` and make sure these dependencies are present:
```groovy
implementation 'androidx.appcompat:appcompat:1.6.1'
implementation 'com.google.android.material:material:1.11.0'
implementation 'androidx.cardview:cardview:1.0.0'
implementation 'androidx.recyclerview:recyclerview:1.3.2'
implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
```
Then click **Sync Now** in the banner that appears.

### Step 4 — Run
Connect your Android phone (enable USB debugging) or launch an emulator,
then click the **Run** ▶ button.

---

## Features

| Feature | Details |
|---|---|
| Name entry | First screen with name saved and shown throughout |
| BMI Calculator | Uses weight (kg) and height (cm), categorizes result |
| BMI Categories | Underweight / Normal / Overweight / Obese with color coding |
| Goal Selection | Maintain / Increase (Bulk) / Decrease (Cut) |
| Protein Target | Calculated from weight × protein multiplier per goal |
| Calorie Estimate | Mifflin-St Jeor formula adjusted per goal |
| Food List | 6 recommended high-protein foods per goal |
| Meal Tip | Timing and strategy advice per goal |
| Daily Logging | Add food + protein amount, see running total |
| Progress Bar | Visual fill showing % of daily goal reached |
| Delete Entry | Swipe or tap delete icon to remove a logged meal |
| History Tab | Past days with total protein and progress bar |
| SQLite Storage | All meal logs saved to device, persists between app sessions |

---

## Protein Calculation Logic

| Goal | Protein per kg | Calorie multiplier |
|---|---|---|
| Maintain | 1.6g | ×1.0 |
| Increase (Bulk) | 2.0g | ×1.15 |
| Decrease (Cut) | 2.2g | ×0.85 |

Base calories use the Mifflin-St Jeor formula:
`BMR = (22 × weight) + (6.25 × height) − (5 × age) ± constant`

---

## Extending the App

- **SharedPreferences**: Save the user's name and goal so they don't re-enter every time
- **Notifications**: Use WorkManager to send a daily reminder to log meals
- **Charts**: Add MPAndroidChart library for weekly protein trend graphs
- **Camera / Barcode**: Integrate a barcode scanner to auto-fill food data
- **Export**: Let users export their log as a CSV file
