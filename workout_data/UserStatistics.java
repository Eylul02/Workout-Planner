package workout_data;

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
    
    public UserStatistics(ExerciseLibrary exerciseLibrary) {
        this.exerciseLibrary = exerciseLibrary;
        this.workoutsByCategory = new HashMap<>();
        this.workoutsByDate = new HashMap<>();
    }
    
    public void recordCompletedWorkout(Workout workout) {
        totalWorkoutsCompleted++;
        lastWorkoutDate = workout.getScheduledDate();
        
        workoutsByDate.merge(workout.getScheduledDate(), 1, Integer::sum);
        
        for (WorkoutExercise we : workout.getExercises()) {
            totalExercisesCompleted += we.getSets();
            totalWeightLifted += we.getWeight() * we.getSets() * we.getReps();
            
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
