package com.gps.workout_view;

import com.gps.app.App;
import com.gps.workout_data.User;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.scene.control.ScrollPane;
import com.gps.workout_controller.ExerciseLibraryController;
import com.gps.workout_controller.WorkoutCalendarController;
import com.gps.workout_controller.WorkoutTemplateLibraryController;
import com.gps.workout_controller.TrainingPlanController;
import com.gps.workout_controller.UserStatisticsController;
import com.gps.workout_controller.LoginController;
import com.gps.workout_controller.GoalController;
// --- ADDED ---
import com.gps.workout_controller.NotificationService;
// -------------

public class WorkoutApp extends Application {

    private Stage primaryStage;
    private BorderPane mainLayout;
    private VBox contentArea;
    private User currentUser;

    private static final String PRIMARY_COLOR = "#FFFFFF";
    private static final String SECONDARY_COLOR = "#2196F3";
    private static final String ACCENT_COLOR = "#1976D2";
    private static final String TEXT_COLOR = "#212121";
    private static final String LIGHT_GRAY = "#F5F5F5";
    private static final String MENU_BG = "#263238";

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Workout Application");
        showLoginScreen(); // Inicia com o Login
        primaryStage.show();
    }

    private void showLoginScreen() {
        LoginController controller = App.getLoginController();
        LoginPanel loginPanel = new LoginPanel(controller, this::onLoginSuccess);
        Scene scene = new Scene(loginPanel.getView(), 1200, 700);
        primaryStage.setScene(scene);
    }

    private void onLoginSuccess(User user) {
        this.currentUser = user;
        // --- ADDED: Set current user for Notification Service ---
        App.getNotificationService().setCurrentUser(user);
        // --- ADDED: Check for immediate notifications on login (CRITERIA 5 hook) ---
        App.getNotificationService().checkAndTriggerNotifications();
        // --------------------------------------------------------------------------
        showMainApplication();
    }

    private void showMainApplication() {
        mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: " + PRIMARY_COLOR + ";");

        VBox navigationMenu = createNavigationMenu();
        mainLayout.setLeft(navigationMenu);

        contentArea = new VBox();
        contentArea.setStyle("-fx-background-color: " + PRIMARY_COLOR + ";");
        mainLayout.setCenter(contentArea);

        showHome();

        Scene scene = primaryStage.getScene();
        if (scene == null) {
            scene = new Scene(mainLayout, 1200, 700);
            primaryStage.setScene(scene);
        } else {
            scene.setRoot(mainLayout);
        }

        if (currentUser != null) {
            primaryStage.setTitle("Workout Application - " + currentUser.getUsername());
        }
    }

    private VBox createNavigationMenu() {
        VBox menu = new VBox();
        menu.setPrefWidth(200);
        menu.setStyle("-fx-background-color: " + MENU_BG + ";");

        Label appTitle = new Label("WORKOUT");
        appTitle.setFont(Font.font("System", FontWeight.BOLD, 20));
        appTitle.setTextFill(Color.WHITE);
        appTitle.setPadding(new Insets(20));
        appTitle.setAlignment(Pos.CENTER);
        appTitle.setMaxWidth(Double.MAX_VALUE);
        appTitle.setStyle("-fx-background-color: " + ACCENT_COLOR + ";");

        VBox menuItems = new VBox(5);
        menuItems.setPadding(new Insets(20, 10, 10, 10));

        Button homeBtn = createMenuButton("Home");
        Button exerciseLibraryBtn = createMenuButton("Exercise Library");
        Button workoutPlansBtn = createMenuButton("Workout Plans");
        Button trainingPlanBtn = createMenuButton("Training Plan");
        Button goalsBtn = createMenuButton("Goals"); // NOVO BOTÃO
        Button progressBtn = createMenuButton("Progress");
        Button settingsBtn = createMenuButton("Settings");

        Button logoutBtn = createMenuButton("Logout");
        logoutBtn.setStyle("-fx-text-fill: #FFAB91; -fx-background-color: transparent; -fx-cursor: hand;");

        homeBtn.setOnAction(e -> showHome());
        exerciseLibraryBtn.setOnAction(e -> showExerciseLibrary());
        workoutPlansBtn.setOnAction(e -> showWorkoutPlans());
        trainingPlanBtn.setOnAction(e -> showTrainingPlan());
        goalsBtn.setOnAction(e -> showGoals()); // NOVA AÇÃO
        progressBtn.setOnAction(e -> showProgress());
        settingsBtn.setOnAction(e -> showSettings());

        logoutBtn.setOnAction(e -> {
            currentUser = null;
            showLoginScreen();
        });

        menuItems.getChildren().addAll(
                homeBtn, exerciseLibraryBtn, workoutPlansBtn, trainingPlanBtn,
                goalsBtn, progressBtn, settingsBtn
        );

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label userLabel = new Label("Hi, " + (currentUser != null ? currentUser.getUsername() : "Guest"));
        userLabel.setFont(Font.font("System", 12));
        userLabel.setTextFill(Color.LIGHTGRAY);
        userLabel.setPadding(new Insets(0, 0, 5, 40));

        menu.getChildren().addAll(appTitle, menuItems, spacer, userLabel, logoutBtn);
        VBox.setMargin(logoutBtn, new Insets(0, 0, 20, 10));

        return menu;
    }

    private Button createMenuButton(String text) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setPadding(new Insets(12, 15, 12, 15));
        btn.setFont(Font.font("System", 14));
        btn.setTextFill(Color.WHITE);
        btn.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");

        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: " + ACCENT_COLOR + "; -fx-cursor: hand;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: transparent; -fx-cursor: hand;"));

        return btn;
    }

    private void showHome() {
        contentArea.getChildren().clear();

        HomePanel homePanel = new HomePanel(
                currentUser,
                App.getGoalController(),
                App.getUserStatisticsController(),
                this::showTrainingPlan, // <--- "My Calendar" agora abre o TrainingPlanPanel (que tem o calendário)
                this::showProgress,     // Botão Statistics
                this::showGoals         // Botão Goals
        );

        contentArea.getChildren().add(homePanel.getView());
    }

    private void showExerciseLibrary() {
        contentArea.getChildren().clear();
        contentArea.getChildren().add(new ExerciseLibraryPanel(App.getExerciseLibraryController()).getView());
    }

    private void showWorkoutPlans() {
        contentArea.getChildren().clear();
        contentArea.getChildren().add(new WorkoutTemplateLibraryPanel(
                App.getWorkoutTemplateLibraryController(),
                App.getWorkoutCalendarController(),
                App.getExerciseLibraryController()).getView());
    }

    private void showTrainingPlan() {
        contentArea.getChildren().clear();
        TrainingPlanPanel tpPanel = new TrainingPlanPanel(App.getTrainingPlanController());
        WorkoutCalendarPanel wcPanel = new WorkoutCalendarPanel(App.getWorkoutCalendarController(), App.getExerciseLibraryController());

        ScrollPane calendarScroll = new ScrollPane(wcPanel.getView());
        calendarScroll.setFitToWidth(true);
        VBox.setVgrow(calendarScroll, Priority.ALWAYS);

        contentArea.getChildren().addAll(tpPanel.getView(), calendarScroll);
    }

    private void showGoals() {
        contentArea.getChildren().clear();
        // Carrega o painel de objetivos
        contentArea.getChildren().add(new GoalPanel(App.getGoalController()).getView());
    }

    private void showProgress() {
        contentArea.getChildren().clear();
        contentArea.getChildren().add(new UserStatisticsPanel(App.getUserStatisticsController()).getView());
    }

    private void showSettings() {
        contentArea.getChildren().clear();
        // --- MODIFIED: Pass the actual currentUser and LoginController ---
        SettingsPanel panel = new SettingsPanel(
                this.currentUser,
                App.getLoginController()
        );
        contentArea.getChildren().add(panel);
    }

    public static void main(String[] args) {
        launch(args);
    }
}