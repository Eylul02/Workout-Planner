package com.gps.workout_controller;

import com.gps.workout_data.Workout;
import com.gps.workout_data.WorkoutCalendar;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.time.DayOfWeek;
import com.gps.workout_view.WorkoutCalendarPanel;

public class WorkoutCalendarController {
    private final WorkoutCalendar workoutCalendar;
    private WorkoutCalendarPanel view;
    private GoalController goalController; // <-- Faltava esta variável

    public WorkoutCalendarController(WorkoutCalendar workoutCalendar) {
        this.workoutCalendar = workoutCalendar;
    }

    // --- ESTE É O MÉTODO QUE FALTA E QUE DÁ O ERRO ---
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

    public void addWorkout(Workout workout) {
        workoutCalendar.addWorkout(workout);
        if (view != null) {
            view.refreshView();
        } else {
            System.err.println("Controller: View not defined, cannot update.");
        }
    }

    public void setView(WorkoutCalendarPanel view) {
        this.view = view;
    }

    public void notifyUpdate() {
        workoutCalendar.saveToFile();

        // Atualiza os objetivos quando um treino é completado
        // (Se não tiveres o GoalController aqui, os objetivos nunca avançam)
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