package com.gps.app;

import com.gps.workout_controller.ExerciseLibraryController;
import com.gps.workout_controller.WorkoutCalendarController;
import com.gps.workout_controller.TrainingPlanController;
import com.gps.workout_controller.UserStatisticsController;
import com.gps.workout_controller.WorkoutTemplateLibraryController;
import com.gps.workout_view.WorkoutApp;
import com.gps.workout_view.WorkoutCalendarPanel;

import javafx.application.Application;
import com.gps.workout_data.AITrainingPlan;
import com.gps.workout_data.ExerciseLibrary;
import com.gps.workout_data.UserStatistics;
import com.gps.workout_data.WorkoutCalendar;

import java.util.Locale;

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
    private static WorkoutTemplateLibraryController workoutTemplateLibraryController;
    
    public static void main(String[] args) {

        Locale.setDefault(Locale.ENGLISH);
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

        // Initialize relevant data model components
        // For dependency injection
        WorkoutCalendar workoutCalendar = new WorkoutCalendar("user"); // TODO: subs for user ID
        ExerciseLibrary exerciseLibrary = new ExerciseLibrary();       // TODO: subs for proper path
        UserStatistics userStatistics = new UserStatistics(exerciseLibrary, workoutCalendar);



        AITrainingPlan aiTrainingPlan = new AITrainingPlan(exerciseLibrary);

        // exerciseLibraryController
        exerciseLibraryController = new ExerciseLibraryController(exerciseLibrary);
        
        // userStatisticsController
        userStatisticsController = new UserStatisticsController(userStatistics, exerciseLibrary, workoutCalendar);

        // workoutCalendarController
        workoutCalendarController = new WorkoutCalendarController(workoutCalendar);

        // trainingPlanController
        trainingPlanController = new TrainingPlanController(workoutCalendarController, aiTrainingPlan);

        // workoutTemplateLibraryController
        workoutTemplateLibraryController = new WorkoutTemplateLibraryController(exerciseLibraryController);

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

    public static WorkoutTemplateLibraryController getWorkoutTemplateLibraryController() {
        if (workoutTemplateLibraryController == null) {
            throw new IllegalStateException("Controllers not initialized.");
        }
        return workoutTemplateLibraryController;
    }
}
