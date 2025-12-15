package com.gps.workout_data;

/**
 * Enum representing different types of measurable fitness goals
 */
public enum GoalType {
    WORKOUT_COUNT("Complete Workouts", "workouts"),
    TOTAL_DISTANCE("Total Distance", "km"),
    TOTAL_WEIGHT("Total Weight Lifted", "kg"),
    WORKOUT_STREAK("Workout Streak", "days"),
    TOTAL_DURATION("Total Exercise Time", "minutes"),
    CATEGORY_WORKOUTS("Category-Specific Workouts", "workouts");
    
    private final String displayName;
    private final String unit;
    
    GoalType(String displayName, String unit) {
        this.displayName = displayName;
        this.unit = unit;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getUnit() {
        return unit;
    }
}
