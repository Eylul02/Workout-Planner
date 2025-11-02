package com.gps.app;

import com.gps.workout_controller.ExerciseLibraryController;
import com.gps.workout_view.WorkoutApp;
import javafx.application.Application;

/**
 * Main application entry point
 * Initializes all controllers and launches the JavaFX application
 */
public class App {
    
    // Controllers - initialized once and shared across the application
    private static ExerciseLibraryController exerciseLibraryController;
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
        
        // Initialize Exercise Library Controller
        exerciseLibraryController = new ExerciseLibraryController();
        
        // Initialize other controllers as you add them:
        // workoutController = new WorkoutController(exerciseLibraryController);
        // trainingPlanController = new TrainingPlanController(exerciseLibraryController);
        // progressController = new ProgressController();
        
        System.out.println("Controllers initialized successfully.");
    }
    
    // Getter methods for controllers - accessed by WorkoutApp
    
    public static ExerciseLibraryController getExerciseLibraryController() {
        if (exerciseLibraryController == null) {
            throw new IllegalStateException("Controllers not initialized. Call initializeControllers() first.");
        }
        return exerciseLibraryController;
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
