package com.gps.workout_controller;

import com.gps.workout_data.AITrainingPlan;
import com.gps.workout_data.MuscleGroup;
import com.gps.workout_data.Workout;
import com.gps.workout_data.WorkoutParameters;
import javafx.scene.control.Alert;
import javafx.application.Platform;
import java.util.List;
import javafx.concurrent.Task;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.DialogPane;

public class TrainingPlanController {
    private final WorkoutCalendarController workoutCalendarController;
    private final AITrainingPlan aiTrainingPlan;

    public TrainingPlanController(WorkoutCalendarController wcController, AITrainingPlan aiTrainingPlan) {
        this.workoutCalendarController = wcController;
        this.aiTrainingPlan = aiTrainingPlan;
    }

    /**
     * Retrieves all muscle groups (for the form).
     */
    public MuscleGroup[] getAllMuscleGroups() {
        return MuscleGroup.values();
    }

    /**
     * This is the method the panel calls.
     * * CRITICAL CHANGE: This code enforces blocking execution on the JavaFX UI Thread
     * by removing the Task/Thread structure. The loading alert is shown before the freeze
     * and closed afterward.
     */
    public void generatePlan(WorkoutParameters params) {
        if (aiTrainingPlan == null) {
            showErrorDialog("Fatal Error", "AI service is not initialized. Is the GOOGLE_API_KEY set?");
            return;
        }

        // 1. Configurar o Alerta de "Loading"
        // Usamos AlertType.NONE para controlar totalmente os botões (remover o OK)
        Alert loadingAlert = new Alert(Alert.AlertType.NONE);
        loadingAlert.setTitle("Generating Plan...");
        loadingAlert.setHeaderText("AI is thinking...");
        loadingAlert.setContentText("Please wait while we build your training plan.");

        // Adicionar o símbolo de "pensar" (Spinner/ProgressIndicator)
        ProgressIndicator spinner = new ProgressIndicator();
        loadingAlert.setGraphic(spinner);

        // Truque: Adicionar um botão "invísivel" ou de Cancelar para o dialog não fechar imediatamente,
        // mas impedir o utilizador de "Aceitar" até acabar.
        loadingAlert.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        // Esconder o botão de fechar para obrigar o utilizador a esperar (opcional, mas recomendado pelo teu pedido)
        DialogPane pane = loadingAlert.getDialogPane();
        pane.lookupButton(ButtonType.CLOSE).setVisible(false);

        // 2. Criar a Tarefa de Background
        Task<List<Workout>> task = new Task<>() {
            @Override
            protected List<Workout> call() throws Exception {
                // O trabalho pesado acontece aqui, fora da thread da UI
                return aiTrainingPlan.generateTrainingPlan(params);
            }
        };

        // 3. Definir o que acontece quando ACABA (Sucesso)
        task.setOnSucceeded(e -> {
            // Fechar o popup forçadamente
            loadingAlert.setResult(ButtonType.CLOSE);
            loadingAlert.close();

            List<Workout> generatedWorkouts = task.getValue();
            if (generatedWorkouts != null && !generatedWorkouts.isEmpty()) {
                for (Workout workout : generatedWorkouts) {
                    workoutCalendarController.addWorkout(workout);
                }
                showSuccessDialog("Success!", generatedWorkouts.size() + " workout plan has been generated and added to the calendar!");
            } else {
                showErrorDialog("Generation Error", "AI returned an empty or invalid plan.");
            }
        });

        // 4. Definir o que acontece se FALHAR
        task.setOnFailed(e -> {
            loadingAlert.setResult(ButtonType.CLOSE);
            loadingAlert.close();

            Throwable exception = task.getException();
            exception.printStackTrace();

            String errorMsg = exception.getMessage();
            if (exception instanceof IllegalStateException) {
                showErrorDialog("Configuration Error", errorMsg);
            } else {
                showErrorDialog("Generation Error", "Could not generate plan: " + errorMsg);
            }
        });

        // 5. Iniciar a Thread e Mostrar o Alerta
        Thread thread = new Thread(task);
        thread.setDaemon(true); // Garante que a thread fecha se a app fechar
        thread.start();

        // showAndWait() bloqueia a janela principal, mas mantém a UI do popup viva (spinner roda)
        loadingAlert.showAndWait();
    }

    /**
     * Displays a non-blocking loading alert and returns the Alert instance.
     * This method runs on the UI thread and forces the display before the freeze.
     */
    private Alert showLoadingAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        // CRITICAL: We use show() to display the alert immediately before the blocking API call.
        alert.show();
        return alert;
    }

    /**
     * Displays a success information dialog after the blocking operation completes.
     */
    private void showSuccessDialog(String title, String message) {
        // Runs the pop-up on the JavaFX main thread (after it is unblocked).
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    private void showErrorDialog(String title, String message) {
        // Runs the pop-up on the JavaFX main thread (after it is unblocked).
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    /**
     * Old test method (now obsolete).
     */
    public void generateAndSavePlan(java.time.LocalDate startDate) {
        // This method was replaced by generatePlan(WorkoutParameters params)
        System.out.println("generateAndSavePlan(startDate) called, but it is obsolete.");
    }
}