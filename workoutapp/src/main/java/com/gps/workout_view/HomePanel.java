package com.gps.workout_view;

import com.gps.workout_controller.GoalController;
import com.gps.workout_controller.UserStatisticsController;
import com.gps.workout_data.FitnessGoal;
import com.gps.workout_data.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;

public class HomePanel {

    private BorderPane view;
    private User user;
    private GoalController goalController;
    private UserStatisticsController statsController;

    // Callbacks para navegação
    private Runnable onGoToCalendar; // Este agora irá para a vista "Training Plan + Calendar"
    private Runnable onGoToStats;
    private Runnable onGoToGoals;

    // Cores
    private static final String PRIMARY_COLOR = "#FFFFFF";
    private static final String SECONDARY_COLOR = "#2196F3";
    private static final String ACCENT_COLOR = "#1976D2";
    private static final String TEXT_COLOR = "#212121";
    private static final String LIGHT_GRAY = "#F5F5F5";

    public HomePanel(User user,
                     GoalController goalController,
                     UserStatisticsController statsController,
                     Runnable onGoToCalendar, // Este botão agora fará o trabalho do antigo AI Trainer
                     Runnable onGoToStats,
                     Runnable onGoToGoals) {
        this.user = user;
        this.goalController = goalController;
        this.statsController = statsController;
        this.onGoToCalendar = onGoToCalendar;
        this.onGoToStats = onGoToStats;
        this.onGoToGoals = onGoToGoals;

        view = new BorderPane();
        view.setStyle("-fx-background-color: " + LIGHT_GRAY + ";");
        initializeComponents();
    }

    private void initializeComponents() {
        // Topo
        VBox header = createHeader();
        view.setTop(header);

        // Centro (Scrollable)
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");

        VBox content = new VBox(25);
        content.setPadding(new Insets(30));
        content.setStyle("-fx-background-color: " + LIGHT_GRAY + ";");

        // 1. Secção de Boas-vindas
        VBox welcomeSection = createWelcomeSection();

        // 2. Secção de Atalhos (Quick Actions) - Agora com 3 botões
        VBox actionsSection = createQuickActionsSection();

        // 3. Secção de Resumo (Goals & Stats)
        HBox summarySection = createSummarySection();

        content.getChildren().addAll(welcomeSection, actionsSection, summarySection);
        scrollPane.setContent(content);
        view.setCenter(scrollPane);
    }

