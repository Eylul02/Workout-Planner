package com.gps.workout_data;
import java.time.LocalDate;
import java.util.*;

public class UserStatistics {
    private int totalWorkoutsCompleted;
    private int totalWorkoutsCancelled;
    private int totalExercisesCompleted;
    private double totalWeightLifted;
    private int totalMinutesExercised;

    private LocalDate lastWorkoutDate;
    private Map<ExerciseCategory, Integer> workoutsByCategory;
    private Map<LocalDate, Integer> workoutsByDate;
    private ExerciseLibrary exerciseLibrary;

    public UserStatistics() {}
 
    // Recalculates all the statistics at initialization
    public UserStatistics(ExerciseLibrary exerciseLibrary, WorkoutCalendar workoutCalendar) {
        this.workoutsByCategory = new HashMap<>();
        this.workoutsByDate = new HashMap<>();
        this.exerciseLibrary = exerciseLibrary;

        List<Workout> completed = workoutCalendar.getCompletedWorkouts();
        List<Workout> cancelled = workoutCalendar.getCancelledWorkouts();

        completed.stream()
          .forEach(w -> recordCompletedWorkout(w));

        cancelled.stream()
          .forEach(w -> recordCancelledWorkout());
    }
    
    public void recordCompletedWorkout(Workout workout) {
        totalWorkoutsCompleted++;
        lastWorkoutDate = workout.getScheduledDate();
        
        // Increase workout by date counter
        workoutsByDate.merge(workout.getScheduledDate(), 1, Integer::sum);
        
        // For each exercise prescription
        for (WorkoutExercise we : workout.getExercises()) {
            // Count up completed sets
            totalExercisesCompleted += we.getSets();
            // Count up total weight lifted (what if bodyweight??? this metric makes no sense)
            totalWeightLifted += we.getWeight() * we.getSets() * we.getReps();
            
            // Increase workout by category
            Exercise exercise = exerciseLibrary.getExerciseById(we.getExerciseId());
            if (exercise != null) {
                ExerciseCategory category = exercise.getCategory();
                workoutsByCategory.merge(category, 1, Integer::sum);
            }
        }
    }
    
    public void recordCancelledWorkout() {
        totalWorkoutsCancelled++;
    }
    
    public double getCompletionRate() {
        int total = totalWorkoutsCompleted + totalWorkoutsCancelled;
        return total == 0 ? 0 : (double) totalWorkoutsCompleted / total * 100;
    }
    
    // Getters
    public int getTotalWorkoutsCompleted() { return totalWorkoutsCompleted; }
    public int getTotalWorkoutsCancelled() { return totalWorkoutsCancelled; }
    public int getTotalExercisesCompleted() { return totalExercisesCompleted; }
    public double getTotalWeightLifted() { return totalWeightLifted; }
    public int getTotalMinutesExercised() { return totalMinutesExercised; }
    public void setTotalMinutesExercised(int minutes) { this.totalMinutesExercised = minutes; }
    public LocalDate getLastWorkoutDate() { return lastWorkoutDate; }
    public Map<ExerciseCategory, Integer> getWorkoutsByCategory() { return workoutsByCategory; }
    public Map<LocalDate, Integer> getWorkoutsByDate() { return workoutsByDate; }
}
