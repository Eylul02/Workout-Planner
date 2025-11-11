package com.gps.app;

import com.gps.workout_controller.ExerciseLibraryController;
import com.gps.workout_controller.WorkoutCalendarController;
import com.gps.workout_controller.TrainingPlanController;
import com.gps.workout_view.WorkoutApp;
import javafx.application.Application;
import com.gps.workout_data.AITrainingPlan;
import com.gps.workout_data.ExerciseLibrary;

/**
 * Main application entry point
 * Initializes all controllers and launches the JavaFX application
 */
public class App {

    // Controllers - initialized once and shared across the application
    private static ExerciseLibraryController exerciseLibraryController;
    private static WorkoutCalendarController workoutCalendarController;
    private static TrainingPlanController trainingPlanController;
    // Add more controllers as needed:
    // private static WorkoutController workoutController;
    // private static TrainingPlanController trainingPlanController;
    // private static ProgressController progressController;

    public static void main(String[] args) {
        // Initialize all controllers before launching UI
        initializeControllers();

        // Launch JavaFX application
        Application.launch(WorkoutApp.class, args);
    }

    /**
     * Initialize all controllers
     * This is the single source of truth for controller instances
     */
    private static void initializeControllers() {
        System.out.println("Initializing controllers...");

        // 1. O ExerciseLibrary é necessário para a IA
        ExerciseLibrary exerciseLibrary = new ExerciseLibrary(); 
        exerciseLibraryController = new ExerciseLibraryController(exerciseLibrary);

        // 2. O Calendário
        workoutCalendarController = new WorkoutCalendarController("defaultUser");

        trainingPlanController = new TrainingPlanController(
                  workoutCalendarController,
                  new AITrainingPlan(exerciseLibrary)
        );

        // TODO: add other controllers

        System.out.println("Controllers initialized successfully.");
    }

    // Getter methods for controllers - accessed by WorkoutApp

    public static ExerciseLibraryController getExerciseLibraryController() {
        if (exerciseLibraryController == null) {
            throw new IllegalStateException("Controllers not initialized. Call initializeControllers() first.");
        }
        return exerciseLibraryController;
    }

    public static WorkoutCalendarController getWorkoutCalendarController() {
        if (workoutCalendarController == null) {
            throw new IllegalStateException("Controllers not initialized.");
        }
        return workoutCalendarController;
    }

    public static TrainingPlanController getTrainingPlanController() {
        if (trainingPlanController == null) {
            throw new IllegalStateException("Controllers not initialized.");
        }
        return trainingPlanController;
    }

    // Add getters for other controllers as you create them:
    /*
    public static WorkoutController getWorkoutController() {
        if (workoutController == null) {
            throw new IllegalStateException("Controllers not initialized.");
        }
        return workoutController;
    }

    public static TrainingPlanController getTrainingPlanController() {
        if (trainingPlanController == null) {
            throw new IllegalStateException("Controllers not initialized.");
        }
        return trainingPlanController;
    }

    public static ProgressController getProgressController() {
        if (progressController == null) {
            throw new IllegalStateException("Controllers not initialized.");
        }
        return progressController;
    }
    */
}
