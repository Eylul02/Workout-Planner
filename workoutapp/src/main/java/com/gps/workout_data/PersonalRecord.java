package com.gps.workout_data;

import java.time.LocalDate;

/**
 * Represents a personal best (PR) for a specific exercise, tracking the max weight lifted.
 * (AC 3: Personal Records)
 */
public class PersonalRecord {
    private String exerciseId;
    private String exerciseName;
    private double maxWeight;
    private LocalDate dateAchieved;

    public PersonalRecord() {}

    public PersonalRecord(String exerciseId, String exerciseName, double maxWeight, LocalDate dateAchieved) {
        this.exerciseId = exerciseId;
        this.exerciseName = exerciseName;
        this.maxWeight = maxWeight;
        this.dateAchieved = dateAchieved;
    }

    // Getters and Setters
    public String getExerciseId() { return exerciseId; }
    public void setExerciseId(String exerciseId) { this.exerciseId = exerciseId; }
    public String getExerciseName() { return exerciseName; }
    public void setExerciseName(String exerciseName) { this.exerciseName = exerciseName; }
    public double getMaxWeight() { return maxWeight; }
    public void setMaxWeight(double maxWeight) { this.maxWeight = maxWeight; }
    public LocalDate getDateAchieved() { return dateAchieved; }
    public void setDateAchieved(LocalDate dateAchieved) { this.dateAchieved = dateAchieved; }
}