package com.gps.workout_view;

import com.gps.workout_data.WorkoutParameters;
import com.gps.workout_controller.TrainingPlanController;
import com.gps.workout_data.MuscleGroup;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;


import java.util.stream.Collectors;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class TrainingPlanPanel {

    private BorderPane view;
    private Label countLabel;
    private TrainingPlanController controller;

    // Color scheme
    private static final String PRIMARY_COLOR = "#FFFFFF";
    private static final String SECONDARY_COLOR = "#2196F3";
    private static final String ACCENT_COLOR = "#1976D2";
    private static final String TEXT_COLOR = "#212121";
    private static final String LIGHT_GRAY = "#F5F5F5";

    public TrainingPlanPanel(TrainingPlanController controller) {
        this.controller = controller;
        view = new BorderPane();
        view.setStyle("-fx-background-color: " + PRIMARY_COLOR + ";");
        initializeComponents();
    }

    private void initializeComponents() {
        // Top: Header
        VBox header = createHeader();
        view.setTop(header);

        // Center: Placeholder
        Label placeholder = new Label("Generated training plan will appear here.");
        placeholder.setFont(Font.font("System", 18));
        placeholder.setTextFill(Color.web(TEXT_COLOR));
        placeholder.setStyle("-fx-opacity: 0.6;");
        BorderPane.setAlignment(placeholder, Pos.CENTER);
        view.setCenter(placeholder);
    }

    private VBox createHeader() {
        VBox header = new VBox();
        header.setStyle("-fx-background-color: " + SECONDARY_COLOR + "; -fx-padding: 20;");
        header.setAlignment(Pos.CENTER);

        Label titleLabel = new Label("Training Plan Generator");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.WHITE);

        countLabel = new Label("0 plans");
        countLabel.setFont(Font.font("System", 14));
        countLabel.setTextFill(Color.WHITE);
        countLabel.setStyle("-fx-opacity: 0.9;");

        // Generate Training Plan Button
        Button generateButton = new Button("Generate Training Plan");
        generateButton.setFont(Font.font("System", FontWeight.BOLD, 14));
        generateButton.setStyle(
                "-fx-background-color: white;" +
                        "-fx-text-fill: " + SECONDARY_COLOR + ";" +
                        "-fx-padding: 10 20;" +
                        "-fx-background-radius: 5;" +
                        "-fx-cursor: hand;"
        );
        generateButton.setOnMouseEntered(e ->
                generateButton.setStyle(
                        "-fx-background-color: " + LIGHT_GRAY + ";" +
                                "-fx-text-fill: " + ACCENT_COLOR + ";" +
                                "-fx-padding: 10 20;" +
                                "-fx-background-radius: 5;" +
                                "-fx-cursor: hand;"
                )
        );
        generateButton.setOnMouseExited(e ->
                generateButton.setStyle(
                        "-fx-background-color: white;" +
                                "-fx-text-fill: " + SECONDARY_COLOR + ";" +
                                "-fx-padding: 10 20;" +
                                "-fx-background-radius: 5;" +
                                "-fx-cursor: hand;"
                )
        );
        // This is the new action
        generateButton.setOnAction(e -> showGeneratePlanDialog());

        VBox.setMargin(generateButton, new Insets(10, 0, 0, 0));

        header.getChildren().addAll(titleLabel, countLabel, generateButton);
        return header;
    }

    /**
     * Shows the dialog to get parameters for generating a training plan.
     * UI is based on WorkoutParameters.java and styled like the Add Exercise dialog.
     */
    private void showGeneratePlanDialog() {
        Stage dialog = new Stage();
        dialog.setTitle("Generate New Training Plan");
        dialog.initModality(Modality.APPLICATION_MODAL);

        VBox dialogContent = new VBox(15);
        dialogContent.setPadding(new Insets(20));
        dialogContent.setStyle("-fx-background-color: white;");
        dialogContent.setPrefWidth(450);

        // Title
        Label titleLabel = new Label("Plan Parameters");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 20));
        titleLabel.setTextFill(Color.web(TEXT_COLOR));

        // --- Form Fields based on WorkoutParameters.java ---

        // Fitness Level
        Label fitnessLabel = new Label("Fitness Level *");
        fitnessLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        ComboBox<String> fitnessCombo = new ComboBox<>();
        fitnessCombo.getItems().addAll("Beginner", "Intermediate", "Advanced");
        fitnessCombo.setPromptText("Select your fitness level");
        fitnessCombo.setMaxWidth(Double.MAX_VALUE);
        fitnessCombo.setStyle("-fx-border-color: " + SECONDARY_COLOR + ";");

        // Goal
        Label goalLabel = new Label("Primary Goal *");
        goalLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        ComboBox<String> goalCombo = new ComboBox<>();
        goalCombo.getItems().addAll("Strength", "Hypertrophy", "Endurance", "Weight Loss", "General Fitness");
        goalCombo.setPromptText("Select your primary goal");
        goalCombo.setMaxWidth(Double.MAX_VALUE);
        goalCombo.setStyle("-fx-border-color: " + SECONDARY_COLOR + ";");

        // Duration (Weeks) & Frequency (per Week)
        HBox durationBox = new HBox(10);

        VBox weeksBox = new VBox(5);
        Label weeksLabel = new Label("Plan Duration (Weeks) *");
        weeksLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        Spinner<Integer> weeksSpinner = new Spinner<>(1, 12, 4); // min, max, default
        weeksSpinner.setStyle("-fx-border-color: " + SECONDARY_COLOR + "; -fx-border-radius: 3;");
        weeksBox.getChildren().addAll(weeksLabel, weeksSpinner);
        HBox.setHgrow(weeksBox, Priority.ALWAYS);

        VBox freqBox = new VBox(5);
        Label freqLabel = new Label("Workouts per Week *");
        freqLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        Spinner<Integer> freqSpinner = new Spinner<>(1, 7, 3); // min, max, default
        freqSpinner.setStyle("-fx-border-color: " + SECONDARY_COLOR + "; -fx-border-radius: 3;");
        freqBox.getChildren().addAll(freqLabel, freqSpinner);
        HBox.setHgrow(freqBox, Priority.ALWAYS);

        durationBox.getChildren().addAll(weeksBox, freqBox);

        // Session Duration
        Label sessionLabel = new Label("Session Duration (Minutes) *");
        sessionLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        Spinner<Integer> sessionSpinner = new Spinner<>(15, 120, 45, 15); // min, max, default, step
        sessionSpinner.setStyle("-fx-border-color: " + SECONDARY_COLOR + "; -fx-border-radius: 3;");

        // Target Muscle Groups (multi-select)
        Label musclesLabel = new Label("Target Muscle Groups (Optional)");
        musclesLabel.setFont(Font.font("System", FontWeight.BOLD, 12));

        VBox musclesBox = new VBox(5);
        musclesBox.setPadding(new Insets(5));
        List<CheckBox> muscleCheckBoxes = new ArrayList<>();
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

        // Available Equipment
        Label equipLabel = new Label("Available Equipment (Optional)");
        equipLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        TextField equipField = new TextField();
        equipField.setPromptText("e.g., barbell, dumbbells, bodyweight");
        equipField.setStyle("-fx-border-color: " + SECONDARY_COLOR + "; -fx-border-radius: 3;");

        // Start Date
        Label dateLabel = new Label("Start Date *");
        dateLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        DatePicker startDatePicker = new DatePicker(LocalDate.now());
        startDatePicker.setMaxWidth(Double.MAX_VALUE);
        startDatePicker.setStyle("-fx-border-color: " + SECONDARY_COLOR + ";");

        // Additional Notes
        Label notesLabel = new Label("Additional Notes (Optional)");
        notesLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        TextArea notesArea = new TextArea();
        notesArea.setPromptText("e.g., focus on upper chest, avoid squats...");
        notesArea.setPrefRowCount(3);
        notesArea.setWrapText(true);
        notesArea.setStyle("-fx-border-color: " + SECONDARY_COLOR + "; -fx-border-radius: 3;");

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

        Button generateButton = new Button("Generate");
        generateButton.setStyle(
                "-fx-background-color: " + SECONDARY_COLOR + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-padding: 8 20;" +
                        "-fx-cursor: hand;"
        );
        generateButton.setOnAction(e -> {
            // --- Validation ---
            if (fitnessCombo.getValue() == null || goalCombo.getValue() == null || startDatePicker.getValue() == null) {
                errorLabel.setText("Por favor, preencha todos os campos obrigatórios (*)");
                errorLabel.setVisible(true);
                return;
            }

            // Esconde o erro se a validação passar
            errorLabel.setVisible(false);

            // --- PASSO 1: CONSTRUIR O OBJETO WorkoutParameters ---

            // Recolhe os grupos musculares selecionados
// Recolhe os grupos musculares selecionados (como STRINGS)
            List<String> targetMuscles = muscleCheckBoxes.stream()
                    .filter(CheckBox::isSelected)
                    .map(cb -> ((MuscleGroup) cb.getUserData()).name()) // <-- MUDANÇA AQUI
                    .collect(Collectors.toList());

            // Recolhe o equipamento
            List<String> equipment = Arrays.asList(equipField.getText().trim().split("\\s*,\\s*"))
                    .stream()
                    .filter(s -> !s.isEmpty()) // Remove strings vazias
                    .collect(Collectors.toList());

            // Usa o Builder da tua classe WorkoutParameters (que já existe!)
// Usa o Builder da tua classe WorkoutParameters (que já existe!)
            WorkoutParameters params = new WorkoutParameters.Builder()
                    .fitnessLevel(fitnessCombo.getValue()) // Corrigido
                    .goal(goalCombo.getValue()) // Corrigido
                    .planDurationWeeks(weeksSpinner.getValue()) // Corrigido
                    .weeklyFrequency(freqSpinner.getValue()) // Corrigido
                    .sessionDurationMinutes(sessionSpinner.getValue()) // Corrigido
                    .startDate(startDatePicker.getValue()) // Corrigido
                    .targetMuscleGroups(targetMuscles) // Corrigido
                    .availableEquipment(equipment) // Corrigido
                    .additionalNotes(notesArea.getText().trim()) // Corrigido
                    .build();

            // --- PASSO 2: ENVIAR O OBJETO PARA O CONTROLADOR ---
            controller.generatePlan(params);

            // Close dialog on success
            dialog.close();
        });
