package com.gps.workout_view;

import com.gps.workout_data.*;
import com.gps.workout_controller.WorkoutTemplateLibraryController;
import com.gps.workout_controller.ExerciseLibraryController;
import com.gps.workout_controller.WorkoutCalendarController;
import com.gps.workout_controller.LoginController; // <<<<<<<< Added for AC 5
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.scene.Scene;

import java.time.LocalDate;
import java.time.LocalTime;

import java.util.List;
import java.util.stream.Collectors;
import java.util.ArrayList;

public class WorkoutTemplateLibraryPanel {

    private BorderPane view;
    private WorkoutTemplateLibraryController controller;
    private ExerciseLibraryController exerciseLibraryController;
    private WorkoutCalendarController workoutCalendarController;
    private ListView<TemplateDisplayData> templateListView;
    private VBox detailsContainer;
    private TextField searchField;
    private ComboBox<String> durationFilter;
    private Label countLabel;

    // Color scheme
    private static final String PRIMARY_COLOR = "#FFFFFF";
    private static final String SECONDARY_COLOR = "#2196F3";
    private static final String ACCENT_COLOR = "#1976D2";
    private static final String TEXT_COLOR = "#212121";
    private static final String LIGHT_GRAY = "#F5F5F5";

    /*
        Instantiates BorderPane view
        calls initializeComponents

     */
    public WorkoutTemplateLibraryPanel(WorkoutTemplateLibraryController controller,
                                       WorkoutCalendarController workoutCalendarController,
                                       ExerciseLibraryController exerciseLibraryController) {
        this.controller = controller;
        this.exerciseLibraryController = exerciseLibraryController;
        this.workoutCalendarController = workoutCalendarController;
        view = new BorderPane();
        view.setStyle("-fx-background-color: " + PRIMARY_COLOR + ";");

        initializeComponents();
        refreshTemplateList();
    }

    /*
        Initialize VBox header, lefTPanel, centerPanel
     */
    private void initializeComponents() {
        // Top: Header
        VBox header = createHeader();
        view.setTop(header);

        // Left: Template List with filters
        VBox leftPanel = createTemplateListPanel();
        view.setLeft(leftPanel);

        // Center: Template Details
        VBox centerPanel = createDetailsPanel();
        view.setCenter(centerPanel);
    }

    private VBox createHeader() {
        VBox header = new VBox();
        header.setStyle("-fx-background-color: " + SECONDARY_COLOR + "; -fx-padding: 20;");
        header.setAlignment(Pos.CENTER);

        Label titleLabel = new Label("Workout Template Library");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.WHITE);

        countLabel = new Label("0 templates");
        countLabel.setFont(Font.font("System", 14));
        countLabel.setTextFill(Color.WHITE);
        countLabel.setStyle("-fx-opacity: 0.9;");

        // Add Template Button
        Button addButton = new Button("+ Add Template");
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
        addButton.setOnAction(e -> showAddTemplateDialog());

        VBox.setMargin(addButton, new Insets(10, 0, 0, 0));

