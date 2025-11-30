package com.gps.workout_view;

import com.gps.workout_controller.GoalController;
import com.gps.workout_data.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Panel for managing and tracking fitness goals
 */
public class GoalPanel {
    
    private BorderPane view;
    private GoalController controller;
    private ListView<GoalDisplayData> goalListView;
    private TextField searchField;
    private ComboBox<String> statusFilter;
    private ComboBox<String> timeframeFilter;
    private Label countLabel;
    
    // Color scheme - consistent with other panels
    private static final String PRIMARY_COLOR = "#FFFFFF";
    private static final String SECONDARY_COLOR = "#2196F3";
    private static final String ACCENT_COLOR = "#1976D2";
    private static final String TEXT_COLOR = "#212121";
    private static final String LIGHT_GRAY = "#F5F5F5";
    private static final String SUCCESS_COLOR = "#4CAF50";
    private static final String WARNING_COLOR = "#FF9800";
    private static final String ERROR_COLOR = "#F44336";
    
    public GoalPanel(GoalController controller) {
        this.controller = controller;
        view = new BorderPane();
        view.setStyle("-fx-background-color: " + PRIMARY_COLOR + ";");
        
        initializeComponents();
        refreshGoalList();
    }
    
    private void initializeComponents() {
        // Top: Header
        VBox header = createHeader();
        view.setTop(header);
        
        // Left: Goal List with filters
        VBox leftPanel = createGoalListPanel();
        view.setLeft(leftPanel);
        
        // Center: Goal Details
        VBox centerPanel = createDetailsPanel();
        view.setCenter(centerPanel);
    }
    
    private VBox createHeader() {
        VBox header = new VBox();
        header.setStyle("-fx-background-color: " + SECONDARY_COLOR + "; -fx-padding: 20;");
        header.setAlignment(Pos.CENTER);
        
        Label titleLabel = new Label("Fitness Goals");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.WHITE);
        
        countLabel = new Label("0 goals");
        countLabel.setFont(Font.font("System", 14));
        countLabel.setTextFill(Color.WHITE);
        countLabel.setStyle("-fx-opacity: 0.9;");
        
        // Add Goal Button
        Button addButton = new Button("+ Create Goal");
        addButton.setFont(Font.font("System", FontWeight.BOLD, 14));
        addButton.setStyle(
            "-fx-background-color: white;" +
            "-fx-text-fill: " + SECONDARY_COLOR + ";" +
            "-fx-padding: 10 20;" +
            "-fx-background-radius: 5;" +
            "-fx-cursor: hand;"
        );
        addButton.setOnMouseEntered(e -> 
            addButton.setStyle(
                "-fx-background-color: " + LIGHT_GRAY + ";" +
                "-fx-text-fill: " + ACCENT_COLOR + ";" +
                "-fx-padding: 10 20;" +
                "-fx-background-radius: 5;" +
                "-fx-cursor: hand;"
            )
        );
        addButton.setOnMouseExited(e -> 
            addButton.setStyle(
                "-fx-background-color: white;" +
                "-fx-text-fill: " + SECONDARY_COLOR + ";" +
                "-fx-padding: 10 20;" +
                "-fx-background-radius: 5;" +
                "-fx-cursor: hand;"
            )
        );
        addButton.setOnAction(e -> showCreateGoalDialog());
        
        VBox.setMargin(addButton, new Insets(10, 0, 0, 0));
        