    private VBox createHeader() {
        VBox header = new VBox();
        header.setStyle("-fx-background-color: " + SECONDARY_COLOR + "; -fx-padding: 20;");
        header.setAlignment(Pos.CENTER);
        Label titleLabel = new Label("Dashboard");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.WHITE);
        header.getChildren().add(titleLabel);
        return header;
    }

    private VBox createWelcomeSection() {
        VBox box = new VBox(5);
        String username = (user != null) ? user.getUsername() : "Athlete";
        Label helloLabel = new Label("Hello, " + username + "!");
        helloLabel.setFont(Font.font("System", FontWeight.BOLD, 26));
        helloLabel.setTextFill(Color.web(TEXT_COLOR));

        Label subLabel = new Label("Ready for your workout today?");
        subLabel.setFont(Font.font("System", 16));
        subLabel.setTextFill(Color.GRAY);

        box.getChildren().addAll(helloLabel, subLabel);
        return box;
    }

    private VBox createQuickActionsSection() {
        VBox section = new VBox(15);

        Label sectionTitle = new Label("Quick Actions");
        sectionTitle.setFont(Font.font("System", FontWeight.BOLD, 18));
        sectionTitle.setTextFill(Color.web(TEXT_COLOR));

        HBox cardsBox = new HBox(20);
        cardsBox.setAlignment(Pos.CENTER_LEFT);

        // Criar os cartões de atalho (Removido o botão AI Trainer)
        Button calendarBtn = createShortcutCard("My Calendar", "View Plan & Schedule", "📅", onGoToCalendar);
        Button statsBtn = createShortcutCard("Statistics", "Check Progress", "📊", onGoToStats);
        Button goalsBtn = createShortcutCard("My Goals", "Update Goals", "🎯", onGoToGoals);

        cardsBox.getChildren().addAll(calendarBtn, statsBtn, goalsBtn);

        // Ajustar larguras para preencher
        HBox.setHgrow(calendarBtn, Priority.ALWAYS);
        HBox.setHgrow(statsBtn, Priority.ALWAYS);
        HBox.setHgrow(goalsBtn, Priority.ALWAYS);

        section.getChildren().addAll(sectionTitle, cardsBox);
        return section;
    }

    private Button createShortcutCard(String title, String subtitle, String icon, Runnable action) {
        Button btn = new Button();
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setPrefHeight(100);
        btn.setStyle(
                "-fx-background-color: " + PRIMARY_COLOR + ";" +
                        "-fx-background-radius: 10;" +
                        "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 2);" +
                        "-fx-cursor: hand;"
        );

        VBox content = new VBox(5);
        content.setAlignment(Pos.CENTER);

        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font("System", 30));

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        titleLabel.setTextFill(Color.web(SECONDARY_COLOR));

        Label subLabel = new Label(subtitle);
        subLabel.setFont(Font.font("System", 12));
        subLabel.setTextFill(Color.GRAY);

        content.getChildren().addAll(iconLabel, titleLabel, subLabel);
        btn.setGraphic(content);

        btn.setOnAction(e -> {
            if (action != null) action.run();
        });

        // Hover effect
        btn.setOnMouseEntered(e -> btn.setStyle(
                "-fx-background-color: #F0F8FF;" +
                        "-fx-background-radius: 10;" +
                        "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 8, 0, 0, 3);" +
                        "-fx-cursor: hand;"
        ));
        btn.setOnMouseExited(e -> btn.setStyle(
                "-fx-background-color: " + PRIMARY_COLOR + ";" +
                        "-fx-background-radius: 10;" +
                        "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 2);" +
                        "-fx-cursor: hand;"
        ));

        return btn;
    }

    private HBox createSummarySection() {
        HBox container = new HBox(30);

        // 1. Painel de Estatísticas Rápidas
        VBox statsBox = new VBox(15);
        statsBox.setPadding(new Insets(20));
        statsBox.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 0);");
        HBox.setHgrow(statsBox, Priority.ALWAYS);

        Label statsTitle = new Label("Your Stats Summary");
        statsTitle.setFont(Font.font("System", FontWeight.BOLD, 16));

        // Buscar dados do controller
        int totalWorkouts = statsController.getTotalWorkoutsCompleted();
        double totalWeight = statsController.getTotalWeightLifted();
        int totalMinutes = statsController.getTotalMinutesExercised();

        HBox statRow1 = createStatRow("Workouts Completed", String.valueOf(totalWorkouts));
        HBox statRow2 = createStatRow("Total Weight", String.format("%.0f kg", totalWeight));
        HBox statRow3 = createStatRow("Time Active", totalMinutes + " min");

        statsBox.getChildren().addAll(statsTitle, new Region(), statRow1, statRow2, statRow3);

        // 2. Painel de Objetivos Ativos
        VBox goalsBox = new VBox(15);
        goalsBox.setPadding(new Insets(20));
        goalsBox.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 0);");
        HBox.setHgrow(goalsBox, Priority.ALWAYS);

        Label goalsTitle = new Label("Active Goals");
        goalsTitle.setFont(Font.font("System", FontWeight.BOLD, 16));
        goalsBox.getChildren().add(goalsTitle);

        List<FitnessGoal> activeGoals = goalController.getActiveGoals();
        if (activeGoals.isEmpty()) {
            Label emptyLabel = new Label("No active goals. Create one!");
            emptyLabel.setTextFill(Color.GRAY);
            goalsBox.getChildren().add(emptyLabel);
        } else {
            int count = 0;
            for (FitnessGoal goal : activeGoals) {
                if (count >= 3) break;
                goalsBox.getChildren().add(createGoalProgressRow(goal));
                count++;
            }
        }

        container.getChildren().addAll(statsBox, goalsBox);
        return container;
    }

    private HBox createStatRow(String label, String value) {
        HBox row = new HBox();
        Label l = new Label(label);
        l.setTextFill(Color.GRAY);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label v = new Label(value);
        v.setFont(Font.font("System", FontWeight.BOLD, 14));
        row.getChildren().addAll(l, spacer, v);
        return row;
    }

    private VBox createGoalProgressRow(FitnessGoal goal) {
        VBox row = new VBox(5);
        HBox top = new HBox();
        Label name = new Label(goal.getTitle());
        name.setFont(Font.font("System", FontWeight.BOLD, 12));
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label percent = new Label(String.format("%.0f%%", goal.getCompletionPercentage()));
        percent.setTextFill(Color.web(SECONDARY_COLOR));
        top.getChildren().addAll(name, spacer, percent);

        ProgressBar pb = new ProgressBar(goal.getCompletionPercentage() / 100.0);
        pb.setMaxWidth(Double.MAX_VALUE);
        pb.setStyle("-fx-accent: " + SECONDARY_COLOR + ";");

        row.getChildren().addAll(top, pb);
        return row;
    }

    public BorderPane getView() {
        return view;
    }
}