//        generateButton.setOnAction(e -> {
//            // --- Validation ---
//            if (fitnessCombo.getValue() == null) {
//                errorLabel.setText("Fitness Level is required");
//                errorLabel.setVisible(true);
//                return;
//            }
//            if (goalCombo.getValue() == null) {
//                errorLabel.setText("Primary Goal is required");
//                errorLabel.setVisible(true);
//                return;
//            }
//            if (startDatePicker.getValue() == null) {
//                errorLabel.setText("Start Date is required");
//                errorLabel.setVisible(true);
//                return;
//            }
//
//            // --- Collect Data (as requested, not sending to LLM yet) ---
//            String fitnessLevel = fitnessCombo.getValue();
//            String goal = goalCombo.getValue();
//            int planDurationWeeks = weeksSpinner.getValue();
//            int weeklyFrequency = freqSpinner.getValue();
//            int sessionDuration = sessionSpinner.getValue();
//            LocalDate startDate = startDatePicker.getValue();
//
//            List<String> targetMuscles = new ArrayList<>();
//            for (CheckBox cb : muscleCheckBoxes) {
//                if (cb.isSelected()) {
//                    targetMuscles.add(cb.getText());
//                }
//            }
//
//            List<String> equipment = Arrays.asList(equipField.getText().trim().split("\\s*,\\s*"));
//            String notes = notesArea.getText().trim();
//
//            // For now, just print to console
//            System.out.println("--- Plan Generation Request (UI Only) ---");
//            System.out.println("Fitness Level: " + fitnessLevel);
//            System.out.println("Goal: " + goal);
//            System.out.println("Duration: " + planDurationWeeks + " weeks");
//            System.out.println("Frequency: " + weeklyFrequency + "x/week");
//            System.out.println("Session Length: " + sessionDuration + " mins");
//            System.out.println("Start Date: " + startDate);
//            System.out.println("Muscles: " + targetMuscles);
//            System.out.println("Equipment: " + equipment);
//            System.out.println("Notes: " + notes);
//
//            // Close dialog on success
//            controller.generateAndSavePlan(startDate);
//            dialog.close();
//
//            // In the future, this would call:
//            // controller.generatePlan(parameters);
//
//            // Show a temporary success message
////            Alert alert = new Alert(Alert.AlertType.INFORMATION);
////            alert.setTitle("Success (UI Test)");
////            alert.setHeaderText(null);
////            alert.setContentText("Plan parameters collected! (Check console for output)");
////            alert.showAndWait();
//
//
//
//        });

        buttonBox.getChildren().addAll(cancelButton, generateButton);

        // Add all components to dialog
        dialogContent.getChildren().addAll(
                titleLabel,
                fitnessLabel, fitnessCombo,
                goalLabel, goalCombo,
                durationBox,
                sessionLabel, sessionSpinner,
                musclesLabel, musclesScroll,
                equipLabel, equipField,
                dateLabel, startDatePicker,
                notesLabel, notesArea,
                errorLabel,
                buttonBox
        );

        // ScrollPane for the whole form in case it's too long
        ScrollPane formScrollPane = new ScrollPane(dialogContent);
        formScrollPane.setFitToWidth(true);
        formScrollPane.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");

        Scene dialogScene = new Scene(formScrollPane, 480, 700);
        dialog.setScene(dialogScene);
        dialog.show();
    }

    public BorderPane getView() {
        return view;
    }
}
