package com.gps.app;

import com.gps.workout_controller.ExerciseLibraryController;
import com.gps.workout_controller.WorkoutCalendarController;
import com.gps.workout_controller.TrainingPlanController;
import com.gps.workout_controller.UserStatisticsController;
import com.gps.workout_view.WorkoutApp;
import com.gps.workout_view.WorkoutCalendarPanel;

import javafx.application.Application;
import com.gps.workout_data.AITrainingPlan;
import com.gps.workout_data.ExerciseLibrary;
import com.gps.workout_data.UserStatistics;
import com.gps.workout_data.WorkoutCalendar;

/**
 * Main application entry point
 * Initializes all controllers and launches the JavaFX application
 */
public class App {

    // Controllers - initialized once and shared across the application
    private static ExerciseLibraryController exerciseLibraryController;
    private static WorkoutCalendarController workoutCalendarController;
    private static TrainingPlanController trainingPlanController;
    private static UserStatisticsController userStatisticsController; 
    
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

//        // 1. O ExerciseLibrary é necessário para a IA
//        ExerciseLibrary exerciseLibrary = new ExerciseLibrary(); 
//        exerciseLibraryController = new ExerciseLibraryController(exerciseLibrary);
//
//        // 2. O Calendário
//        workoutCalendarController = new WorkoutCalendarController("defaultUser");
//
//        trainingPlanController = new TrainingPlanController(
//                  workoutCalendarController,
//                  new AITrainingPlan(exerciseLibrary)
//        );
        
        // Initialize relevant data model components
        // For dependency injection
        WorkoutCalendar workoutCalendar = new WorkoutCalendar("user"); // TODO: subs for user ID
        ExerciseLibrary exerciseLibrary = new ExerciseLibrary();       // TODO: subs for proper path
        UserStatistics userStatistics = new UserStatistics(exerciseLibrary, workoutCalendar);
        AITrainingPlan aiTrainingPlan = new AITrainingPlan(exerciseLibrary);

        // exerciseLibraryController
        exerciseLibraryController = 
          new ExerciseLibraryController(exerciseLibrary);
        
        // userStatisticsController
        userStatisticsController = 
          new UserStatisticsController(userStatistics); 

        // workoutCalendarController
        workoutCalendarController =
          new WorkoutCalendarController(workoutCalendar);

        // trainingPlanController
        trainingPlanController =
          new TrainingPlanController(workoutCalendarController, aiTrainingPlan);  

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
    
    public static UserStatisticsController getUserStatisticsController() {
        if (userStatisticsController == null) {
            throw new IllegalStateException("Controllers not initialized.");
        }
        return userStatisticsController;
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
