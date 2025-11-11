package com.gps.workout_controller;

import com.gps.workout_data.AITrainingPlan;
import com.gps.workout_data.MuscleGroup;
import com.gps.workout_data.Workout;
import com.gps.workout_data.WorkoutParameters;
import com.gps.workout_data.AITrainingPlan;
import javafx.concurrent.Task;
import javafx.scene.control.Alert;
import javafx.application.Platform; // <-- IMPORTANTE para os pop-ups
import java.time.LocalDate; // <-- Adicionar este
import java.util.List;

public class TrainingPlanController {
    private final WorkoutCalendarController workoutCalendarController;
    private final AITrainingPlan aiTrainingPlan;

    public TrainingPlanController(WorkoutCalendarController wcController, AITrainingPlan aiTrainingPlan) {
        this.workoutCalendarController = wcController;
        this.aiTrainingPlan = aiTrainingPlan;
    }

    /**
     * Obtém todos os grupos musculares (para o formulário).
     */
    public MuscleGroup[] getAllMuscleGroups() {
        return MuscleGroup.values();
    }

    /**
     * Este é o método que o painel chama.
     * Ele inicia a geração do plano num thread separado.
     */
    public void generatePlan(WorkoutParameters params) {
        if (aiTrainingPlan == null) {
            showErrorDialog("Fatal Error", "AI service is not initialized. Is the GOOGLE_API_KEY set?");
            return;
        }

        // Informa o utilizador que algo está a acontecer
        showInfoDialog("Generating Plan...", "Contacting AI. This may take up to 1 minute...");

        // Cria uma "Task" (tarefa) para correr a IA num thread de background
        // Isto impede que a tua UI (JavaFX) congele!
        Task<List<Workout>> generationTask = new Task<>() {
            @Override
            protected List<Workout> call() throws Exception {
                // Esta é a chamada de rede que demora
                System.out.println("A chamar a API Gemini com os parâmetros...");
                return aiTrainingPlan.generateTrainingPlan(params);
            }
        };

        // O que fazer quando a tarefa falha
        generationTask.setOnFailed(e -> {
            Throwable error = generationTask.getException();
            System.err.println("Generation Error" + error.getMessage());
            error.printStackTrace();
            showErrorDialog("Generation Error", "Could not generate plan: " + error.getMessage());
        });

        // O que fazer quando a tarefa tem SUCESSO
        generationTask.setOnSucceeded(e -> {
            List<Workout> generatedWorkouts = generationTask.getValue();
            System.out.println("IA gerou " + generatedWorkouts.size() + " treinos!");

            // Adiciona todos os treinos gerados ao calendário
            for (Workout workout : generatedWorkouts) {
                workoutCalendarController.addWorkout(workout);
            }

            showInfoDialog("Sucess!", "Your training plan with " + generatedWorkouts.size() + " workouts has been generated and added to the calendar!");
        });

        // Inicia a tarefa no thread de background
        new Thread(generationTask).start();
    }

    // --- Métodos Helper para mostrar pop-ups ---

    private void showInfoDialog(String title, String message) {
        // Corre o pop-up no thread principal do JavaFX (mais seguro)
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    private void showErrorDialog(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    /**
     * Método de teste antigo (agora obsoleto).
     */
    public void generateAndSavePlan(LocalDate startDate) {
        // Este método foi substituído por generatePlan(WorkoutParameters params)
        System.out.println("generateAndSavePlan(startDate) foi chamado, mas está obsoleto.");
    }
}