        header.getChildren().addAll(titleLabel, countLabel, addButton);
        return header;
    }

    private VBox createTemplateListPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(15));
        panel.setPrefWidth(350);
        panel.setStyle("-fx-background-color: " + LIGHT_GRAY + ";");

        // Search box
        Label searchLabel = new Label("Search");
        searchLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        searchLabel.setTextFill(Color.web(TEXT_COLOR));

        searchField = new TextField();
        searchField.setPromptText("Search templates...");
        searchField.setStyle("-fx-background-color: white; -fx-border-color: " + SECONDARY_COLOR +
                "; -fx-border-width: 2; -fx-border-radius: 5; -fx-background-radius: 5;");
        searchField.textProperty().addListener((obs, oldVal, newVal) -> filterTemplates());

        // Duration filter
        Label durationLabel = new Label("Filter by Duration");
        durationLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        durationLabel.setTextFill(Color.web(TEXT_COLOR));

        durationFilter = new ComboBox<>();
        durationFilter.getItems().addAll(
                "All Durations",
                "Short (<30 min)",
                "Medium (30-60 min)",
                "Long (60+ min)"
        );
        durationFilter.setValue("All Durations");
        durationFilter.setMaxWidth(Double.MAX_VALUE);
        durationFilter.setStyle("-fx-background-color: white; -fx-border-color: " + SECONDARY_COLOR + ";");
        durationFilter.setOnAction(e -> filterTemplates());

        // Template list
        Label listLabel = new Label("Templates");
        listLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        listLabel.setTextFill(Color.web(TEXT_COLOR));

        templateListView = new ListView<>();
        templateListView.setCellFactory(lv -> new TemplateCell());
        templateListView.setStyle("-fx-background-color: transparent; -fx-border-color: " + SECONDARY_COLOR +
                "; -fx-border-width: 2; -fx-border-radius: 5; -fx-background-radius: 5;");
        templateListView.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> displayTemplateDetails(newVal)
        );
        VBox.setVgrow(templateListView, Priority.ALWAYS);

        panel.getChildren().addAll(
                searchLabel, searchField,
                durationLabel, durationFilter,
                listLabel, templateListView
        );

        return panel;
    }

    private VBox createDetailsPanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(20));
        panel.setStyle("-fx-background-color: " + PRIMARY_COLOR + ";");

        Label detailsLabel = new Label("Template Details");
        detailsLabel.setFont(Font.font("System", FontWeight.BOLD, 20));
        detailsLabel.setTextFill(Color.web(TEXT_COLOR));

        // ScrollPane to contain all details
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");

        // Container for all details
        VBox detailsContainer = new VBox(15);
        detailsContainer.setPadding(new Insets(10));
        detailsContainer.setStyle("-fx-background-color: " + PRIMARY_COLOR + ";");

        scrollPane.setContent(detailsContainer);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        panel.getChildren().addAll(detailsLabel, scrollPane);
        return panel;
    }

    private void refreshTemplateList() {
        List<WorkoutTemplate> templates = controller.getAllTemplates();
        List<TemplateDisplayData> displayData = templates.stream()
                .map(TemplateDisplayData::fromTemplate)
                .collect(Collectors.toList());
        ObservableList<TemplateDisplayData> items = FXCollections.observableArrayList(displayData);
        templateListView.setItems(items);
        updateCount(displayData.size());
    }

    private void filterTemplates() {
        String searchText = searchField.getText();
        String durationStr = durationFilter.getValue();

        List<WorkoutTemplate> filtered = controller.getAllTemplates();

        // Apply search filter
        if (searchText != null && !searchText.trim().isEmpty()) {
            filtered = controller.searchTemplates(searchText);
        }

        // Apply duration filter
        if (!durationStr.equals("All Durations")) {
            final List<WorkoutTemplate> searchResults = filtered;
            filtered = new ArrayList<>();

            for (WorkoutTemplate template : searchResults) {
                int duration = template.getEstimatedDurationMinutes();
                boolean matches = false;

                switch (durationStr) {
                    case "Short (<30 min)":
                        matches = duration < 30;
                        break;
                    case "Medium (30-60 min)":
                        matches = duration >= 30 && duration < 60;
                        break;
                    case "Long (60+ min)":
                        matches = duration >= 60;
                        break;
                }

                if (matches) {
                    filtered.add(template);
                }
            }
        }

        List<TemplateDisplayData> displayData = filtered.stream()
                .map(TemplateDisplayData::fromTemplate)
                .collect(Collectors.toList());

        ObservableList<TemplateDisplayData> items = FXCollections.observableArrayList(displayData);
        templateListView.setItems(items);
        updateCount(displayData.size());
    }

    private void displayTemplateDetails(TemplateDisplayData data) {
        // Get the ScrollPane and its content VBox
        VBox parent = (VBox) view.getCenter().lookup(".scroll-pane > .viewport > .content");
        if (parent == null) {
            // Fallback: find it through the structure
            ScrollPane scrollPane = (ScrollPane) ((VBox) view.getCenter()).getChildren().get(1);
            parent = (VBox) scrollPane.getContent();
        }

        parent.getChildren().clear();

        if (data == null) {
            Label placeholderLabel = new Label("Select a template to view details");
            placeholderLabel.setFont(Font.font("System", 16));
            placeholderLabel.setTextFill(Color.web(TEXT_COLOR));
            placeholderLabel.setStyle("-fx-opacity: 0.5;");
            parent.getChildren().add(placeholderLabel);
            return;
        }

        // Template Name (Title)
        Label nameLabel = new Label(data.name.toUpperCase());
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 24));
        nameLabel.setTextFill(Color.web(SECONDARY_COLOR));
        nameLabel.setWrapText(true);

        // Separator line
        Region separator1 = new Region();
        separator1.setPrefHeight(2);
        separator1.setStyle("-fx-background-color: " + SECONDARY_COLOR + ";");

        VBox contentBox = new VBox(20);
        contentBox.setPadding(new Insets(10, 0, 0, 0));

        // Duration
        VBox durationBox = createFieldBox("Estimated Duration", data.duration + " minutes");
        contentBox.getChildren().add(durationBox);

        // Description
        if (data.description != null && !data.description.isEmpty()) {
            VBox descBox = createFieldBox("Description", data.description);
            contentBox.getChildren().add(descBox);
        }

        // Exercises
        if (data.exercises != null && !data.exercises.isEmpty()) {
            VBox exercisesBox = new VBox(10);

            Label exercisesLabel = new Label("Exercises (" + data.exercises.size() + ")");
            exercisesLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
            exercisesLabel.setTextFill(Color.web(TEXT_COLOR));

            VBox exerciseListBox = new VBox(8);
            exerciseListBox.setStyle(
                    "-fx-background-color: " + LIGHT_GRAY + ";" +
                            "-fx-padding: 12;" +
                            "-fx-background-radius: 5;"
            );

            for (WorkoutExercise we : data.exercises) {
                Exercise exercise = exerciseLibraryController.getExerciseById(we.getExerciseId());
                String exerciseName = exercise != null ? exercise.getName() : "Unknown Exercise";

                HBox exerciseRow = new HBox(10);
                exerciseRow.setAlignment(Pos.CENTER_LEFT);

                Label exerciseLabel = new Label("• " + exerciseName);
                exerciseLabel.setFont(Font.font("System", FontWeight.BOLD, 13));
                exerciseLabel.setTextFill(Color.web(TEXT_COLOR));

                Label setsRepsLabel = new Label(we.getSets() + " sets × " + we.getReps() + " reps");
                setsRepsLabel.setFont(Font.font("System", 12));
                setsRepsLabel.setTextFill(Color.GRAY);

                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);

                exerciseRow.getChildren().addAll(exerciseLabel, spacer, setsRepsLabel);
                exerciseListBox.getChildren().add(exerciseRow);
            }

            exercisesBox.getChildren().addAll(exercisesLabel, exerciseListBox);
            contentBox.getChildren().add(exercisesBox);
        }

        // Notes
        if (data.notes != null && !data.notes.isEmpty()) {
            VBox notesBox = createFieldBox("Notes", data.notes);
            contentBox.getChildren().add(notesBox);
        }

        // Action Buttons
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_LEFT);
        buttonBox.setPadding(new Insets(10, 0, 0, 0));

        if (workoutCalendarController != null) {
            Button createWorkoutButton = new Button("Schedule Workout");
            createWorkoutButton.setStyle(
                    "-fx-background-color: " + SECONDARY_COLOR + ";" +
                            "-fx-text-fill: white;" +
                            "-fx-padding: 8 20;" +
                            "-fx-background-radius: 5;" +
                            "-fx-cursor: hand;"
            );
            createWorkoutButton.setOnAction(e -> showCreateWorkoutDialog(data));
            buttonBox.getChildren().add(createWorkoutButton);
        }

        Button deleteButton = new Button("Delete Template");
        deleteButton.setStyle(
                "-fx-background-color: #F44336;" +
                        "-fx-text-fill: white;" +
                        "-fx-padding: 8 20;" +
                        "-fx-background-radius: 5;" +
                        "-fx-cursor: hand;"
        );
        deleteButton.setOnAction(e -> {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Delete Template");
            confirm.setHeaderText("Delete " + data.name + "?");
            confirm.setContentText("This action cannot be undone.");

            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    controller.removeTemplate(data.name);
                    refreshTemplateList();
                    displayTemplateDetails(null);
                }
            });
        });

        buttonBox.getChildren().add(deleteButton);
        contentBox.getChildren().add(buttonBox);

        // Add all to parent
        parent.getChildren().addAll(nameLabel, separator1, contentBox);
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

    private void updateCount(int count) {
        countLabel.setText(count + " template" + (count != 1 ? "s" : ""));
    }

    // Dialog for adding a new Template to Library
    private void showAddTemplateDialog() {
        Stage dialog = new Stage();
        dialog.setTitle("Add New Workout Template");
        dialog.initModality(javafx.stage.Modality.APPLICATION_MODAL);

        VBox dialogContent = new VBox(15);
        dialogContent.setPadding(new Insets(20));
        dialogContent.setStyle("-fx-background-color: white;");

        Label titleLabel = new Label("Create New Workout Template");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 20));
        titleLabel.setTextFill(Color.web(TEXT_COLOR));

        Label nameLabel = new Label("Template Name *");
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        TextField nameField = new TextField();
        nameField.setPromptText("Enter template name");
        nameField.setStyle("-fx-border-color: " + SECONDARY_COLOR + "; -fx-border-radius: 3;");

        Label descLabel = new Label("Description");
        descLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        TextArea descArea = new TextArea();
        descArea.setPromptText("Enter template description");
        descArea.setPrefRowCount(3);
        descArea.setWrapText(true);
        descArea.setStyle("-fx-border-color: " + SECONDARY_COLOR + "; -fx-border-radius: 3;");

        Label durationLabel = new Label("Estimated Duration (minutes) *");
        durationLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        Spinner<Integer> durationSpinner = new Spinner<>(15, 180, 45, 5);
        durationSpinner.setStyle("-fx-border-color: " + SECONDARY_COLOR + "; -fx-border-radius: 3;");
        durationSpinner.setEditable(true);

        // -- BEGIN: Exercise Selection Controls --
        Label exercisesLabel = new Label("Exercises");
        exercisesLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        Label exercisesNote = new Label("(Select exercises and specify sets & reps)");
        exercisesNote.setFont(Font.font("System", 11));
        exercisesNote.setStyle("-fx-opacity: 0.6;");

        // AC 5: Use the prioritized list (Favorites at top) for selection
        ObservableList<Exercise> availableExercises = FXCollections.observableArrayList(
                exerciseLibraryController.getPrioritizedExercises()
        );

        ListView<Exercise> exerciseListView = new ListView<>(availableExercises);
        exerciseListView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        exerciseListView.setMaxHeight(120);
        exerciseListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Exercise ex, boolean empty) {
                super.updateItem(ex, empty);

                if (empty || ex == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    // AC 5: Visually distinguish favorites
                    String name = ex.getName();
                    User currentUser = LoginController.getCurrentUser();
                    if (currentUser != null && currentUser.isFavoriteExercise(ex.getId())) {
                        name = "⭐ " + name; // Prepend a star (Visual Distinction)
                        setStyle("-fx-font-weight: bold; -fx-text-fill: " + ACCENT_COLOR + ";");
                    } else {
                        setStyle(null);
                    }
                    setText(name);
                }
            }
        });

        // TableView for selected exercises and their sets/reps
        TableView<WorkoutExerciseRow> selectedExercisesTable = new TableView<>();
        selectedExercisesTable.setEditable(true);
        selectedExercisesTable.setMaxHeight(140);
        TableColumn<WorkoutExerciseRow, String> nameCol = new TableColumn<>("Exercise");
        nameCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().exercise.getName()));
        nameCol.setPrefWidth(150);

        TableColumn<WorkoutExerciseRow, Integer> setsCol = new TableColumn<>("Sets");
        setsCol.setCellValueFactory(data -> data.getValue().setsProperty().asObject());
        setsCol.setCellFactory(col -> new TableCell<>() {
            private final Spinner<Integer> spinner = new Spinner<>(1, 10, 3);
            {
                spinner.setPrefWidth(60);
                spinner.valueProperty().addListener((obs, oldVal, newVal) -> {
                    WorkoutExerciseRow row = getTableView().getItems().get(getIndex());
                    row.setSets(newVal);
                });
            }
            @Override
            protected void updateItem(Integer val, boolean empty) {
                super.updateItem(val, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    spinner.getValueFactory().setValue(val);
                    setGraphic(spinner);
                }
            }
        });

        TableColumn<WorkoutExerciseRow, Integer> repsCol = new TableColumn<>("Reps");
        repsCol.setCellValueFactory(data -> data.getValue().repsProperty().asObject());
        repsCol.setCellFactory(col -> new TableCell<>() {
            private final Spinner<Integer> spinner = new Spinner<>(1, 100, 10);
            {
                spinner.setPrefWidth(60);
                spinner.valueProperty().addListener((obs, oldVal, newVal) -> {
                    WorkoutExerciseRow row = getTableView().getItems().get(getIndex());
                    row.setReps(newVal);
                });
            }
            @Override
            protected void updateItem(Integer val, boolean empty) {
                super.updateItem(val, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    spinner.getValueFactory().setValue(val);
                    setGraphic(spinner);
                }
            }
        });

        selectedExercisesTable.getColumns().addAll(nameCol, setsCol, repsCol);

        // Add button
        Button addExercisesBtn = new Button("Add Selected Exercises");
        addExercisesBtn.setStyle("-fx-background-color: " + SECONDARY_COLOR + "; -fx-text-fill: white;");
        addExercisesBtn.setOnAction(e -> {
            for (Exercise selected : exerciseListView.getSelectionModel().getSelectedItems()) {
                boolean present = selectedExercisesTable.getItems().stream()
                        .anyMatch(row -> row.exercise.getId().equals(selected.getId()));
                if (!present) {
                    selectedExercisesTable.getItems().add(new WorkoutExerciseRow(selected));
                }
            }
        });

        // Remove button
        Button removeExerciseBtn = new Button("Remove Selected");
        removeExerciseBtn.setStyle("-fx-background-color: #F44336; -fx-text-fill: white;");
        removeExerciseBtn.setOnAction(e -> {
            WorkoutExerciseRow selected = selectedExercisesTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                selectedExercisesTable.getItems().remove(selected);
            }
        });

        HBox exerciseBtnBox = new HBox(10, addExercisesBtn, removeExerciseBtn);
        exerciseBtnBox.setAlignment(Pos.CENTER_LEFT);

        VBox exerciseChooserBox = new VBox(8,
                new Label("Choose from available exercises:"),
                exerciseListView,
                exerciseBtnBox,
                new Label("Exercises to include (set sets and reps):"),
                selectedExercisesTable
        );
        exerciseChooserBox.setPadding(new Insets(0, 0, 0, 0));
        // -- END: Exercise Selection Controls --

        Label notesLabel = new Label("Notes");
        notesLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        TextArea notesArea = new TextArea();
        notesArea.setPromptText("Additional notes or instructions");
        notesArea.setPrefRowCount(3);
        notesArea.setWrapText(true);
        notesArea.setStyle("-fx-border-color: " + SECONDARY_COLOR + "; -fx-border-radius: 3;");

        Label errorLabel = new Label();
        errorLabel.setTextFill(Color.RED);
        errorLabel.setVisible(false);

        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        Button cancelButton = new Button("Cancel");
        cancelButton.setStyle("-fx-background-color: " + LIGHT_GRAY + "; -fx-text-fill: " + TEXT_COLOR + "; -fx-padding: 8 20; -fx-cursor: hand;");
        cancelButton.setOnAction(e -> dialog.close());

        Button saveButton = new Button("Save");
        saveButton.setStyle("-fx-background-color: " + SECONDARY_COLOR + "; -fx-text-fill: white; -fx-padding: 8 20; -fx-cursor: hand;");
        saveButton.setOnAction(e -> {
            try {
                String name = nameField.getText().trim();
                if (name.isEmpty()) {
                    errorLabel.setText("Template name is required");
                    errorLabel.setVisible(true);
                    return;
                }
                String description = descArea.getText().trim();
                int duration = durationSpinner.getValue();
                String notes = notesArea.getText().trim();

                // Get selected and configured exercises
                List<WorkoutExercise> exercises = selectedExercisesTable.getItems().stream()
                        .map(row -> new WorkoutExercise(row.exercise.getId(), row.getSets(), row.getReps()))
                        .collect(Collectors.toList());

                if (exercises.isEmpty()) {
                    errorLabel.setText("Please add at least one exercise.");
                    errorLabel.setVisible(true);
                    return;
                }

                controller.addTemplate(name, description, exercises, duration, notes);

                refreshTemplateList();
                dialog.close();

                showSuccessMessage("Template added successfully!");

            } catch (IllegalArgumentException ex) {
                errorLabel.setText(ex.getMessage());
                errorLabel.setVisible(true);
            } catch (Exception ex) {
                errorLabel.setText("Error adding template: " + ex.getMessage());
                errorLabel.setVisible(true);
            }
        });

        buttonBox.getChildren().addAll(cancelButton, saveButton);

        dialogContent.getChildren().addAll(
                titleLabel,
                nameLabel, nameField,
                descLabel, descArea,
                durationLabel, durationSpinner,
                exercisesLabel, exercisesNote,
                exerciseChooserBox,
                notesLabel, notesArea,
                errorLabel,
                buttonBox
        );

        ScrollPane dialogScrollPane = new ScrollPane(dialogContent);
        dialogScrollPane.setFitToWidth(true);
        dialogScrollPane.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");

        Scene dialogScene = new Scene(dialogScrollPane, 480, 740);
        dialog.setScene(dialogScene);
        dialog.show();
    }

    // Helper class for TableView rows
    public static class WorkoutExerciseRow {
        public final Exercise exercise;
        private final javafx.beans.property.SimpleIntegerProperty sets;
        private final javafx.beans.property.SimpleIntegerProperty reps;

        public WorkoutExerciseRow(Exercise ex) {
            this.exercise = ex;
            this.sets = new javafx.beans.property.SimpleIntegerProperty(3); // default value
            this.reps = new javafx.beans.property.SimpleIntegerProperty(10); // default value
        }
        public int getSets() { return sets.get(); }
        public void setSets(int val) { sets.set(val); }
        public javafx.beans.property.SimpleIntegerProperty setsProperty() { return sets; }

        public int getReps() { return reps.get(); }
        public void setReps(int val) { reps.set(val); }
        public javafx.beans.property.SimpleIntegerProperty repsProperty() { return reps; }
    }

    private void showSuccessMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public BorderPane getView() {
        return view;
    }

    /**
     * Immutable display data for templates
     */
    private static class TemplateDisplayData {
        public final String name;
        public final String description;
        public final int duration;
        public final String notes;
        public final List<WorkoutExercise> exercises;

        private TemplateDisplayData(String name, String description, int duration,
                                    String notes, List<WorkoutExercise> exercises) {
            this.name = name;
            this.description = description;
            this.duration = duration;
            this.notes = notes;
            this.exercises = exercises;
        }

        public static TemplateDisplayData fromTemplate(WorkoutTemplate template) {
            return new TemplateDisplayData(
                    template.getName(),
                    template.getDescription() != null ? template.getDescription() : "",
                    template.getEstimatedDurationMinutes(),
                    template.getNotes() != null ? template.getNotes() : "",
                    template.getExercises() != null ? new ArrayList<>(template.getExercises()) : new ArrayList<>()
            );
        }
    }

    // Custom cell for template list
    private class TemplateCell extends ListCell<TemplateDisplayData> {
        private static final String NORMAL_STYLE =
                "-fx-background-color: transparent; -fx-border-color: transparent;";
        private static final String SELECTED_STYLE =
                "-fx-background-color: transparent; -fx-border-color: #2196f3; -fx-border-width: 2; -fx-border-radius: 5;";

        @Override
        protected void updateItem(TemplateDisplayData data, boolean empty) {
            super.updateItem(data, empty);

            if (empty || data == null) {
                setText(null);
                setGraphic(null);
                setStyle("");
            } else {
                VBox content = new VBox(5);
                content.setPadding(new Insets(8));

                Label nameLabel = new Label(data.name);
                nameLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
                nameLabel.setTextFill(Color.web(TEXT_COLOR));

                Label durationLabel = new Label(data.duration + " min • " + data.exercises.size() + " exercises");
                durationLabel.setFont(Font.font("System", 12));
                durationLabel.setTextFill(Color.web(SECONDARY_COLOR));

                content.getChildren().addAll(nameLabel, durationLabel);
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

    /**
     * Shows dialog to create a workout from template
     */
    private void showCreateWorkoutDialog(TemplateDisplayData data) {
        Stage dialog = new Stage();
        dialog.setTitle("Create Workout from Template");
        dialog.initModality(javafx.stage.Modality.APPLICATION_MODAL);

        VBox dialogContent = new VBox(15);
        dialogContent.setPadding(new Insets(20));
        dialogContent.setStyle("-fx-background-color: white;");

        Label titleLabel = new Label("Schedule Workout");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 20));
        titleLabel.setTextFill(Color.web(TEXT_COLOR));

        Label infoLabel = new Label("Creating workout from: " + data.name);
        infoLabel.setFont(Font.font("System", 14));
        infoLabel.setTextFill(Color.GRAY);
        infoLabel.setWrapText(true);

        // Date picker
        Label dateLabel = new Label("Workout Date *");
        dateLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        DatePicker datePicker = new DatePicker(LocalDate.now());
        datePicker.setMaxWidth(Double.MAX_VALUE);
        datePicker.setStyle("-fx-border-color: " + SECONDARY_COLOR + ";");

        // Time picker (using spinners for hours and minutes)
        Label timeLabel = new Label("Workout Time (Optional)");
        timeLabel.setFont(Font.font("System", FontWeight.BOLD, 12));

        HBox timeBox = new HBox(10);
        Spinner<Integer> hourSpinner = new Spinner<>(0, 23, 9);
        hourSpinner.setEditable(true);
        hourSpinner.setPrefWidth(70);

        Label colonLabel = new Label(":");
        colonLabel.setFont(Font.font("System", FontWeight.BOLD, 16));

        Spinner<Integer> minuteSpinner = new Spinner<>(0, 59, 0);
        minuteSpinner.setEditable(true);
        minuteSpinner.setPrefWidth(70);

        CheckBox includeTimeCheckBox = new CheckBox("Include time");
        includeTimeCheckBox.setSelected(true);

        timeBox.getChildren().addAll(hourSpinner, colonLabel, minuteSpinner, includeTimeCheckBox);
        timeBox.setAlignment(Pos.CENTER_LEFT);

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

        Button createButton = new Button("Create");
        createButton.setStyle(
                "-fx-background-color: " + SECONDARY_COLOR + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-padding: 8 20;" +
                        "-fx-cursor: hand;"
        );
        createButton.setOnAction(e -> {
            try {
                LocalDate selectedDate = datePicker.getValue();
                if (selectedDate == null) {
                    errorLabel.setText("Please select a date");
                    errorLabel.setVisible(true);
                    return;
                }

                // Create workout using controller
                Workout workout = controller.instantiateTemplate(data.name, selectedDate);

                // Set time if checkbox is selected
                if (includeTimeCheckBox.isSelected()) {
                    LocalTime workoutTime = LocalTime.of(
                            hourSpinner.getValue(),
                            minuteSpinner.getValue()
                    );
                    workout.setScheduledTime(workoutTime);
                }

                // Add to calendar via controller
                workoutCalendarController.addWorkout(workout);

                dialog.close();
                showSuccessMessage("Workout created and added to calendar!");

            } catch (Exception ex) {
                errorLabel.setText("Error creating workout: " + ex.getMessage());
                errorLabel.setVisible(true);
            }
        });

        buttonBox.getChildren().addAll(cancelButton, createButton);

        dialogContent.getChildren().addAll(
                titleLabel, infoLabel, dateLabel, datePicker,
                timeLabel, timeBox, errorLabel, buttonBox
        );

        Scene dialogScene = new Scene(dialogContent, 400, 350);
        dialog.setScene(dialogScene);
        dialog.show();
    }
}