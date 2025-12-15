package com.gps.workout_data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * Represents a fitness goal with automatic progress tracking
 */
public class FitnessGoal {
    private String id;
    private String title;
    private String description;
    private GoalType goalType;
    private GoalTimeframe timeframe;
    private double targetValue;
    private double currentProgress;
    private LocalDate startDate;
    private LocalDate targetDate;
    private boolean completed;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
    private ExerciseCategory specificCategory; // For CATEGORY_WORKOUTS type
    
    public FitnessGoal() {}
    
    public FitnessGoal(String title, GoalType goalType, double targetValue, 
                      GoalTimeframe timeframe, LocalDate targetDate) {
        this.id = UUID.randomUUID().toString();
        this.title = title;
        this.goalType = goalType;
        this.targetValue = targetValue;
        this.timeframe = timeframe;
        this.startDate = LocalDate.now();
        this.targetDate = targetDate;
        this.currentProgress = 0.0;
        this.completed = false;
        this.createdAt = LocalDateTime.now();
    }
    
    /**
     * Update progress toward the goal
     */
    public void updateProgress(double newProgress) {
        this.currentProgress = newProgress;
        
        // Auto-complete if target is reached
        if (currentProgress >= targetValue && !completed) {
            markAsComplete();
        }
    }
    
    /**
     * Increment progress by a specific amount
     */
    public void incrementProgress(double amount) {
        updateProgress(currentProgress + amount);
    }
    
    /**
     * Mark goal as complete
     */
    public void markAsComplete() {
        this.completed = true;
        this.completedAt = LocalDateTime.now();
    }
    
    /**
     * Get completion percentage
     */
    @JsonIgnore
    public double getCompletionPercentage() {
        if (targetValue == 0) return 0;
        return Math.min((currentProgress / targetValue) * 100, 100);
    }
    
    /**
     * Get days remaining until target date
     */
    @JsonIgnore
    public long getDaysRemaining() {
        if (targetDate == null || completed) return 0;
        LocalDate today = LocalDate.now();
        return ChronoUnit.DAYS.between(today, targetDate);
    }
    
    /**
     * Check if goal is overdue
     */
    @JsonIgnore
    public boolean isOverdue() {
        if (completed || targetDate == null) return false;
        return LocalDate.now().isAfter(targetDate);
    }
    
    /**
     * Get progress status color for UI
     */
    @JsonIgnore
    public String getProgressColor() {
        double percentage = getCompletionPercentage();
        if (percentage >= 80) return "GREEN";
        if (percentage >= 40) return "YELLOW";
        return "RED";
    }
    
    /**
     * Get formatted progress string (e.g., "25/50 workouts")
     */
    @JsonIgnore
    public String getProgressString() {
        return String.format("%.0f/%.0f %s", 
            currentProgress, targetValue, goalType.getUnit());
    }
    
    /**
     * Get duration in days
     */
    @JsonIgnore
    public long getDurationDays() {
        if (startDate == null || targetDate == null) return 0;
        return ChronoUnit.DAYS.between(startDate, targetDate);
    }
    
    // Getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public GoalType getGoalType() { return goalType; }
    public void setGoalType(GoalType goalType) { this.goalType = goalType; }
    
    public GoalTimeframe getTimeframe() { return timeframe; }
    public void setTimeframe(GoalTimeframe timeframe) { this.timeframe = timeframe; }
    
    public double getTargetValue() { return targetValue; }
    public void setTargetValue(double targetValue) { this.targetValue = targetValue; }
    
    public double getCurrentProgress() { return currentProgress; }
    public void setCurrentProgress(double currentProgress) { this.currentProgress = currentProgress; }
    
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    
    public LocalDate getTargetDate() { return targetDate; }
    public void setTargetDate(LocalDate targetDate) { this.targetDate = targetDate; }
    
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
    
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public ExerciseCategory getSpecificCategory() { return specificCategory; }
    public void setSpecificCategory(ExerciseCategory specificCategory) { 
        this.specificCategory = specificCategory; 
    }
}
