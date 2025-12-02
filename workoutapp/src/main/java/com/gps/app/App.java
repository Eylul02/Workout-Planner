package com.gps.app;

import com.gps.workout_controller.ExerciseLibraryController;
import com.gps.workout_controller.WorkoutCalendarController;
import com.gps.workout_controller.TrainingPlanController;
import com.gps.workout_controller.UserStatisticsController;
import com.gps.workout_controller.WorkoutTemplateLibraryController;
import com.gps.workout_controller.GoalController;
import com.gps.workout_controller.LoginController;
import com.gps.workout_controller.NotificationService;
import com.gps.workout_view.ExerciseLibraryPanel;
import com.gps.workout_view.GoalPanel;
import com.gps.workout_view.HomePanel;
import com.gps.workout_view.LoginPanel;
import com.gps.workout_view.SettingsPanel;
import com.gps.workout_view.TrainingPlanPanel;
import com.gps.workout_view.UserStatisticsPanel;
import com.gps.workout_view.WorkoutApp;
import com.gps.workout_view.WorkoutCalendarPanel;
import com.gps.workout_view.WorkoutTemplateLibraryPanel;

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
    private static NotificationService notificationService;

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
        GoalLibrary goalLibrary = new GoalLibrary("user");

        AITrainingPlan aiTrainingPlan = new AITrainingPlan(exerciseLibrary);

        loginController = new LoginController();

        exerciseLibraryController = new ExerciseLibraryController(exerciseLibrary);

        userStatisticsController = new UserStatisticsController(userStatistics, exerciseLibrary, workoutCalendar);

        workoutCalendarController = new WorkoutCalendarController(workoutCalendar);

        trainingPlanController = new TrainingPlanController(workoutCalendarController, aiTrainingPlan);

        workoutTemplateLibraryController = new WorkoutTemplateLibraryController(exerciseLibraryController);

        goalController = new GoalController(
                goalLibrary,
                userStatisticsController,
                workoutCalendarController,
                exerciseLibraryController
        );

        workoutCalendarController.setGoalController(goalController);

        notificationService = new NotificationService(workoutCalendar);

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
    public static NotificationService getNotificationService() { return notificationService; }

    public static ExerciseLibraryPanel createExerciseLibraryPanel() {
        return new ExerciseLibraryPanel(exerciseLibraryController, workoutCalendarController);
    }
}