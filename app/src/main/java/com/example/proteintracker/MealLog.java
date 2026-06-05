package com.example.proteintracker;

public class MealLog {
    private int id;
    private String foodName;
    private float protein;
    private String time;
    private String date;

    public MealLog(String foodName, float protein, String time, String date) {
        this.foodName = foodName;
        this.protein  = protein;
        this.time     = time;
        this.date     = date;
    }

    public int getId()          { return id; }
    public void setId(int id)   { this.id = id; }
    public String getFoodName() { return foodName; }
    public float getProtein()   { return protein; }
    public String getTime()     { return time; }
    public String getDate()     { return date; }
}