        header.getChildren().addAll(titleLabel, countLabel, addButton);
        return header;
    }
    
    private VBox createGoalListPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(15));
        panel.setPrefWidth(350);
        panel.setStyle("-fx-background-color: " + LIGHT_GRAY + ";");
        
        // Search box
        Label searchLabel = new Label("Search");
        searchLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        searchLabel.setTextFill(Color.web(TEXT_COLOR));
        
        searchField = new TextField();
        searchField.setPromptText("Search goals...");
        searchField.setStyle("-fx-background-color: white; -fx-border-color: " + SECONDARY_COLOR + 
                           "; -fx-border-width: 2; -fx-border-radius: 5; -fx-background-radius: 5;");
        searchField.textProperty().addListener((obs, oldVal, newVal) -> filterGoals());
        
        // Status filter
        Label statusLabel = new Label("Filter by Status");
        statusLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        statusLabel.setTextFill(Color.web(TEXT_COLOR));
        
        statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("All Goals", "Active", "Completed", "Overdue");
        statusFilter.setValue("All Goals");
        statusFilter.setMaxWidth(Double.MAX_VALUE);
        statusFilter.setStyle("-fx-background-color: white; -fx-border-color: " + SECONDARY_COLOR + ";");
        statusFilter.setOnAction(e -> filterGoals());
        
        // Timeframe filter
        Label timeframeLabel = new Label("Filter by Timeframe");
        timeframeLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        timeframeLabel.setTextFill(Color.web(TEXT_COLOR));
        
        timeframeFilter = new ComboBox<>();
        timeframeFilter.getItems().addAll("All Timeframes", "Short-term", "Long-term");
        timeframeFilter.setValue("All Timeframes");
        timeframeFilter.setMaxWidth(Double.MAX_VALUE);
        timeframeFilter.setStyle("-fx-background-color: white; -fx-border-color: " + SECONDARY_COLOR + ";");
        timeframeFilter.setOnAction(e -> filterGoals());
        
        // Goal list
        Label listLabel = new Label("Goals");
        listLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        listLabel.setTextFill(Color.web(TEXT_COLOR));
        
        goalListView = new ListView<>();
        goalListView.setCellFactory(lv -> new GoalCell());
        goalListView.setStyle("-fx-background-color: transparent; -fx-border-color: " + SECONDARY_COLOR + 
                             "; -fx-border-width: 2; -fx-border-radius: 5; -fx-background-radius: 5;");
        goalListView.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> displayGoalDetails(newVal)
        );
        VBox.setVgrow(goalListView, Priority.ALWAYS);
        
        panel.getChildren().addAll(
            searchLabel, searchField,
            statusLabel, statusFilter,
            timeframeLabel, timeframeFilter,
            listLabel, goalListView
        );
        
        return panel;
    }
    
    private VBox createDetailsPanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(20));
        panel.setStyle("-fx-background-color: " + PRIMARY_COLOR + ";");
        
        Label detailsLabel = new Label("Goal Details");
        detailsLabel.setFont(Font.font("System", FontWeight.BOLD, 20));
        detailsLabel.setTextFill(Color.web(TEXT_COLOR));
        
        // ScrollPane to contain all details
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
        
        VBox detailsContainer = new VBox(15);
        detailsContainer.setPadding(new Insets(10));
        detailsContainer.setStyle("-fx-background-color: " + PRIMARY_COLOR + ";");
        
        scrollPane.setContent(detailsContainer);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        
        panel.getChildren().addAll(detailsLabel, scrollPane);
        return panel;
    }
    
    private void refreshGoalList() {
        List<FitnessGoal> goals = controller.getAllGoals();
        List<GoalDisplayData> displayData = goals.stream()
                .map(GoalDisplayData::fromGoal)
                .collect(Collectors.toList());
        ObservableList<GoalDisplayData> items = FXCollections.observableArrayList(displayData);
        goalListView.setItems(items);
        updateCount(displayData.size());
    }
    
    private void filterGoals() {
        String searchText = searchField.getText();
        String statusStr = statusFilter.getValue();
        String timeframeStr = timeframeFilter.getValue();
        
        List<FitnessGoal> filtered = controller.getAllGoals();
        
        // Apply search filter
        if (searchText != null && !searchText.trim().isEmpty()) {
            filtered = controller.searchGoals(searchText);
        }
        
        // Apply status filter
        if (!statusStr.equals("All Goals")) {
            final List<FitnessGoal> searchResults = filtered;
            filtered = searchResults.stream()
                .filter(g -> {
                    switch (statusStr) {
                        case "Active": return !g.isCompleted() && !g.isOverdue();
                        case "Completed": return g.isCompleted();
                        case "Overdue": return g.isOverdue();
                        default: return true;
                    }
                })
                .collect(Collectors.toList());
        }
        
        // Apply timeframe filter
        if (!timeframeStr.equals("All Timeframes")) {
            final List<FitnessGoal> statusResults = filtered;
            GoalTimeframe timeframe = timeframeStr.equals("Short-term") ? 
                GoalTimeframe.SHORT_TERM : GoalTimeframe.LONG_TERM;
            filtered = statusResults.stream()
                .filter(g -> g.getTimeframe() == timeframe)
                .collect(Collectors.toList());
        }
        
        List<GoalDisplayData> displayData = filtered.stream()
                .map(GoalDisplayData::fromGoal)
                .collect(Collectors.toList());
        
        ObservableList<GoalDisplayData> items = FXCollections.observableArrayList(displayData);
        goalListView.setItems(items);
        updateCount(displayData.size());
    }
    
    private void displayGoalDetails(GoalDisplayData data) {
        VBox parent = (VBox) view.getCenter().lookup(".scroll-pane > .viewport > .content");
        if (parent == null) {
            ScrollPane scrollPane = (ScrollPane) ((VBox) view.getCenter()).getChildren().get(1);
            parent = (VBox) scrollPane.getContent();
        }
        
        parent.getChildren().clear();
        
        if (data == null) {
            Label placeholderLabel = new Label("Select a goal to view details");
            placeholderLabel.setFont(Font.font("System", 16));
            placeholderLabel.setTextFill(Color.web(TEXT_COLOR));
            placeholderLabel.setStyle("-fx-opacity: 0.5;");
            parent.getChildren().add(placeholderLabel);
            return;
        }
        
        // Goal Title
        Label nameLabel = new Label(data.title.toUpperCase());
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 24));
        nameLabel.setTextFill(Color.web(SECONDARY_COLOR));
        nameLabel.setWrapText(true);
        
        // Status Badge
        HBox statusBox = new HBox(10);
        statusBox.setAlignment(Pos.CENTER_LEFT);
        
        Label statusBadge = new Label(data.completed ? "✓ COMPLETED" : 
                                     data.overdue ? "⚠ OVERDUE" : "● ACTIVE");
        statusBadge.setFont(Font.font("System", FontWeight.BOLD, 12));
        statusBadge.setTextFill(Color.WHITE);
        statusBadge.setPadding(new Insets(5, 10, 5, 10));
        statusBadge.setStyle(
            "-fx-background-color: " + 
            (data.completed ? SUCCESS_COLOR : data.overdue ? ERROR_COLOR : SECONDARY_COLOR) + ";" +
            "-fx-background-radius: 15;"
        );
        statusBox.getChildren().add(statusBadge);
        
        // Separator
        Region separator = new Region();
        separator.setPrefHeight(2);
        separator.setStyle("-fx-background-color: " + SECONDARY_COLOR + ";");
        
        VBox contentBox = new VBox(20);
        contentBox.setPadding(new Insets(10, 0, 0, 0));
        
        // Progress Section
        VBox progressSection = createProgressSection(data);
        contentBox.getChildren().add(progressSection);
        
        // Description
        if (data.description != null && !data.description.isEmpty()) {
            VBox descBox = createFieldBox("Description", data.description);
            contentBox.getChildren().add(descBox);
        }
        
        // Goal Details
        VBox detailsBox = new VBox(10);
        detailsBox.setStyle(
            "-fx-background-color: " + LIGHT_GRAY + ";" +
            "-fx-padding: 15;" +
            "-fx-background-radius: 5;"
        );
        
        addDetailRow(detailsBox, "Goal Type", data.goalType);
        addDetailRow(detailsBox, "Timeframe", data.timeframe);
        addDetailRow(detailsBox, "Target", String.format("%.0f %s", data.targetValue, data.unit));
        addDetailRow(detailsBox, "Target Date", data.targetDate.toString());
        addDetailRow(detailsBox, "Days Remaining", String.valueOf(data.daysRemaining));
        
        if (data.completed && data.completedAt != null) {
            addDetailRow(detailsBox, "Completed On", data.completedAt.toLocalDate().toString());
        }
        
        contentBox.getChildren().add(detailsBox);
        
        // Action Buttons
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_LEFT);
        buttonBox.setPadding(new Insets(10, 0, 0, 0));
        
        if (!data.completed) {
            Button editButton = new Button("Edit Goal");
            editButton.setStyle(
                "-fx-background-color: " + SECONDARY_COLOR + ";" +
                "-fx-text-fill: white;" +
                "-fx-padding: 8 20;" +
                "-fx-background-radius: 5;" +
                "-fx-cursor: hand;"
            );
            editButton.setOnAction(e -> showEditGoalDialog(data.id));
            
            Button completeButton = new Button("Mark Complete");
            completeButton.setStyle(
                "-fx-background-color: " + SUCCESS_COLOR + ";" +
                "-fx-text-fill: white;" +
                "-fx-padding: 8 20;" +
                "-fx-background-radius: 5;" +
                "-fx-cursor: hand;"
            );
            completeButton.setOnAction(e -> {
                controller.markGoalComplete(data.id);
                refreshGoalList();
                displayGoalDetails(null);
                showSuccessMessage("Goal marked as complete! 🎉");
            });
            
            buttonBox.getChildren().addAll(editButton, completeButton);
        }
        
        Button deleteButton = new Button("Delete Goal");
        deleteButton.setStyle(
            "-fx-background-color: " + ERROR_COLOR + ";" +
            "-fx-text-fill: white;" +
            "-fx-padding: 8 20;" +
            "-fx-background-radius: 5;" +
            "-fx-cursor: hand;"
        );
        deleteButton.setOnAction(e -> {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Delete Goal");
            confirm.setHeaderText("Delete " + data.title + "?");
            confirm.setContentText("This action cannot be undone.");
            
            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    controller.deleteGoal(data.id);
                    refreshGoalList();
                    displayGoalDetails(null);
                }
            });
        });
        
        buttonBox.getChildren().add(deleteButton);
        contentBox.getChildren().add(buttonBox);
        
        parent.getChildren().addAll(nameLabel, statusBox, separator, contentBox);
    }
    
    private VBox createProgressSection(GoalDisplayData data) {
        VBox section = new VBox(10);
        section.setStyle(
            "-fx-background-color: " + LIGHT_GRAY + ";" +
            "-fx-padding: 15;" +
            "-fx-background-radius: 5;"
        );
        
        Label progressLabel = new Label("Progress");
        progressLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        progressLabel.setTextFill(Color.web(TEXT_COLOR));
        
        // Progress text
        Label progressText = new Label(data.progressString);
        progressText.setFont(Font.font("System", FontWeight.BOLD, 18));
        progressText.setTextFill(Color.web(ACCENT_COLOR));
        
        // Progress bar
        ProgressBar progressBar = new ProgressBar(data.completionPercentage / 100.0);
        progressBar.setPrefWidth(Double.MAX_VALUE);
        progressBar.setPrefHeight(30);
        progressBar.setStyle(
            "-fx-accent: " + getProgressColor(data.completionPercentage) + ";"
        );
        
        // Percentage label
        Label percentageLabel = new Label(String.format("%.1f%%", data.completionPercentage));
        percentageLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        percentageLabel.setTextFill(Color.web(TEXT_COLOR));
        
        section.getChildren().addAll(progressLabel, progressText, progressBar, percentageLabel);
        return section;
    }
    
    private String getProgressColor(double percentage) {
        if (percentage >= 80) return SUCCESS_COLOR;
        if (percentage >= 40) return WARNING_COLOR;
        return ERROR_COLOR;
    }
    
    private void addDetailRow(VBox container, String label, String value) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        
        Label labelNode = new Label(label + ":");
        labelNode.setFont(Font.font("System", FontWeight.BOLD, 13));
        labelNode.setTextFill(Color.web(TEXT_COLOR));
        labelNode.setPrefWidth(120);
        
        Label valueNode = new Label(value);
        valueNode.setFont(Font.font("System", 13));
        valueNode.setTextFill(Color.web(TEXT_COLOR));
        valueNode.setWrapText(true);
        
        row.getChildren().addAll(labelNode, valueNode);
        container.getChildren().add(row);
    }
    
    private VBox createFieldBox(String fieldName, String fieldValue) {
        VBox fieldBox = new VBox(8);
        fieldBox.setStyle(
            "-fx-background-color: " + LIGHT_GRAY + ";" +
            "-fx-padding: 12;" +
            "-fx-background-radius: 5;"
        );
        
        Label fieldLabel = new Label(fieldName);
        fieldLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        fieldLabel.setTextFill(Color.web(TEXT_COLOR));
        
        Label fieldValueLabel = new Label(fieldValue);
        fieldValueLabel.setFont(Font.font("System", 13));
        fieldValueLabel.setTextFill(Color.web(TEXT_COLOR));
        fieldValueLabel.setWrapText(true);
        
        fieldBox.getChildren().addAll(fieldLabel, fieldValueLabel);
        return fieldBox;
    }
    
    private void showCreateGoalDialog() {
        Stage dialog = new Stage();
        dialog.setTitle("Create New Fitness Goal");
        dialog.initModality(javafx.stage.Modality.APPLICATION_MODAL);
        
        VBox dialogContent = new VBox(15);
        dialogContent.setPadding(new Insets(20));
        dialogContent.setStyle("-fx-background-color: white;");
        
        Label titleLabel = new Label("Create New Goal");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 20));
        titleLabel.setTextFill(Color.web(TEXT_COLOR));
        
        // Title field
        Label nameLabel = new Label("Goal Title *");
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        TextField nameField = new TextField();
        nameField.setPromptText("e.g., Complete 50 workouts");
        nameField.setStyle("-fx-border-color: " + SECONDARY_COLOR + "; -fx-border-radius: 3;");
        
        // Description field
        Label descLabel = new Label("Description");
        descLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        TextArea descArea = new TextArea();
        descArea.setPromptText("Optional description");
        descArea.setPrefRowCount(3);
        descArea.setWrapText(true);
        descArea.setStyle("-fx-border-color: " + SECONDARY_COLOR + "; -fx-border-radius: 3;");
        
        // Goal Type
        Label typeLabel = new Label("Goal Type *");
        typeLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        ComboBox<GoalType> typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll(controller.getAllGoalTypes());
        typeCombo.setPromptText("Select goal type");
        typeCombo.setMaxWidth(Double.MAX_VALUE);
        typeCombo.setStyle("-fx-border-color: " + SECONDARY_COLOR + ";");
        
        // Category (for CATEGORY_WORKOUTS)
        Label categoryLabel = new Label("Exercise Category");
        categoryLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        ComboBox<ExerciseCategory> categoryCombo = new ComboBox<>();
        categoryCombo.getItems().addAll(controller.getAllCategories());
        categoryCombo.setMaxWidth(Double.MAX_VALUE);
        categoryCombo.setVisible(false);
        
        typeCombo.setOnAction(e -> {
            categoryCombo.setVisible(typeCombo.getValue() == GoalType.CATEGORY_WORKOUTS);
            categoryLabel.setVisible(typeCombo.getValue() == GoalType.CATEGORY_WORKOUTS);
        });
        
        // Target Value
        Label targetLabel = new Label("Target Value *");
        targetLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        Spinner<Integer> targetSpinner = new Spinner<>(1, 10000, 50);
        targetSpinner.setEditable(true);
        targetSpinner.setMaxWidth(Double.MAX_VALUE);
        
        // Timeframe
        Label timeframeLabel = new Label("Timeframe *");
        timeframeLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        ComboBox<GoalTimeframe> timeframeCombo = new ComboBox<>();
        timeframeCombo.getItems().addAll(controller.getAllTimeframes());
        timeframeCombo.setPromptText("Select timeframe");
        timeframeCombo.setMaxWidth(Double.MAX_VALUE);
        
        // Target Date
        Label dateLabel = new Label("Target Date *");
        dateLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        DatePicker datePicker = new DatePicker(LocalDate.now().plusMonths(3));
        datePicker.setMaxWidth(Double.MAX_VALUE);
        
        // Auto-update date based on timeframe
        timeframeCombo.setOnAction(e -> {
            if (timeframeCombo.getValue() != null) {
                int days = timeframeCombo.getValue().getDefaultDays();
                datePicker.setValue(LocalDate.now().plusDays(days));
            }
        });
        
        // Error label
        Label errorLabel = new Label();
        errorLabel.setTextFill(Color.RED);
        errorLabel.setVisible(false);
        
        // Buttons
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);
        
        Button cancelButton = new Button("Cancel");
        cancelButton.setStyle(
            "-fx-background-color: " + LIGHT_GRAY + ";" +
            "-fx-text-fill: " + TEXT_COLOR + ";" +
            "-fx-padding: 8 20;" +
            "-fx-cursor: hand;"
        );
        cancelButton.setOnAction(e -> dialog.close());
        
        Button saveButton = new Button("Create Goal");
        saveButton.setStyle(
            "-fx-background-color: " + SECONDARY_COLOR + ";" +
            "-fx-text-fill: white;" +
            "-fx-padding: 8 20;" +
            "-fx-cursor: hand;"
        );
        saveButton.setOnAction(e -> {
            try {
                String title = nameField.getText().trim();
                String description = descArea.getText().trim();
                GoalType goalType = typeCombo.getValue();
                GoalTimeframe timeframe = timeframeCombo.getValue();
                LocalDate targetDate = datePicker.getValue();
                double targetValue = targetSpinner.getValue();
                
                if (title.isEmpty()) {
                    errorLabel.setText("Title is required");
                    errorLabel.setVisible(true);
                    return;
                }
                
                if (goalType == null || timeframe == null || targetDate == null) {
                    errorLabel.setText("Please fill all required fields");
                    errorLabel.setVisible(true);
                    return;
                }
                
                ExerciseCategory category = null;
                if (goalType == GoalType.CATEGORY_WORKOUTS) {
                    category = categoryCombo.getValue();
                    if (category == null) {
                        errorLabel.setText("Please select an exercise category");
                        errorLabel.setVisible(true);
                        return;
                    }
                }
                
                controller.createGoal(title, description, goalType, targetValue, 
                                    timeframe, targetDate, category);
                
                refreshGoalList();
                dialog.close();
                showSuccessMessage("Goal created successfully!");
                
            } catch (Exception ex) {
                errorLabel.setText("Error: " + ex.getMessage());
                errorLabel.setVisible(true);
            }
        });
        
        buttonBox.getChildren().addAll(cancelButton, saveButton);
        
        dialogContent.getChildren().addAll(
            titleLabel,
            nameLabel, nameField,
            descLabel, descArea,
            typeLabel, typeCombo,
            categoryLabel, categoryCombo,
            targetLabel, targetSpinner,
            timeframeLabel, timeframeCombo,
            dateLabel, datePicker,
            errorLabel,
            buttonBox
        );
        
        ScrollPane scrollPane = new ScrollPane(dialogContent);
        scrollPane.setFitToWidth(true);
        
        Scene dialogScene = new Scene(scrollPane, 450, 650);
        dialog.setScene(dialogScene);
        dialog.show();
    }
    
    private void showEditGoalDialog(String goalId) {
        FitnessGoal goal = controller.getGoalById(goalId);
        if (goal == null) return;
        
        Stage dialog = new Stage();
        dialog.setTitle("Edit Goal");
        dialog.initModality(javafx.stage.Modality.APPLICATION_MODAL);
        
        VBox dialogContent = new VBox(15);
        dialogContent.setPadding(new Insets(20));
        dialogContent.setStyle("-fx-background-color: white;");
        
        Label titleLabel = new Label("Edit Goal");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 20));
        
        // Title
        Label nameLabel = new Label("Goal Title *");
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        TextField nameField = new TextField(goal.getTitle());
        
        // Description
        Label descLabel = new Label("Description");
        descLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        TextArea descArea = new TextArea(goal.getDescription());
        descArea.setPrefRowCount(3);
        descArea.setWrapText(true);
        
        // Target Value
        Label targetLabel = new Label("Target Value *");
        targetLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        Spinner<Integer> targetSpinner = new Spinner<>(1, 10000, (int)goal.getTargetValue());
        targetSpinner.setEditable(true);
        targetSpinner.setMaxWidth(Double.MAX_VALUE);
        
        // Target Date
        Label dateLabel = new Label("Target Date *");
        dateLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        DatePicker datePicker = new DatePicker(goal.getTargetDate());
        datePicker.setMaxWidth(Double.MAX_VALUE);
        
        Label errorLabel = new Label();
        errorLabel.setTextFill(Color.RED);
        errorLabel.setVisible(false);
        
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);
        
        Button cancelButton = new Button("Cancel");
        cancelButton.setStyle("-fx-background-color: " + LIGHT_GRAY + ";");
        cancelButton.setOnAction(e -> dialog.close());
        
        Button saveButton = new Button("Save Changes");
        saveButton.setStyle("-fx-background-color: " + SECONDARY_COLOR + "; -fx-text-fill: white;");
        saveButton.setOnAction(e -> {
            try {
                String title = nameField.getText().trim();
                String description = descArea.getText().trim();
                double targetValue = targetSpinner.getValue();
                LocalDate targetDate = datePicker.getValue();
                
                if (title.isEmpty() || targetDate == null) {
                    errorLabel.setText("Please fill all required fields");
                    errorLabel.setVisible(true);
                    return;
                }
                
                controller.updateGoal(goalId, title, description, targetValue, targetDate);
                
                refreshGoalList();
                dialog.close();
                showSuccessMessage("Goal updated successfully!");
                displayGoalDetails(null);
                
            } catch (Exception ex) {
                errorLabel.setText("Error: " + ex.getMessage());
                errorLabel.setVisible(true);
            }
        });
        
        buttonBox.getChildren().addAll(cancelButton, saveButton);
        
        dialogContent.getChildren().addAll(
            titleLabel,
            nameLabel, nameField,
            descLabel, descArea,
            targetLabel, targetSpinner,
            dateLabel, datePicker,
            errorLabel,
            buttonBox
        );
        
        Scene dialogScene = new Scene(dialogContent, 400, 450);
        dialog.setScene(dialogScene);
        dialog.show();
    }
    
    private void showSuccessMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private void updateCount(int count) {
        countLabel.setText(count + " goal" + (count != 1 ? "s" : ""));
    }
    
    public BorderPane getView() {
        return view;
    }
    
    /**
     * Refresh the view - call this after workouts are completed to update progress
     */
    public void refresh() {
        controller.updateAllGoalsProgress();
        refreshGoalList();
    }
    
    /**
     * Display data class for goals
     */
    private static class GoalDisplayData {
        public final String id;
        public final String title;
        public final String description;
        public final String goalType;
        public final String timeframe;
        public final double targetValue;
        public final double currentProgress;
        public final String unit;
        public final LocalDate targetDate;
        public final boolean completed;
        public final boolean overdue;
        public final double completionPercentage;
        public final String progressString;
        public final long daysRemaining;
        public final java.time.LocalDateTime completedAt;
        
        private GoalDisplayData(String id, String title, String description, String goalType,
                              String timeframe, double targetValue, double currentProgress,
                              String unit, LocalDate targetDate, boolean completed, boolean overdue,
                              double completionPercentage, String progressString, long daysRemaining,
                              java.time.LocalDateTime completedAt) {
            this.id = id;
            this.title = title;
            this.description = description;
            this.goalType = goalType;
            this.timeframe = timeframe;
            this.targetValue = targetValue;
            this.currentProgress = currentProgress;
            this.unit = unit;
            this.targetDate = targetDate;
            this.completed = completed;
            this.overdue = overdue;
            this.completionPercentage = completionPercentage;
            this.progressString = progressString;
            this.daysRemaining = daysRemaining;
            this.completedAt = completedAt;
        }
        
        public static GoalDisplayData fromGoal(FitnessGoal goal) {
            return new GoalDisplayData(
                goal.getId(),
                goal.getTitle(),
                goal.getDescription() != null ? goal.getDescription() : "",
                goal.getGoalType().getDisplayName(),
                goal.getTimeframe().getDisplayName(),
                goal.getTargetValue(),
                goal.getCurrentProgress(),
                goal.getGoalType().getUnit(),
                goal.getTargetDate(),
                goal.isCompleted(),
                goal.isOverdue(),
                goal.getCompletionPercentage(),
                goal.getProgressString(),
                goal.getDaysRemaining(),
                goal.getCompletedAt()
            );
        }
    }
    
    /**
     * Custom cell for goal list
     */
    private class GoalCell extends ListCell<GoalDisplayData> {
        private static final String NORMAL_STYLE =
            "-fx-background-color: transparent; -fx-border-color: transparent;";
        private static final String SELECTED_STYLE =
            "-fx-background-color: transparent; -fx-border-color: #2196f3; -fx-border-width: 2; -fx-border-radius: 5;";

        @Override
        protected void updateItem(GoalDisplayData data, boolean empty) {
            super.updateItem(data, empty);
            
            if (empty || data == null) {
                setText(null);
                setGraphic(null);
                setStyle("");
            } else {
                VBox content = new VBox(5);
                content.setPadding(new Insets(8));
                
                // Title with status indicator
                HBox titleBox = new HBox(8);
                titleBox.setAlignment(Pos.CENTER_LEFT);
                
                Label statusDot = new Label("●");
                statusDot.setFont(Font.font("System", 10));
                statusDot.setTextFill(Color.web(
                    data.completed ? SUCCESS_COLOR : 
                    data.overdue ? ERROR_COLOR : SECONDARY_COLOR
                ));
                
                Label nameLabel = new Label(data.title);
                nameLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
                nameLabel.setTextFill(Color.web(TEXT_COLOR));
                
                titleBox.getChildren().addAll(statusDot, nameLabel);
                
                // Progress info
                Label progressLabel = new Label(
                    String.format("%.0f%% • %s", data.completionPercentage, data.timeframe)
                );
                progressLabel.setFont(Font.font("System", 12));
                progressLabel.setTextFill(Color.web(SECONDARY_COLOR));
                
                // Mini progress bar
                ProgressBar miniBar = new ProgressBar(data.completionPercentage / 100.0);
                miniBar.setPrefWidth(280);
                miniBar.setPrefHeight(6);
                miniBar.setStyle("-fx-accent: " + getProgressColor(data.completionPercentage) + ";");
                
                content.getChildren().addAll(titleBox, progressLabel, miniBar);
                setGraphic(content);
                
                // Hover effect
                setOnMouseEntered(e -> setStyle("-fx-background-color: " + LIGHT_GRAY + ";"));
                setOnMouseExited(e -> {
                    if (!isSelected()) {
                        setStyle("");
                    }
                });
                
                // Selection effect
                if (isSelected()) {
                    setStyle(SELECTED_STYLE);
                } else {
                    setStyle(NORMAL_STYLE);
                }
            }
        }
    }
}
