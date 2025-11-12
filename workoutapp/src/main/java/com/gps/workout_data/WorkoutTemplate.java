package com.gps.workout_data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * A reusable workout template that can be instantiated into scheduled Workouts.
 * Templates define the structure (exercises, sets, reps) without scheduling information.
 * Metadata matches Workout class exactly, minus scheduling/status fields.
 */
public class WorkoutTemplate {
    private String name; // This serves as the unique ID
    private String description;
    private List<WorkoutExercise> exercises;
    private int estimatedDurationMinutes;
    private String notes;
    private LocalDateTime createdAt;

    public WorkoutTemplate() {}

    public WorkoutTemplate(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Template name cannot be null or empty");
        }
        this.name = name;
        this.exercises = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
    }
    
    /**
     * Add an exercise to the template
     */
    public void addExercise(WorkoutExercise exercise) {
        exercise.setOrderIndex(exercises.size());
        exercises.add(exercise);
    }
    
    /**
     * Remove an exercise from the template
     */
    public boolean removeExercise(String exerciseId) {
        boolean removed = exercises.removeIf(we -> we.getExerciseId().equals(exerciseId));
        if (removed) {
            // Reindex remaining exercises
            for (int i = 0; i < exercises.size(); i++) {
                exercises.get(i).setOrderIndex(i);
            }
        }
        return removed;
    }
    
    /**
     * Instantiate this template into a scheduled Workout
     */
    public Workout instantiate(LocalDate scheduledDate) {
        Workout workout = new Workout(this.name, scheduledDate);
        workout.setDescription(this.description);
        workout.setNotes(this.notes);
        workout.setEstimatedDurationMinutes(this.estimatedDurationMinutes);
        
        // Deep copy exercises to avoid shared references
        for (WorkoutExercise templateExercise : this.exercises) {
            WorkoutExercise workoutExercise = new WorkoutExercise(
                templateExercise.getExerciseId(),
                templateExercise.getSets(),
                templateExercise.getReps()
            );
            workoutExercise.setWeight(templateExercise.getWeight());
            workoutExercise.setDurationSeconds(templateExercise.getDurationSeconds());
            workoutExercise.setRestSeconds(templateExercise.getRestSeconds());
            workoutExercise.setNotes(templateExercise.getNotes());
            workout.addExercise(workoutExercise);
        }
        
        return workout;
    }
    
    /**
     * Create a template from an existing workout (useful for saving favorites)
     */
    public static WorkoutTemplate fromWorkout(Workout workout) {
        WorkoutTemplate template = new WorkoutTemplate(workout.getName());
        template.setDescription(workout.getDescription());
        template.setNotes(workout.getNotes());
        template.setEstimatedDurationMinutes(workout.getEstimatedDurationMinutes());
        
        // Copy exercises (without completion data)
        for (WorkoutExercise we : workout.getExercises()) {
            WorkoutExercise templateExercise = new WorkoutExercise(
                we.getExerciseId(),
                we.getSets(),
                we.getReps()
            );
            templateExercise.setWeight(we.getWeight());
            templateExercise.setDurationSeconds(we.getDurationSeconds());
            templateExercise.setRestSeconds(we.getRestSeconds());
            templateExercise.setNotes(we.getNotes());
            template.addExercise(templateExercise);
        }
        
        return template;
    }
    
    // Getters and setters
    public String getName() { return name; }
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Template name cannot be null or empty");
        }
        this.name = name;
    }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { 
        this.description = description;
    }
    
    public List<WorkoutExercise> getExercises() { return exercises; }
    public void setExercises(List<WorkoutExercise> exercises) { 
        this.exercises = exercises;
    }
    
    public int getEstimatedDurationMinutes() { return estimatedDurationMinutes; }
    public void setEstimatedDurationMinutes(int minutes) { 
        this.estimatedDurationMinutes = minutes;
    }
    
    public String getNotes() { return notes; }
    public void setNotes(String notes) { 
        this.notes = notes;
    }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
