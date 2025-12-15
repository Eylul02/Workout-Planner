package com.gps.workout_data;

import java.time.LocalDateTime;

public class SetCompletion {
    private int setNumber;
    private int repsCompleted;
    private double weightUsed;
    private int durationSeconds; // AC 2: New field for duration
    private LocalDateTime completedAt;

    public SetCompletion() {}

    public SetCompletion(int setNumber, int repsCompleted) {
        this(setNumber, repsCompleted, 0.0, 0);
    }

    public SetCompletion(int setNumber, int repsCompleted, double weightUsed) {
        this(setNumber, repsCompleted, weightUsed, 0);
    }

    // New constructor with durationSeconds (main constructor)
    public SetCompletion(int setNumber, int repsCompleted, double weightUsed, int durationSeconds) {
        this.setNumber = setNumber;
        this.repsCompleted = repsCompleted;
        this.weightUsed = weightUsed;
        this.durationSeconds = durationSeconds;
        this.completedAt = LocalDateTime.now();
    }

    // Getters and setters
    public int getSetNumber() { return setNumber; }
    public void setSetNumber(int setNumber) { this.setNumber = setNumber; }
    public int getRepsCompleted() { return repsCompleted; }
    public void setRepsCompleted(int repsCompleted) { this.repsCompleted = repsCompleted; }
    public double getWeightUsed() { return weightUsed; }
    public void setWeightUsed(double weightUsed) { this.weightUsed = weightUsed; }
    public int getDurationSeconds() { return durationSeconds; } // New getter
    public void setDurationSeconds(int durationSeconds) { this.durationSeconds = durationSeconds; } // New setter
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
}