package com.gps.workout_controller;

import com.gps.workout_data.MuscleGroup;
import com.gps.workout_controller.WorkoutCalendarController;
import com.gps.workout_data.Workout;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Controller for managing training plan generation and logic.
 * (Placeholder for now, just provides data for the UI)
 */
public class TrainingPlanController {

    private WorkoutCalendarController workoutCalendarController;

    public TrainingPlanController(WorkoutCalendarController wcController) {
        this.workoutCalendarController = wcController;
    }

    public void generateAndSavePlan(LocalDate startDate) {
        // NOTA: A tua UI ainda não pede a hora, por isso vamos usar 10:00 como teste.
        LocalTime testTime = LocalTime.of(10, 0);

        // (No futuro, a IA geraria isto. Por agora, é um treino de teste)
        Workout newWorkout = new Workout("Treino Gerado", startDate, testTime);

        // Adiciona o treino ao calendário
        if (workoutCalendarController != null) {
            workoutCalendarController.addWorkout(newWorkout);
        } else {
            System.err.println("WorkoutCalendarController não foi injetado!");
        }
    }

    /**
     * Gets all available muscle groups.
     * In a real app, this might come from a service or the data layer.
     *
     * @return Array of all MuscleGroup enum values
     */
    public MuscleGroup[] getAllMuscleGroups() {
        return MuscleGroup.values();
    }
}