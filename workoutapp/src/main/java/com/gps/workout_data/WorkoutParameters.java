package com.gps.workout_data;

import java.time.LocalDate;
import java.util.*;

/**
 * Parameters for generating a workout training plan
 */
public class WorkoutParameters {
    private String fitnessLevel; // "beginner", "intermediate", "advanced"
    private String goal; // "strength", "hypertrophy", "endurance", "weight_loss", "general_fitness"
    private List<String> targetMuscleGroups; // e.g., ["CHEST", "TRICEPS", "SHOULDERS"]
    private int sessionDurationMinutes; // Target duration for each workout session
    private List<String> availableEquipment; // e.g., ["barbell", "dumbbells", "bodyweight"]
    private LocalDate startDate; // Starting date of the training plan
    private int weeklyFrequency; // Number of workouts per week (1-7)
    private int planDurationWeeks; // Total duration of the plan (1-12 weeks)
    private String additionalNotes; // Any additional preferences or restrictions

    // Constructors
    public WorkoutParameters() {}

    public WorkoutParameters(String fitnessLevel, String goal, List<String> targetMuscleGroups, 
                            int sessionDurationMinutes, List<String> availableEquipment, 
                            LocalDate startDate, int weeklyFrequency, int planDurationWeeks) {
        this.fitnessLevel = fitnessLevel;
        this.goal = goal;
        this.targetMuscleGroups = targetMuscleGroups;
        this.sessionDurationMinutes = sessionDurationMinutes;
        this.availableEquipment = availableEquipment;
        this.startDate = startDate;
        this.weeklyFrequency = Math.min(Math.max(weeklyFrequency, 1), 7); // Clamp between 1-7
        this.planDurationWeeks = Math.min(Math.max(planDurationWeeks, 1), 12); // Clamp between 1-12
    }

    // Builder pattern for easy construction
    public static class Builder {
        private WorkoutParameters params = new WorkoutParameters();

        public Builder fitnessLevel(String level) {
            params.fitnessLevel = level;
            return this;
        }

        public Builder goal(String goal) {
            params.goal = goal;
            return this;
        }

        public Builder targetMuscleGroups(List<String> groups) {
            params.targetMuscleGroups = groups;
            return this;
        }

        public Builder sessionDurationMinutes(int duration) {
            params.sessionDurationMinutes = duration;
            return this;
        }

        public Builder availableEquipment(List<String> equipment) {
            params.availableEquipment = equipment;
            return this;
        }

        public Builder startDate(LocalDate date) {
            params.startDate = date;
            return this;
        }

        public Builder weeklyFrequency(int frequency) {
            params.weeklyFrequency = Math.min(Math.max(frequency, 0), 7);
            return this;
        }

        public Builder planDurationWeeks(int weeks) {
            params.planDurationWeeks = Math.min(Math.max(weeks, 0), 12);
            return this;
        }

        public Builder additionalNotes(String notes) {
            params.additionalNotes = notes;
            return this;
        }

        public WorkoutParameters build() {
            // Validate required fields
            if (params.startDate == null) {
                params.startDate = LocalDate.now();
            }
            if (params.weeklyFrequency == 0) {
                params.weeklyFrequency = 3; // Default to 3 times per week
            }
            if (params.planDurationWeeks == 0) {
                params.planDurationWeeks = 4; // Default to 4 weeks
            }
            return params;
        }
    }

    /**
     * Calculate total number of workouts in the plan
     */
    public int getTotalWorkouts() {
        return weeklyFrequency * planDurationWeeks;
    }

    /**
     * Get the end date of the training plan
     */
    public LocalDate getEndDate() {
        return startDate.plusWeeks(planDurationWeeks);
    }

    // Getters and Setters
    public String getFitnessLevel() { 
        return fitnessLevel; 
    }
    
    public void setFitnessLevel(String fitnessLevel) { 
        this.fitnessLevel = fitnessLevel; 
    }

    public String getGoal() { 
        return goal; 
    }
    
    public void setGoal(String goal) { 
        this.goal = goal; 
    }

    public List<String> getTargetMuscleGroups() { 
        return targetMuscleGroups; 
    }
    
    public void setTargetMuscleGroups(List<String> targetMuscleGroups) { 
        this.targetMuscleGroups = targetMuscleGroups; 
    }

    public int getSessionDurationMinutes() { 
        return sessionDurationMinutes; 
    }
    
    public void setSessionDurationMinutes(int sessionDurationMinutes) { 
        this.sessionDurationMinutes = sessionDurationMinutes; 
    }

    public List<String> getAvailableEquipment() { 
        return availableEquipment; 
    }
    
    public void setAvailableEquipment(List<String> availableEquipment) { 
        this.availableEquipment = availableEquipment; 
    }

    public LocalDate getStartDate() { 
        return startDate; 
    }
    
    public void setStartDate(LocalDate startDate) { 
        this.startDate = startDate; 
    }

    public int getWeeklyFrequency() {
        return weeklyFrequency;
    }

    public void setWeeklyFrequency(int weeklyFrequency) {
        this.weeklyFrequency = Math.min(Math.max(weeklyFrequency, 1), 7);
    }

    public int getPlanDurationWeeks() {
        return planDurationWeeks;
    }

    public void setPlanDurationWeeks(int planDurationWeeks) {
        this.planDurationWeeks = Math.min(Math.max(planDurationWeeks, 1), 12);
    }

    public String getAdditionalNotes() { 
        return additionalNotes; 
    }
    
    public void setAdditionalNotes(String additionalNotes) { 
        this.additionalNotes = additionalNotes; 
    }

    @Override
    public String toString() {
        return "WorkoutParameters{" +
                "fitnessLevel='" + fitnessLevel + '\'' +
                ", goal='" + goal + '\'' +
                ", targetMuscleGroups=" + targetMuscleGroups +
                ", sessionDurationMinutes=" + sessionDurationMinutes +
                ", availableEquipment=" + availableEquipment +
                ", startDate=" + startDate +
                ", weeklyFrequency=" + weeklyFrequency +
                ", planDurationWeeks=" + planDurationWeeks +
                ", totalWorkouts=" + getTotalWorkouts() +
                ", additionalNotes='" + additionalNotes + '\'' +
                '}';
    }
}
