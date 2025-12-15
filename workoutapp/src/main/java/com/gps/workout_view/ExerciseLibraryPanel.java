package com.gps.workout_view;

import com.gps.workout_data.*;
import com.gps.workout_controller.ExerciseLibraryController;
import com.gps.workout_controller.WorkoutCalendarController;
import com.gps.workout_controller.LoginController; // Added for AC 1, 2, 3
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import javafx.stage.FileChooser;
import javafx.scene.Scene;

import java.io.File;
import java.io.IOException; // Added for AC 1, 2, 6 persistence
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ExerciseLibraryPanel extends VBox { // Extend VBox for easier centering logic

    private BorderPane view;
    private ExerciseLibraryController controller;
    private WorkoutCalendarController workoutCalendarController;
    private ListView<ExerciseDisplayData> exerciseListView;
    private VBox detailsContainer;
    private TextField searchField;
    private ComboBox<String> categoryFilter;
    private ComboBox<String> muscleGroupFilter;
    private ComboBox<String> sortFilter;
    private Label countLabel;

    // AC 4: New UI components for favorites filtering
    private ToggleButton favoriteFilterToggle;
    private boolean isFilteringFavorites = false; // State flag for filtering
    private Label emptyFavoritesLabel; // AC 4: Message for empty favorites

    // Color scheme
    private static final String PRIMARY_COLOR = "#FFFFFF";
    private static final String SECONDARY_COLOR = "#2196F3";
    private static final String ACCENT_COLOR = "#1976D2";
    private static final String TEXT_COLOR = "#212121";
    private static final String LIGHT_GRAY = "#F5F5F5";
    private static final String DELETE_COLOR = "#F44336"; // Red for delete action

    // Updated constructor to accept WorkoutCalendarController
    public ExerciseLibraryPanel(ExerciseLibraryController controller, WorkoutCalendarController workoutCalendarController) {
        this.controller = controller;
        this.workoutCalendarController = workoutCalendarController;

        view = new BorderPane();
        view.setStyle("-fx-background-color: " + PRIMARY_COLOR + ";");

        initializeComponents();
        refreshExerciseList();

        // The panel content is the BorderPane
        this.getChildren().add(view);
        VBox.setVgrow(view, Priority.ALWAYS);
    }

    private void initializeComponents() {
        // Top: Header
        VBox header = createHeader();
        view.setTop(header);

        // Left: Exercise List with filters
        VBox leftPanel = createExerciseListPanel();
        view.setLeft(leftPanel);

        // Center: Exercise Details (contains ScrollPane)
        VBox centerPanel = createDetailsPanel();
        view.setCenter(centerPanel);

        // AC 4: Add the empty favorites message to the center/bottom area
        emptyFavoritesLabel = new Label("No favorite exercises yet. Click the ❤️ icon next to an exercise to add it!");
        emptyFavoritesLabel.setFont(Font.font("System", 16));
        emptyFavoritesLabel.setTextFill(Color.GRAY);
        emptyFavoritesLabel.setVisible(false);
        VBox.setVgrow(emptyFavoritesLabel, Priority.ALWAYS); // Ensure it centers

        // The center panel now contains both the scroll pane and the empty label
        centerPanel.getChildren().add(emptyFavoritesLabel);
        centerPanel.setAlignment(Pos.CENTER);
    }

    private VBox createHeader() {
        VBox header = new VBox();
        header.setStyle("-fx-background-color: " + SECONDARY_COLOR + "; -fx-padding: 20;");
        header.setAlignment(Pos.CENTER);

        Label titleLabel = new Label("Exercise Library");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.WHITE);

        countLabel = new Label("0 exercises");
        countLabel.setFont(Font.font("System", 14));
        countLabel.setTextFill(Color.WHITE);
        countLabel.setStyle("-fx-opacity: 0.9;");

        // Add Exercise Button
        Button addButton = new Button("+ Add Exercise");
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
        addButton.setOnAction(e -> showAddExerciseDialog());

        VBox.setMargin(addButton, new Insets(10, 0, 0, 0));

        header.getChildren().addAll(titleLabel, countLabel, addButton);
        return header;
    }

    private VBox createExerciseListPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(15));
        panel.setPrefWidth(350);
        panel.setStyle("-fx-background-color: " + LIGHT_GRAY + ";");

        // Search box
        Label searchLabel = new Label("Search");
        searchLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        searchLabel.setTextFill(Color.web(TEXT_COLOR));

        searchField = new TextField();
        searchField.setPromptText("Search exercises...");
        searchField.setStyle("-fx-background-color: white; -fx-border-color: " + SECONDARY_COLOR +
                "; -fx-border-width: 2; -fx-border-radius: 5; -fx-background-radius: 5;");
        searchField.textProperty().addListener((obs, oldVal, newVal) -> filterExercises());

        // Category filter
        Label categoryLabel = new Label("Filter by Category");
        categoryLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        categoryLabel.setTextFill(Color.web(TEXT_COLOR));

        categoryFilter = new ComboBox<>();
        categoryFilter.getItems().add("All Categories");
        try {
            for (ExerciseCategory cat : controller.getAllCategories()) {
                categoryFilter.getItems().add(cat.name());
            }
        } catch (Exception e) {
            System.err.println("Could not load exercise categories: " + e.getMessage());
        }
        categoryFilter.setValue("All Categories");
        categoryFilter.setMaxWidth(Double.MAX_VALUE);
        categoryFilter.setStyle("-fx-background-color: white; -fx-border-color: " + SECONDARY_COLOR + ";");
        categoryFilter.setOnAction(e -> filterExercises());

        // Muscle group filter
        Label muscleLabel = new Label("Filter by Muscle Group");
        muscleLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        muscleLabel.setTextFill(Color.web(TEXT_COLOR));

        muscleGroupFilter = new ComboBox<>();
        muscleGroupFilter.getItems().add("All Muscle Groups");
        try {
            for (MuscleGroup mg : controller.getAllMuscleGroups()) {
                muscleGroupFilter.getItems().add(mg.name());
            }
        } catch (Exception e) {
            System.err.println("Could not load muscle groups: " + e.getMessage());
        }
        muscleGroupFilter.setValue("All Muscle Groups");
        muscleGroupFilter.setMaxWidth(Double.MAX_VALUE);
        muscleGroupFilter.setStyle("-fx-background-color: white; -fx-border-color: " + SECONDARY_COLOR + ";");
        muscleGroupFilter.setOnAction(e -> filterExercises());

        // AC 4: Favorites Filter Toggle
        favoriteFilterToggle = new ToggleButton("❤ Favorites");
        favoriteFilterToggle.setTooltip(new Tooltip("Show only exercises marked as favorite (AC 4)"));
        favoriteFilterToggle.setMaxWidth(Double.MAX_VALUE);
        favoriteFilterToggle.setStyle("-fx-background-color: white; -fx-border-color: " + SECONDARY_COLOR + ";");
        favoriteFilterToggle.setOnAction(e -> {
            isFilteringFavorites = favoriteFilterToggle.isSelected();
            filterExercises(); // Re-filter the list
        });

        Label sortLabel = new Label("Sort Order");
        sortLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        sortLabel.setTextFill(Color.web(TEXT_COLOR));

        sortFilter = new ComboBox<>();
        sortFilter.getItems().addAll("Default", "Name (A-Z)", "Name (Z-A)");
        sortFilter.setValue("Name (A-Z)");
        sortFilter.setMaxWidth(Double.MAX_VALUE);
        sortFilter.setStyle("-fx-background-color: white; -fx-border-color: " + SECONDARY_COLOR + ";");
        sortFilter.setOnAction(e -> filterExercises());

        // Exercise list
        Label listLabel = new Label("Exercises");
        listLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        listLabel.setTextFill(Color.web(TEXT_COLOR));

        exerciseListView = new ListView<>();
        // AC 3: Use a custom cell factory to allow the favorite button within the list item
        exerciseListView.setCellFactory(lv -> new ExerciseCell(controller));
        exerciseListView.setStyle("-fx-background-color: transparent; -fx-border-color: " + SECONDARY_COLOR +
                "; -fx-border-width: 2; -fx-border-radius: 5; -fx-background-radius: 5;");
        exerciseListView.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> displayExerciseDetails(newVal)
        );
        VBox.setVgrow(exerciseListView, Priority.ALWAYS);

        panel.getChildren().addAll(
                searchLabel, searchField,
                categoryLabel, categoryFilter,
                muscleLabel, muscleGroupFilter,
                favoriteFilterToggle, // AC 4: Added favorite toggle
                sortLabel, sortFilter,
                listLabel, exerciseListView
        );

        return panel;
    }

    private VBox createDetailsPanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(20));
        panel.setStyle("-fx-background-color: " + PRIMARY_COLOR + ";");

        Label detailsLabel = new Label("Exercise Details");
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

        // Only add the details label and scroll pane here. The emptyFavoritesLabel is added in initializeComponents.
        panel.getChildren().addAll(detailsLabel, scrollPane);
        return panel;
    }

    private void refreshExerciseList() {
        // Use filterExercises() with current state to ensure proper list refresh
        filterExercises();
    }

    private void filterExercises() {
        String searchText = searchField.getText();
        String categoryStr = categoryFilter.getValue();
        String muscleGroupStr = muscleGroupFilter.getValue();

        // Convert string selections to enum types
        ExerciseCategory category = null;
        if (!categoryStr.equals("All Categories")) {
            try {
                category = ExerciseCategory.valueOf(categoryStr);
            } catch (IllegalArgumentException e) {
                // Invalid category, ignore
            }
        }

        MuscleGroup muscleGroup = null;
        if (!muscleGroupStr.equals("All Muscle Groups")) {
            try {
                muscleGroup = MuscleGroup.valueOf(muscleGroupStr);
            } catch (IllegalArgumentException e) {
                // Invalid muscle group, ignore
            }
        }

        // Use controller to filter, including the new favorite status filter (AC 4)
        List<Exercise> filtered = controller.filterExercises(searchText, category, muscleGroup, isFilteringFavorites);
        List<ExerciseDisplayData> displayData = filtered.stream()
                .map(ExerciseDisplayData::fromExercise)
                .collect(Collectors.toList());

        // AC 4: Handle empty favorites list message and ScrollPane visibility (Java 11 compatible)
        ScrollPane scrollPane = null;

        // Java 11 FIX: Traditional instanceof check and explicit casting for center VBox
        if (view.getCenter() instanceof VBox) {
            VBox centerVBox = (VBox) view.getCenter();
            // ScrollPane is the second child (index 1) in the centerVBox
            if (centerVBox.getChildren().size() > 1 && centerVBox.getChildren().get(1) instanceof ScrollPane) {
                scrollPane = (ScrollPane) centerVBox.getChildren().get(1);
            }
        }

        if (isFilteringFavorites && displayData.isEmpty()) {
            exerciseListView.setVisible(false);
            if (scrollPane != null) scrollPane.setVisible(false);
            emptyFavoritesLabel.setVisible(true);
        } else {
            exerciseListView.setVisible(true);
            if (scrollPane != null) scrollPane.setVisible(true);
            emptyFavoritesLabel.setVisible(false);
        }

        String sortOption = sortFilter.getValue();
        if (sortOption != null) {
            switch (sortOption) {
                case "Name (A-Z)":
                    displayData.sort((e1, e2) -> e1.name.compareToIgnoreCase(e2.name));
                    break;
                case "Name (Z-A)":
                    displayData.sort((e1, e2) -> e2.name.compareToIgnoreCase(e1.name));
                    break;
                // "Default": Does nothing (keeps the original order)
            }
        }

        ObservableList<ExerciseDisplayData> items = FXCollections.observableArrayList(displayData);
        exerciseListView.setItems(items);
        updateCount(displayData.size());
    }

    private void displayExerciseDetails(ExerciseDisplayData data) {
        // Get the ScrollPane and its content VBox
        VBox parent = (VBox) view.getCenter().lookup(".scroll-pane > .viewport > .content");

        // Java 11 FIX: Traditional instanceof check and explicit casting for center VBox
        if (parent == null) {
            if (view.getCenter() instanceof VBox) {
                VBox centerVBox = (VBox) view.getCenter();
                if (centerVBox.getChildren().size() > 1 && centerVBox.getChildren().get(1) instanceof ScrollPane) {
                    ScrollPane scrollPane = (ScrollPane) centerVBox.getChildren().get(1);
                    parent = (VBox) scrollPane.getContent();
                } else {
                    return;
                }
            } else {
                return;
            }
        }

        parent.getChildren().clear();

        if (data == null) {
            Label placeholderLabel = new Label("Select an exercise to view details");
            placeholderLabel.setFont(Font.font("System", 16));
            placeholderLabel.setTextFill(Color.web(TEXT_COLOR));
            placeholderLabel.setStyle("-fx-opacity: 0.5;");
            parent.getChildren().add(placeholderLabel);
            return;
        }

        // Exercise Name (Title)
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

        // Image (if available)
        if (data.imagePath != null && !data.imagePath.isEmpty()) {
            try {
                ImageView imageView = loadExerciseImage(data.imagePath);
                if (imageView != null) {
                    VBox imageContainer = new VBox(10);
                    imageContainer.setAlignment(Pos.CENTER);
                    imageContainer.setStyle("-fx-background-color: " + LIGHT_GRAY + ";" +
                            "-fx-border-color: " + SECONDARY_COLOR + ";" +
                            "-fx-border-width: 2;" +
                            "-fx-border-radius: 5;" +
                            "-fx-background-radius: 5;" +
                            "-fx-padding: 15;");

                    imageContainer.getChildren().add(imageView);
                    contentBox.getChildren().add(imageContainer);
                }
            } catch (Exception e) {
                System.err.println("Error loading image: " + e.getMessage());
            }
        }

        // Category
        VBox categoryBox = createFieldBox("Category", data.category);
        contentBox.getChildren().add(categoryBox);

        // Description
        if (data.description != null && !data.description.isEmpty()) {
            VBox descBox = createFieldBox("Description", data.description);
            contentBox.getChildren().add(descBox);
        }

        // Target Muscles
        if (data.targetMuscles != null && !data.targetMuscles.isEmpty()) {
            VBox musclesBox = new VBox(8);

            Label musclesLabel = new Label("Target Muscles");
            musclesLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
            musclesLabel.setTextFill(Color.web(TEXT_COLOR));

            // Create tags/chips for each muscle
            FlowPane muscleTagsPane = new FlowPane(8, 8);
            String[] muscles = data.targetMuscles.split(", ");
            for (String muscle : muscles) {
                Label muscleTag = new Label(muscle);
                muscleTag.setStyle(
                        "-fx-background-color: " + SECONDARY_COLOR + ";" +
                                "-fx-text-fill: white;" +
                                "-fx-padding: 5 12;" +
                                "-fx-background-radius: 15;" +
                                "-fx-font-size: 12;"
                );
                muscleTagsPane.getChildren().add(muscleTag);
            }

            musclesBox.getChildren().addAll(musclesLabel, muscleTagsPane);
            contentBox.getChildren().add(musclesBox);
        }

        // Equipment
        if (data.equipment != null && !data.equipment.isEmpty()) {
            VBox equipBox = createFieldBox("Equipment", data.equipment);
            contentBox.getChildren().add(equipBox);
        }

        // ID (smaller, at the bottom)
        VBox idBox = new VBox(5);
        Label idLabel = new Label("Exercise ID");
        idLabel.setFont(Font.font("System", FontWeight.BOLD, 11));
        idLabel.setTextFill(Color.web(TEXT_COLOR));
        idLabel.setStyle("-fx-opacity: 0.6;");

        Label idValue = new Label(data.id);
        idValue.setFont(Font.font("System", 10));
        idValue.setTextFill(Color.web(TEXT_COLOR));
        idValue.setStyle("-fx-opacity: 0.5; -fx-font-family: monospace;");

        idBox.getChildren().addAll(idLabel, idValue);
        contentBox.getChildren().add(idBox);

        // --- NEW DELETE BUTTON ---
        Button deleteButton = new Button("Delete Exercise");
        deleteButton.setStyle(
                "-fx-background-color: " + DELETE_COLOR + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-padding: 8 20;" +
                        "-fx-background-radius: 5;" +
                        "-fx-cursor: hand;"
        );
        deleteButton.setOnAction(e -> confirmAndDeleteExercise(data));

        HBox buttonContainer = new HBox(deleteButton);
        buttonContainer.setAlignment(Pos.CENTER_LEFT);
        buttonContainer.setPadding(new Insets(20, 0, 0, 0));

        contentBox.getChildren().add(buttonContainer);
        // -------------------------

        parent.getChildren().addAll(nameLabel, separator1, contentBox);
    }

    private void confirmAndDeleteExercise(ExerciseDisplayData data) {
        // 1. Check if exercise is used in any workout
        Optional<Workout> usage = workoutCalendarController.findFirstWorkoutUsingExercise(data.id);

        if (usage.isPresent()) {
            Workout w = usage.get();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Cannot Delete Exercise");
            alert.setHeaderText("Exercise is currently in use");
            alert.setContentText(String.format("This exercise is used in the workout '%s' scheduled for %s.\nYou cannot delete it.",
                    w.getName(), w.getScheduledDate().toString()));
            alert.showAndWait();
            return;
        }

        // 2. Show confirmation dialog
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Deletion");
        confirmAlert.setHeaderText("Delete Exercise");
        confirmAlert.setContentText("Are you sure you want to remove this exercise?");

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            // 3. Perform deletion
            boolean removed = controller.removeExercise(data.id);
            if (removed) {
                // 4. Refresh UI
                refreshExerciseList();
                displayExerciseDetails(null); // Clear details view
                showSuccessMessage("Exercise deleted successfully.");
            } else {
                Alert errorAlert = new Alert(Alert.AlertType.ERROR);
                errorAlert.setTitle("Error");
                errorAlert.setContentText("Could not delete the exercise.");
                errorAlert.showAndWait();
            }
        }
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

    /**
     * Load exercise image from path
     * Supports both local file paths and URLs
     */
    private ImageView loadExerciseImage(String imagePath) {
        try {
            Image image = null;

            // Try to load as URL first
            if (imagePath.startsWith("http://") || imagePath.startsWith("https://")) {
                image = new Image(imagePath, true);
            } else {
                // Try as file path
                File imageFile = new File(imagePath);
                if (imageFile.exists()) {
                    image = new Image(imageFile.toURI().toString());
                } else {
                    // Try as resource
                    String resourcePath = getClass().getResource(imagePath) != null ?
                            getClass().getResource(imagePath).toString() : null;
                    if (resourcePath != null) {
                        image = new Image(resourcePath);
                    }
                }
            }

            if (image != null && !image.isError()) {
                ImageView imageView = new ImageView(image);
                imageView.setPreserveRatio(true);
                imageView.setFitWidth(300);
                imageView.setFitHeight(300);
                imageView.setStyle("-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 0);");
                return imageView;
            }
        } catch (Exception e) {
            System.err.println("Failed to load image from: " + imagePath + " - " + e.getMessage());
        }

        return null;
    }

    private void updateCount(int count) {
        countLabel.setText(count + " exercise" + (count != 1 ? "s" : ""));
    }

    /**
     * Show dialog to add a new exercise
     */
    private void showAddExerciseDialog() {
        Stage dialog = new Stage();
        dialog.setTitle("Add New Exercise");
        dialog.initModality(javafx.stage.Modality.APPLICATION_MODAL);

        VBox dialogContent = new VBox(15);
        dialogContent.setPadding(new Insets(20));
        dialogContent.setStyle("-fx-background-color: white;");

        // Title
        Label titleLabel = new Label("Create New Exercise");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 20));
        titleLabel.setTextFill(Color.web(TEXT_COLOR));

        // Name field
        Label nameLabel = new Label("Name *");
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        TextField nameField = new TextField();
        nameField.setPromptText("Enter exercise name");
        nameField.setStyle("-fx-border-color: " + SECONDARY_COLOR + "; -fx-border-radius: 3;");

        // Description field
        Label descLabel = new Label("Description");
        descLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        TextArea descArea = new TextArea();
        descArea.setPromptText("Enter exercise description");
        descArea.setPrefRowCount(3);
        descArea.setWrapText(true);
        descArea.setStyle("-fx-border-color: " + SECONDARY_COLOR + "; -fx-border-radius: 3;");

        // Category dropdown
        Label categoryLabel = new Label("Category *");
        categoryLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        ComboBox<ExerciseCategory> categoryCombo = new ComboBox<>();
        categoryCombo.getItems().addAll(controller.getAllCategories());
        categoryCombo.setPromptText("Select category");
        categoryCombo.setMaxWidth(Double.MAX_VALUE);
        categoryCombo.setStyle("-fx-border-color: " + SECONDARY_COLOR + ";");

        // Target Muscles (multi-select)
        Label musclesLabel = new Label("Target Muscles");
        musclesLabel.setFont(Font.font("System", FontWeight.BOLD, 12));

        VBox musclesBox = new VBox(5);
        List<CheckBox> muscleCheckBoxes = new java.util.ArrayList<>();
        for (MuscleGroup mg : controller.getAllMuscleGroups()) {
            CheckBox cb = new CheckBox(mg.name());
            cb.setUserData(mg);
            muscleCheckBoxes.add(cb);
            musclesBox.getChildren().add(cb);
        }
        ScrollPane musclesScroll = new ScrollPane(musclesBox);
        musclesScroll.setFitToWidth(true);
        musclesScroll.setPrefHeight(120);
        musclesScroll.setStyle("-fx-border-color: " + SECONDARY_COLOR + "; -fx-border-radius: 3;");

        // Equipment field
        Label equipLabel = new Label("Equipment");
        equipLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        TextField equipField = new TextField();
        equipField.setPromptText("Enter required equipment");
        equipField.setStyle("-fx-border-color: " + SECONDARY_COLOR + "; -fx-border-radius: 3;");

        // Image Path field with file chooser
        Label imageLabel = new Label("Exercise Image");
        imageLabel.setFont(Font.font("System", FontWeight.BOLD, 12));

        TextField imagePathField = new TextField();
        imagePathField.setPromptText("Select an image file...");
        imagePathField.setEditable(false);
        imagePathField.setStyle("-fx-border-color: " + SECONDARY_COLOR + "; -fx-border-radius: 3;");

        Button browseButton = new Button("Browse...");
        browseButton.setStyle(
                "-fx-background-color: " + SECONDARY_COLOR + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-padding: 5 15;" +
                        "-fx-cursor: hand;"
        );
        browseButton.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Select Exercise Image");
            fileChooser.getExtensionFilters().addAll(
                    new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"),
                    new FileChooser.ExtensionFilter("All Files", "*.*")
            );

            File selectedFile = fileChooser.showOpenDialog(dialog);
            if (selectedFile != null) {
                imagePathField.setText(selectedFile.getAbsolutePath());
            }
        });

        HBox imagePathBox = new HBox(10);
        HBox.setHgrow(imagePathField, Priority.ALWAYS);
        imagePathBox.getChildren().addAll(imagePathField, browseButton);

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

        Button saveButton = new Button("Save");
        saveButton.setStyle(
                "-fx-background-color: " + SECONDARY_COLOR + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-padding: 8 20;" +
                        "-fx-cursor: hand;"
        );
        saveButton.setOnAction(e -> {
            try {
                // Validate required fields
                String name = nameField.getText().trim();
                ExerciseCategory category = categoryCombo.getValue();

                if (name.isEmpty()) {
                    errorLabel.setText("Name is required");
                    errorLabel.setVisible(true);
                    return;
                }

                if (category == null) {
                    errorLabel.setText("Category is required");
                    errorLabel.setVisible(true);
                    return;
                }

                // Get optional fields
                String description = descArea.getText().trim();
                String equipment = equipField.getText().trim();
                String imagePath = imagePathField.getText().trim();

                // Get selected muscles
                List<MuscleGroup> targetMuscles = new java.util.ArrayList<>();
                for (CheckBox cb : muscleCheckBoxes) {
                    if (cb.isSelected()) {
                        targetMuscles.add((MuscleGroup) cb.getUserData());
                    }
                }

                // Call controller to add exercise
                controller.addExercise(name, description, category, targetMuscles, equipment, imagePath);

                // Refresh list and close dialog
                refreshExerciseList();
                dialog.close();

                // Show success message
                showSuccessMessage("Exercise added successfully!");

            } catch (IllegalArgumentException ex) {
                errorLabel.setText(ex.getMessage());
                errorLabel.setVisible(true);
            } catch (Exception ex) {
                errorLabel.setText("Error adding exercise: " + ex.getMessage());
                errorLabel.setVisible(true);
            }
        });

        buttonBox.getChildren().addAll(cancelButton, saveButton);

        // Add all components to dialog
        dialogContent.getChildren().addAll(
                titleLabel,
                nameLabel, nameField,
                descLabel, descArea,
                categoryLabel, categoryCombo,
                musclesLabel, musclesScroll,
                equipLabel, equipField,
                imageLabel, imagePathBox,
                errorLabel,
                buttonBox
        );

        Scene dialogScene = new Scene(dialogContent, 450, 700);
        dialog.setScene(dialogScene);
        dialog.show();
    }

    /**
     * Show success message
     */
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
     * Immutable display data for exercises
     * View uses this instead of Exercise instances directly
     */
    private static class ExerciseDisplayData {
        public final String id;
        public final String name;
        public final String description;
        public final String category;
        public final String targetMuscles;
        public final String equipment;
        public final String imagePath;

        private ExerciseDisplayData(String id, String name, String description,
                                    String category, String targetMuscles, String equipment,
                                    String imagePath) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.category = category;
            this.targetMuscles = targetMuscles;
            this.equipment = equipment;
            this.imagePath = imagePath;
        }

        /**
         * Create display data from an Exercise instance
         */
        public static ExerciseDisplayData fromExercise(Exercise exercise) {
            String targetMusclesStr = "";
            if (exercise.getTargetMuscles() != null && !exercise.getTargetMuscles().isEmpty()) {
                targetMusclesStr = exercise.getTargetMuscles().stream()
                        .map(Enum::name)
                        .collect(Collectors.joining(", "));
            }

            return new ExerciseDisplayData(
                    exercise.getId(),
                    exercise.getName(),
                    exercise.getDescription() != null ? exercise.getDescription() : "",
                    exercise.getCategory().name(),
                    targetMusclesStr,
                    exercise.getEquipment() != null ? exercise.getEquipment() : "",
                    exercise.getImagePath() != null ? exercise.getImagePath() : ""
            );
        }
    }

    // Custom cell for exercise list
    private class ExerciseCell extends ListCell<ExerciseDisplayData> {
        private static final String NORMAL_STYLE =
                "-fx-background-color: transparent; -fx-border-color: transparent;";
        private static final String SELECTED_STYLE =
                "-fx-background-color: transparent; -fx-border-color: #2196f3; -fx-border-width: 2; -fx-border-radius: 5;";

        private final ExerciseLibraryController controller;
        private final HBox contentBox = new HBox(10);
        private final Label nameLabel = new Label();
        private final Label categoryLabel = new Label();
        private final Button favoriteButton = new Button(); // AC 1: The favorite toggle button

        public ExerciseCell(ExerciseLibraryController controller) {
            this.controller = controller;
            contentBox.setPadding(new Insets(8));
            contentBox.setAlignment(Pos.CENTER_LEFT);

            // UZUN METİNLER İÇİN: satır kaydırmayı aç
            nameLabel.setWrapText(true);
            categoryLabel.setWrapText(true);

            // Label'ların max genişliğini ListView genişliğine bağla
            nameLabel.maxWidthProperty().bind(
                    ExerciseLibraryPanel.this.exerciseListView.widthProperty().subtract(80)
            );
            categoryLabel.maxWidthProperty().bind(
                    ExerciseLibraryPanel.this.exerciseListView.widthProperty().subtract(80)
            );

            VBox textContent = new VBox(5);
            textContent.getChildren().addAll(nameLabel, categoryLabel);

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            // AC 1: Setup the favorite button style
            favoriteButton.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
            favoriteButton.setFont(Font.font("System", FontWeight.BOLD, 18));
            favoriteButton.setPrefSize(30, 30);

            contentBox.getChildren().addAll(textContent, spacer, favoriteButton);


            prefWidthProperty().bind(
                    ExerciseLibraryPanel.this.exerciseListView.widthProperty().subtract(20)
            );
        }

        @Override
        protected void updateItem(ExerciseDisplayData data, boolean empty) {
            super.updateItem(data, empty);

            if (empty || data == null) {
                setText(null);
                setGraphic(null);
                setStyle("");
            } else {
                nameLabel.setText(data.name);
                nameLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
                nameLabel.setTextFill(Color.web(TEXT_COLOR));

                categoryLabel.setText(data.category);
                categoryLabel.setFont(Font.font("System", 12));
                categoryLabel.setTextFill(Color.web(SECONDARY_COLOR));

                // AC 3: Update the favorite icon state
                updateFavoriteIcon(data.id);

                // Set the action listener only once when item is not empty
                favoriteButton.setOnAction(e -> handleFavoriteToggle(data.id, data.name));

                setGraphic(contentBox);

                // Hover effect
                setOnMouseEntered(e -> setStyle("-fx-background-color: " + LIGHT_GRAY + ";"));
                setOnMouseExited(e -> {
                    if (!isSelected()) {
                        setStyle(NORMAL_STYLE);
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

        /**
         * AC 1, 2, 3: Updates the visual state of the favorite icon.
         */
        private void updateFavoriteIcon(String exerciseId) {
            User currentUser = LoginController.getCurrentUser();
            if (currentUser != null && currentUser.isFavoriteExercise(exerciseId)) {
                // AC 3: Filled state (Favorite)
                favoriteButton.setText("♥");
                favoriteButton.setTextFill(Color.web("#FFC107")); // Gold/Yellow
            } else {
                // AC 3: Unfilled state (Not Favorite)
                favoriteButton.setText("♡");
                favoriteButton.setTextFill(Color.web("#757575")); // Gray
            }
        }

        /**
         * AC 1, 2: Handles the click event for the favorite toggle.
         */
        private void handleFavoriteToggle(String exerciseId, String exerciseName) {
            try {
                boolean isFavorite = controller.toggleFavorite(exerciseId);

                // AC 3: Refresh the icon immediately
                updateFavoriteIcon(exerciseId);

                // AC 1, 2: Show confirmation
                if (isFavorite) {
                    showSuccessMessage(exerciseName + " added to favorites.");
                } else {
                    showSuccessMessage(exerciseName + " removed from favorites.");

                    // AC 4: If filtering is active, the list item must disappear
                    if (isFilteringFavorites) {
                        // Correctly access the outer class's filter method
                        ExerciseLibraryPanel.this.filterExercises();
                        displayExerciseDetails(null); // Clear details if the item disappears
                    }
                }
            } catch (IOException ex) {
                showErrorMessage("Error saving favorite status: " + ex.getMessage());
            } catch (IllegalStateException ex) {
                showErrorMessage("Login error: " + ex.getMessage());
            }
        }

        private void showSuccessMessage(String message) {
            Tooltip tooltip = new Tooltip(message);
            // Temporarily show a tooltip near the button as a brief confirmation
            favoriteButton.setTooltip(tooltip);
            tooltip.show(favoriteButton.getScene().getWindow(),
                    favoriteButton.localToScreen(0, 0).getX(),
                    favoriteButton.localToScreen(0, 0).getY() - 30);

            // Hide after a short delay
            javafx.animation.KeyFrame frame = new javafx.animation.KeyFrame(
                    javafx.util.Duration.seconds(1.5),
                    event -> tooltip.hide()
            );
            javafx.animation.Timeline timeline = new javafx.animation.Timeline(frame);
            timeline.play();
        }

        private void showErrorMessage(String message) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Favorite Status Update Failed");
            alert.setContentText(message);
            alert.showAndWait();
        }
    }
}
