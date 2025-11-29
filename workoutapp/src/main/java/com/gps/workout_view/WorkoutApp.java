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

public class WorkoutApp extends Application {

    private Stage primaryStage; // Referência para a janela principal
    private BorderPane mainLayout;
    private VBox contentArea;
    private User currentUser; // Guarda o utilizador logado

    // Color scheme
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

        // Em vez de carregar a App principal, mostramos o Login primeiro
        showLoginScreen();

        primaryStage.show();
    }

    /**
     * Mostra o ecrã de Login/Registo
     */
    private void showLoginScreen() {
        LoginController controller = App.getLoginController();
        // Passamos 'this::onLoginSuccess' como callback.
        LoginPanel loginPanel = new LoginPanel(controller, this::onLoginSuccess);

        Scene scene = new Scene(loginPanel.getView(), 1200, 700);
        primaryStage.setScene(scene);
    }

    /**
     * Método chamado quando o login é feito com sucesso.
     * @param user O utilizador autenticado.
     */
    private void onLoginSuccess(User user) {
        this.currentUser = user;
        System.out.println("Login successful for user: " + user.getUsername());

        // Carrega a aplicação principal
        showMainApplication();
    }

    /**
     * Constrói e mostra a aplicação principal (Menu + Conteúdo).
     */
    private void showMainApplication() {
        mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: " + PRIMARY_COLOR + ";");

        // Left: Navigation Menu
        VBox navigationMenu = createNavigationMenu();
        mainLayout.setLeft(navigationMenu);

        // Center: Content Area
        contentArea = new VBox();
        contentArea.setStyle("-fx-background-color: " + PRIMARY_COLOR + ";");
        mainLayout.setCenter(contentArea);

        // Load default view
        showExerciseLibrary();

        // Atualiza a Scene existente para usar o novo layout
        Scene scene = primaryStage.getScene();
        if (scene == null) {
            scene = new Scene(mainLayout, 1200, 700);
            primaryStage.setScene(scene);
        } else {
            scene.setRoot(mainLayout);
        }

        // Atualiza o título da janela
        if (currentUser != null) {
            primaryStage.setTitle("Workout Application - " + currentUser.getUsername());
        }
    }

    private VBox createNavigationMenu() {
        VBox menu = new VBox();
        menu.setPrefWidth(200);
        menu.setStyle("-fx-background-color: " + MENU_BG + ";");

        // App Title
        Label appTitle = new Label("WORKOUT");
        appTitle.setFont(Font.font("System", FontWeight.BOLD, 20));
        appTitle.setTextFill(Color.WHITE);
        appTitle.setPadding(new Insets(20));
        appTitle.setAlignment(Pos.CENTER);
        appTitle.setMaxWidth(Double.MAX_VALUE);
        appTitle.setStyle("-fx-background-color: " + ACCENT_COLOR + ";");

        // Menu Items
        VBox menuItems = new VBox(5);
        menuItems.setPadding(new Insets(20, 10, 10, 10)); // Ajustei o padding superior

        Button exerciseLibraryBtn = createMenuButton("Exercise Library");
        Button workoutPlansBtn = createMenuButton("Workout Plans");
        Button trainingPlanBtn = createMenuButton("Training Plan");
        Button progressBtn = createMenuButton("Progress");
        Button settingsBtn = createMenuButton("Settings");

        // Botão de Logout
        Button logoutBtn = createMenuButton("Logout");
        logoutBtn.setStyle("-fx-text-fill: #FFAB91; -fx-background-color: transparent; -fx-cursor: hand;");

        exerciseLibraryBtn.setOnAction(e -> showExerciseLibrary());
        workoutPlansBtn.setOnAction(e -> showWorkoutPlans());
        trainingPlanBtn.setOnAction(e -> showTrainingPlan());
        progressBtn.setOnAction(e -> showProgress());
        settingsBtn.setOnAction(e -> showSettings());

        logoutBtn.setOnAction(e -> {
            currentUser = null;
            showLoginScreen();
        });

        menuItems.getChildren().addAll(
                exerciseLibraryBtn,
                workoutPlansBtn,
                trainingPlanBtn,
                progressBtn,
                settingsBtn
        );

        // Spacer (Empurra tudo para baixo)
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // --- MUDANÇA AQUI: O NOME DO UTILIZADOR ---
        Label userLabel = new Label((currentUser != null ? currentUser.getUsername() : "Guest"));
        userLabel.setFont(Font.font("System", 12));
        userLabel.setTextFill(Color.LIGHTGRAY);

        userLabel.setPadding(new Insets(10, 0, 10, 30));

        // Adiciona os elementos pela nova ordem:
        // Title -> Items -> Spacer -> User Label -> Logout Button
        menu.getChildren().addAll(appTitle, menuItems, spacer, userLabel, logoutBtn);

        // Padding do botão logout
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
        btn.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-border-width: 0;" +
                        "-fx-cursor: hand;"
        );

        btn.setOnMouseEntered(e ->
                btn.setStyle(
                        "-fx-background-color: " + ACCENT_COLOR + ";" +
                                "-fx-border-width: 0;" +
                                "-fx-cursor: hand;"
                )
        );

        btn.setOnMouseExited(e ->
                btn.setStyle(
                        "-fx-background-color: transparent;" +
                                "-fx-border-width: 0;" +
                                "-fx-cursor: hand;"
                )
        );

        return btn;
    }

    private void showExerciseLibrary() {
        contentArea.getChildren().clear();
        ExerciseLibraryController controller = App.getExerciseLibraryController();
        ExerciseLibraryPanel panel = new ExerciseLibraryPanel(controller);
        contentArea.getChildren().add(panel.getView());
        VBox.setVgrow(panel.getView(), Priority.ALWAYS);
    }

    private void showWorkoutPlans() {
        contentArea.getChildren().clear();

        WorkoutTemplateLibraryController controller =
                App.getWorkoutTemplateLibraryController();

        WorkoutTemplateLibraryPanel panel =
                new WorkoutTemplateLibraryPanel(controller,
                        App.getWorkoutCalendarController(),
                        App.getExerciseLibraryController());

        contentArea.getChildren().add(panel.getView());
        VBox.setVgrow(panel.getView(), Priority.ALWAYS);
    }

    private void showTrainingPlan() {
        contentArea.getChildren().clear();

        // --- 1. O PAINEL DO GERADOR ---
        TrainingPlanController tpController = App.getTrainingPlanController();
        TrainingPlanPanel tpPanel = new TrainingPlanPanel(tpController);

        BorderPane generatorView = tpPanel.getView();
        VBox.setVgrow(generatorView, Priority.NEVER);

        // --- 2. O PAINEL DO CALENDÁRIO ---
        WorkoutCalendarController wcController = App.getWorkoutCalendarController();
        ExerciseLibraryController elController = App.getExerciseLibraryController();
        WorkoutCalendarPanel wcPanel = new WorkoutCalendarPanel(wcController, elController);

        ScrollPane calendarScrollPane = new ScrollPane(wcPanel.getView());
        calendarScrollPane.setFitToWidth(true);
        VBox.setVgrow(calendarScrollPane, Priority.ALWAYS);

        contentArea.getChildren().addAll(generatorView, calendarScrollPane);
    }

    private void showProgress() {
        contentArea.getChildren().clear();

        UserStatisticsController userStatisticsController =
                App.getUserStatisticsController();

        UserStatisticsPanel panel =
                new UserStatisticsPanel(userStatisticsController);

        contentArea.getChildren().add(panel.getView());
        VBox.setVgrow(panel.getView(), Priority.ALWAYS);
    }

    private void showSettings() {
        contentArea.getChildren().clear();
        // Future: SettingsPanel panel = new SettingsPanel();
        Label placeholder = createPlaceholder("Settings");
        contentArea.getChildren().add(placeholder);
    }

    private Label createPlaceholder(String text) {
        Label label = new Label(text + "\n(Coming Soon)");
        label.setFont(Font.font("System", FontWeight.BOLD, 24));
        label.setTextFill(Color.web(TEXT_COLOR));
        label.setAlignment(Pos.CENTER);
        label.setMaxWidth(Double.MAX_VALUE);
        label.setMaxHeight(Double.MAX_VALUE);
        VBox.setVgrow(label, Priority.ALWAYS);
        return label;
    }

    public static void main(String[] args) {
        launch(args);
    }
}