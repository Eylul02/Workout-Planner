package com.gps.workout_controller;

import com.gps.workout_data.Workout;
import com.gps.workout_data.WorkoutCalendar;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.time.DayOfWeek;
import com.gps.workout_view.WorkoutCalendarPanel;
import java.util.Optional;

public class WorkoutCalendarController {
    private final WorkoutCalendar workoutCalendar;
    private WorkoutCalendarPanel view;
    private GoalController goalController;

    public WorkoutCalendarController(WorkoutCalendar workoutCalendar) {
        this.workoutCalendar = workoutCalendar;
    }

    public void setGoalController(GoalController goalController) {
        this.goalController = goalController;
    }

    public List<Workout> getWorkoutsForWeek(LocalDate dateInWeek) {
        LocalDate startOfWeek = dateInWeek.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate endOfWeek = dateInWeek.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
        return workoutCalendar.getWorkoutsInRange(startOfWeek, endOfWeek);
    }

    public List<Workout> getCompletedWorkouts() {
        return workoutCalendar.getCompletedWorkouts();
    }

    public List<Workout> getHistoryWorkouts() {
        java.util.List<Workout> history = new java.util.ArrayList<>();
        history.addAll(workoutCalendar.getCompletedWorkouts());
        history.addAll(workoutCalendar.getCancelledWorkouts());
        history.sort(java.util.Comparator.comparing(Workout::getScheduledDate).reversed());
        return history;
    }

    public void addWorkout(Workout workout) {
        workoutCalendar.addWorkout(workout);
        if (view != null) {
            view.refreshView();
        } else {
            System.err.println("Controller: View not defined, cannot update.");
        }
    }

    public void cancelWorkout(Workout workout, String reason) {
        if (workout.getStatus() == com.gps.workout_data.WorkoutStatus.COMPLETED) {
            throw new IllegalStateException("Cannot cancel completed workout");
        }
        workout.cancel(reason);
        notifyUpdate();
    }

    /**
     * Finds the first workout that contains the specified exercise.
     * Used to prevent deletion of exercises that are currently in use.
     */
    public Optional<Workout> findFirstWorkoutUsingExercise(String exerciseId) {
        return workoutCalendar.getAllWorkouts().stream()
                .filter(w -> w.getExercises().stream()
                        .anyMatch(we -> we.getExerciseId().equals(exerciseId)))
                .findFirst();
    }

    /**
     * Clears all workouts from the calendar.
     */
    public void clearAllWorkouts() {
        workoutCalendar.clear();
        notifyUpdate();
    }

    public void setView(WorkoutCalendarPanel view) {
        this.view = view;
    }

    public void notifyUpdate() {
        workoutCalendar.saveToFile();

        if (goalController != null) {
            goalController.updateAllGoalsProgress();
        }

        if (view != null) {
            view.refreshView();
        } else {
            System.err.println("Controller: View not defined, cannot update.");
        }
    }
}