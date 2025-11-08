package com.gps.workout_view;

import com.gps.app.App;
import com.gps.workout_controller.ExerciseLibraryController;
import com.gps.workout_controller.WorkoutCalendarController;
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
import com.gps.workout_controller.TrainingPlanController; // <-- IMPORTAR
import com.gps.workout_view.TrainingPlanPanel; //
import javafx.scene.control.ScrollPane;


public class WorkoutApp extends Application {
    
    private BorderPane mainLayout;
    private VBox contentArea;
    
    // Color scheme
    private static final String PRIMARY_COLOR = "#FFFFFF";
    private static final String SECONDARY_COLOR = "#2196F3";
    private static final String ACCENT_COLOR = "#1976D2";
    private static final String TEXT_COLOR = "#212121";
    private static final String LIGHT_GRAY = "#F5F5F5";
    private static final String MENU_BG = "#263238";
    
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Workout Application");
        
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
        
        Scene scene = new Scene(mainLayout, 1200, 700);
        primaryStage.setScene(scene);
        primaryStage.show();
    }
    
    /**
     * Note: Controllers are initialized in App.java before this is launched
     * We retrieve them via static getters
     */
    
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
        menuItems.setPadding(new Insets(20, 10, 10, 10));
        
        Button exerciseLibraryBtn = createMenuButton("Exercise Library");
        Button workoutPlansBtn = createMenuButton("Workout Plans");
        Button trainingPlanBtn = createMenuButton("Training Plan");
        Button progressBtn = createMenuButton("Progress");
        Button settingsBtn = createMenuButton("Settings");
        
        exerciseLibraryBtn.setOnAction(e -> showExerciseLibrary());
        workoutPlansBtn.setOnAction(e -> showWorkoutPlans());
        trainingPlanBtn.setOnAction(e -> showTrainingPlan());
        progressBtn.setOnAction(e -> showProgress());
        settingsBtn.setOnAction(e -> showSettings());
        
        menuItems.getChildren().addAll(
            exerciseLibraryBtn,
            workoutPlansBtn,
            trainingPlanBtn,
            progressBtn,
            settingsBtn
        );
        
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        
        menu.getChildren().addAll(appTitle, menuItems, spacer);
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
        // Future: WorkoutController controller = App.getWorkoutController();
        // Future: WorkoutPlansPanel panel = new WorkoutPlansPanel(controller);
        Label placeholder = createPlaceholder("Workout Plans");
        contentArea.getChildren().add(placeholder);
    }
    
//    private void showTrainingPlan() {
//        contentArea.getChildren().clear();
//        // Future: TrainingPlanController controller = App.getTrainingPlanController();
//        // Future: TrainingPlanPanel panel = new TrainingPlanPanel(controller);
//        Label placeholder = createPlaceholder("Training Plan Generator");
//        contentArea.getChildren().add(placeholder);
//    }

    private void showTrainingPlan() {
        contentArea.getChildren().clear();

        // --- 1. O TEU PAINEL (COM O BOTÃO "GENERATE") ---
        TrainingPlanController tpController = App.getTrainingPlanController();
        TrainingPlanPanel tpPanel = new TrainingPlanPanel(tpController);

        // Pega na vista do teu painel (que é um BorderPane)
        BorderPane generatorView = tpPanel.getView();
        // Não o deixamos crescer verticalmente, fica só no topo
        VBox.setVgrow(generatorView, Priority.NEVER);

        // --- 2. O NOSSO CALENDÁRIO (O HORÁRIO) ---
//        WorkoutCalendarController wcController = App.getWorkoutCalendarController();
//        WorkoutCalendarPanel wcPanel = new WorkoutCalendarPanel(wcController);
        // --- 2. O NOSSO CALENDÁRIO (O HORÁRIO) ---
        WorkoutCalendarController wcController = App.getWorkoutCalendarController();
        ExerciseLibraryController elController = App.getExerciseLibraryController(); // <-- ADICIONA ISTO
        WorkoutCalendarPanel wcPanel = new WorkoutCalendarPanel(wcController, elController); // <-- PASSA O NOVO CONTROLADOR

        // Metemos o calendário num ScrollPane para o caso de ser grande
        ScrollPane calendarScrollPane = new ScrollPane(wcPanel.getView());
        calendarScrollPane.setFitToWidth(true);
        // Deixamos o calendário ocupar o resto do espaço
        VBox.setVgrow(calendarScrollPane, Priority.ALWAYS);

        // Adiciona AMBOS à área de conteúdo
        contentArea.getChildren().addAll(generatorView, calendarScrollPane);
    }
    
    private void showProgress() {
        contentArea.getChildren().clear();
        // Future: ProgressController controller = App.getProgressController();
        // Future: ProgressPanel panel = new ProgressPanel(controller);
        Label placeholder = createPlaceholder("Progress Tracking");
        contentArea.getChildren().add(placeholder);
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
