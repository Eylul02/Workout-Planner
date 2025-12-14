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

    // AC 3: New field to store Personal Records (Key: Exercise ID)
    private Map<String, PersonalRecord> personalRecords;

    public UserStatistics() {
        this.workoutsByCategory = new HashMap<>();
        this.workoutsByDate = new HashMap<>();
        this.personalRecords = new HashMap<>(); // Initialize new field
    }

    public UserStatistics(ExerciseLibrary exerciseLibrary, WorkoutCalendar workoutCalendar) {
        this.workoutsByCategory = new HashMap<>();
        this.workoutsByDate = new HashMap<>();
        this.personalRecords = new HashMap<>(); // Initialize new field
        this.exerciseLibrary = exerciseLibrary;

        List<Workout> completed = workoutCalendar.getCompletedWorkouts();
        List<Workout> cancelled = workoutCalendar.getCancelledWorkouts();

        completed.stream().forEach(this::recordCompletedWorkout);
        cancelled.stream().forEach(w -> recordCancelledWorkout());
    }

    public void recordCompletedWorkout(Workout workout) {
        if (workout.getStatus() != WorkoutStatus.COMPLETED) return;

        totalWorkoutsCompleted++;
        lastWorkoutDate = workout.getScheduledDate();
        LocalDate completionDate = workout.getCompletedAt() != null ? workout.getCompletedAt().toLocalDate() : workout.getScheduledDate();
        totalMinutesExercised += workout.getEstimatedDurationMinutes();
        workoutsByDate.merge(workout.getScheduledDate(), 1, Integer::sum);

        for (WorkoutExercise we : workout.getExercises()) {
            boolean exerciseWasPerformed = false;
            String exerciseId = we.getExerciseId();
            Exercise exercise = exerciseLibrary.getExerciseById(exerciseId);

            // AC 3, 6: Variable to track max weight lifted in this exercise during this workout
            double maxWeightInWorkout = 0.0;

            if (we.getCompletedSets() != null) {
                for (SetCompletion set : we.getCompletedSets()) {
                    totalWeightLifted += set.getWeightUsed() * set.getRepsCompleted();

                    // AC 3, 6: Track max weight for PR check
                    maxWeightInWorkout = Math.max(maxWeightInWorkout, set.getWeightUsed());
                    exerciseWasPerformed = true;
                }
            }

            if (exerciseWasPerformed) {
                totalExercisesCompleted++;
            }

            // AC 3 & 6: Update Personal Records Logic
            if (exercise != null && maxWeightInWorkout > 0) {
                PersonalRecord currentPR = personalRecords.getOrDefault(exerciseId,
                        new PersonalRecord(exerciseId, exercise.getName(), 0.0, null));

                if (maxWeightInWorkout > currentPR.getMaxWeight()) {
                    currentPR.setMaxWeight(maxWeightInWorkout);
                    currentPR.setDateAchieved(completionDate);
                    personalRecords.put(exerciseId, currentPR);
                }
            }

            if (exercise != null) {
                ExerciseCategory category = exercise.getCategory();
                workoutsByCategory.merge(category, 1, Integer::sum);
            }
        }
    }

    public void recalculate(ExerciseLibrary exerciseLibrary, WorkoutCalendar workoutCalendar) {
        this.totalWorkoutsCompleted = 0;
        this.totalWorkoutsCancelled = 0;
        this.totalExercisesCompleted = 0;
        this.totalWeightLifted = 0.0;
        this.totalMinutesExercised = 0;
        this.lastWorkoutDate = null;
        this.workoutsByCategory = new HashMap<>();
        this.workoutsByDate = new HashMap<>();
        this.personalRecords = new HashMap<>(); // AC 3: Reset and recalculate PRs
        this.exerciseLibrary = exerciseLibrary;

        List<Workout> completed = workoutCalendar.getCompletedWorkouts();
        List<Workout> cancelled = workoutCalendar.getCancelledWorkouts();

        completed.stream().forEach(this::recordCompletedWorkout);
        cancelled.stream().forEach(w -> recordCancelledWorkout());
    }

    public void recordCancelledWorkout() {
        totalWorkoutsCancelled++;
    }

    public double getCompletionRate() {
        int total = totalWorkoutsCompleted + totalWorkoutsCancelled;
        return total == 0 ? 0 : (double) totalWorkoutsCompleted / total * 100;
    }

    public int getTotalWorkoutsCompleted() { return totalWorkoutsCompleted; }
    public int getTotalWorkoutsCancelled() { return totalWorkoutsCancelled; }
    public int getTotalExercisesCompleted() { return totalExercisesCompleted; }
    public double getTotalWeightLifted() { return totalWeightLifted; }
    public int getTotalMinutesExercised() { return totalMinutesExercised; }
    public void setTotalMinutesExercised(int minutes) { this.totalMinutesExercised = minutes; }
    public LocalDate getLastWorkoutDate() { return lastWorkoutDate; }
    public Map<ExerciseCategory, Integer> getWorkoutsByCategory() { return workoutsByCategory; }
    public Map<LocalDate, Integer> getWorkoutsByDate() { return workoutsByDate; }

    // AC 3: New Getter
    public Map<String, PersonalRecord> getPersonalRecords() {
        return personalRecords;
    }

    // AC 3: New Setter (for persistence loading)
    public void setPersonalRecords(Map<String, PersonalRecord> personalRecords) {
        this.personalRecords = personalRecords;
    }
}