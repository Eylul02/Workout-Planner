package com.gps.workout_controller;

import com.gps.workout_data.AITrainingPlan;
import com.gps.workout_data.MuscleGroup;
import com.gps.workout_data.Workout;
import com.gps.workout_data.WorkoutParameters;
import javafx.scene.control.Alert;
import javafx.application.Platform;
import java.util.List;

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

        // 1. Show Loading Alert Immediately (This forces the alert to display before the freeze)
        Alert loadingAlert = showLoadingAlert("Generating Plan...", "AI is creating your plan. The application will freeze...");

        System.out.println("AI generation started. UI is now frozen (blocked) as requested...");

        try {
            // **BLOCKING CALL:** This executes the synchronous network request directly on the
            // JavaFX Application Thread, causing the UI to become unresponsive until finished.
            List<Workout> generatedWorkouts = aiTrainingPlan.generateTrainingPlan(params);

            // 2. UNBLOCK & CLOSE ALERT: UI is unblocked after the call returns.
            if (loadingAlert != null) {
                Platform.runLater(() -> loadingAlert.close());
            }

            System.out.println("AI generation complete. UI is unblocked.");

            if (generatedWorkouts != null && !generatedWorkouts.isEmpty()) {
                // Add all generated workouts to the calendar
                for (Workout workout : generatedWorkouts) {
                    workoutCalendarController.addWorkout(workout);
                }
                showSuccessDialog("Success!", generatedWorkouts.size() + " workout plan has been generated and added to the calendar!");
            } else {
                showErrorDialog("Generation Error", "AI returned an empty or invalid plan.");
            }

        } catch (IllegalStateException e) {
            // Handles the GOOGLE_API_KEY not set error
            System.err.println("Configuration Error: " + e.getMessage());
            showErrorDialog("Configuration Error", e.getMessage());

        } catch (Exception e) {
            // Handles API, network, or parsing errors
            System.err.println("Generation Error: " + e.getMessage());
            e.printStackTrace();
            showErrorDialog("Generation Error", "Could not generate plan due to a network or API error: " + e.getMessage());
        }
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