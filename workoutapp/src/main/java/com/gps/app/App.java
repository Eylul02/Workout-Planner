package com.gps.app;

import com.gps.workout_controller.ExerciseLibraryController;
import com.gps.workout_controller.WorkoutCalendarController;
import com.gps.workout_controller.TrainingPlanController;
import com.gps.workout_controller.UserStatisticsController;
import com.gps.workout_controller.WorkoutTemplateLibraryController;
import com.gps.workout_controller.GoalController;
import com.gps.workout_controller.LoginController;
// --- ADDED ---
import com.gps.workout_controller.NotificationService;
// -------------
import com.gps.workout_view.WorkoutApp;

import javafx.application.Application;
import com.gps.workout_data.AITrainingPlan;
import com.gps.workout_data.ExerciseLibrary;
import com.gps.workout_data.UserStatistics;
import com.gps.workout_data.WorkoutCalendar;
import com.gps.workout_data.GoalLibrary;

import java.util.Locale;

public class App {

    private static ExerciseLibraryController exerciseLibraryController;
    private static WorkoutCalendarController workoutCalendarController;
    private static TrainingPlanController trainingPlanController;
    private static UserStatisticsController userStatisticsController;
    private static WorkoutTemplateLibraryController workoutTemplateLibraryController;
    private static GoalController goalController;
    private static LoginController loginController;
    // --- ADDED ---
    private static NotificationService notificationService;
    // -------------

    public static void main(String[] args) {
        Locale.setDefault(Locale.ENGLISH);
        initializeControllers();
        Application.launch(WorkoutApp.class, args);
    }

    private static void initializeControllers() {
        System.out.println("Initializing controllers...");

        WorkoutCalendar workoutCalendar = new WorkoutCalendar("user");
        ExerciseLibrary exerciseLibrary = new ExerciseLibrary();
        UserStatistics userStatistics = new UserStatistics(exerciseLibrary, workoutCalendar);
        GoalLibrary goalLibrary = new GoalLibrary("user"); // Inicializa a biblioteca de objetivos

        AITrainingPlan aiTrainingPlan = new AITrainingPlan(exerciseLibrary);

        // 1. Inicializar Login (Tua parte)
        loginController = new LoginController();

        // 2. Inicializar Outros Controladores
        exerciseLibraryController = new ExerciseLibraryController(exerciseLibrary);

        userStatisticsController = new UserStatisticsController(userStatistics, exerciseLibrary, workoutCalendar);

        workoutCalendarController = new WorkoutCalendarController(workoutCalendar);

        trainingPlanController = new TrainingPlanController(workoutCalendarController, aiTrainingPlan);

        workoutTemplateLibraryController = new WorkoutTemplateLibraryController(exerciseLibraryController);

        // 3. Inicializar Goals (Parte do colega)
        goalController = new GoalController(
                goalLibrary,
                userStatisticsController,
                workoutCalendarController,
                exerciseLibraryController
        );

        // Ligar o GoalController ao Calendar (CRÍTICO: sem isto o progresso não atualiza)
        workoutCalendarController.setGoalController(goalController);

        // --- ADDED: Initialize NotificationService ---
        notificationService = new NotificationService(workoutCalendar);
        // ---------------------------------------------

        System.out.println("Controllers initialized successfully.");
    }

    // Getters
    public static ExerciseLibraryController getExerciseLibraryController() { return exerciseLibraryController; }
    public static WorkoutCalendarController getWorkoutCalendarController() { return workoutCalendarController; }
    public static TrainingPlanController getTrainingPlanController() { return trainingPlanController; }
    public static UserStatisticsController getUserStatisticsController() { return userStatisticsController; }
    public static WorkoutTemplateLibraryController getWorkoutTemplateLibraryController() { return workoutTemplateLibraryController; }
    public static GoalController getGoalController() { return goalController; }
    public static LoginController getLoginController() { return loginController; }
    // --- ADDED ---
    public static NotificationService getNotificationService() { return notificationService; }
    // -------------
}