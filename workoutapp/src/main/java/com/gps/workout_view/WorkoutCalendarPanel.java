package com.gps.workout_view;

import com.gps.workout_controller.WorkoutCalendarController;
import com.gps.workout_data.Workout;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javafx.scene.layout.Region;
import java.util.Optional;

import javafx.scene.control.Button;
import java.time.format.DateTimeFormatter;
import java.time.DayOfWeek;

import com.gps.workout_controller.ExerciseLibraryController;
import com.gps.workout_data.Exercise;
import com.gps.workout_data.WorkoutExercise;
import com.gps.workout_data.WorkoutStatus;
import com.gps.workout_data.SetCompletion;

import java.util.ArrayList;

public class WorkoutCalendarPanel {

    private static final java.time.DayOfWeek[] DAYS_OF_WEEK = java.time.DayOfWeek.values();
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("d MMM", Locale.getDefault());

    private final ExerciseLibraryController exerciseLibraryController;
    private final WorkoutCalendarController workoutCalendarController;
    private LocalDate currentWeek;

    private HBox daysContainer;
    private VBox historyContainer;
    private Map<java.time.DayOfWeek, VBox> dayColumns;
    private Label weekTitleLabel;

    public WorkoutCalendarPanel(WorkoutCalendarController workoutCalendarController, ExerciseLibraryController exerciseLibraryController) {
        this.workoutCalendarController = workoutCalendarController;
        this.exerciseLibraryController = exerciseLibraryController;
        this.currentWeek = LocalDate.now().with(DayOfWeek.MONDAY);
        this.dayColumns = new HashMap<>();
        this.workoutCalendarController.setView(this);
    }

    public VBox getView() {
        VBox container = new VBox(15);
        container.setPadding(new Insets(20));
        container.setStyle("-fx-background-color: #FAFAFA;");
        // FIX TASK 32: Ensure main container fills width
        container.setFillWidth(true);

        // 1. Calendar Section
        HBox navigationHeader = createNavigationHeader();

        // FIX TASK 32: Wrap calendar in a container that allows centering if window is huge
        VBox calendarWrapper = new VBox();
        calendarWrapper.setAlignment(Pos.CENTER);
        this.daysContainer = createWeeklyView();
        calendarWrapper.getChildren().add(this.daysContainer);
        VBox.setVgrow(calendarWrapper, Priority.ALWAYS);

        // 2. History Section (AC 5)
        Label historyLabel = new Label("Workout History");
        historyLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
        historyLabel.setPadding(new Insets(10, 0, 0, 0));

        this.historyContainer = new VBox(10);
        this.historyContainer.setStyle("-fx-background-color: white; -fx-padding: 15; -fx-background-radius: 5; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 0);");

        loadWorkoutsForWeek(currentWeek);
        refreshHistory();

        container.getChildren().addAll(navigationHeader, calendarWrapper, historyLabel, historyContainer);
        // Ensure calendar takes available space but respects its own constraints
        VBox.setVgrow(calendarWrapper, Priority.ALWAYS);

        return container;
    }

    private HBox createNavigationHeader() {
        HBox navigationBox = new HBox(10);
        navigationBox.setAlignment(Pos.CENTER);

        Button prevButton = new Button("<");
        prevButton.setFont(Font.font("System", FontWeight.BOLD, 18));
        prevButton.setStyle("-fx-cursor: hand; -fx-background-color: transparent; -fx-padding: 0 10;");
        prevButton.setOnAction(e -> changeWeek(-1));

        weekTitleLabel = new Label();
        weekTitleLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
        weekTitleLabel.setAlignment(Pos.CENTER);
        weekTitleLabel.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(weekTitleLabel, Priority.ALWAYS);

        Button nextButton = new Button(">");
        nextButton.setFont(Font.font("System", FontWeight.BOLD, 18));
        nextButton.setStyle("-fx-cursor: hand; -fx-background-color: transparent; -fx-padding: 0 10;");
        nextButton.setOnAction(e -> changeWeek(1));

        navigationBox.getChildren().addAll(prevButton, weekTitleLabel, nextButton);
        return navigationBox;
    }

    private void changeWeek(int weeksToAdd) {
        this.currentWeek = this.currentWeek.plusWeeks(weeksToAdd);
        refreshView();
    }

    private void updateTitleLabel() {
        LocalDate startOfWeek = this.currentWeek;
        LocalDate endOfWeek = this.currentWeek.plusDays(6);
        String title = String.format("Week from %s to %s",
                startOfWeek.format(DATE_FORMATTER),
                endOfWeek.format(DATE_FORMATTER)
        );
        if(weekTitleLabel != null) {
            weekTitleLabel.setText(title);
        }
    }

    private HBox createWeeklyView() {
        HBox hbox = new HBox(10);
        hbox.setPadding(new Insets(10));
        hbox.setStyle("-fx-background-color: #E0E0E0; -fx-border-radius: 5; -fx-background-radius: 5;");

        // FIX TASK 32: Center the columns when window is very large
        hbox.setAlignment(Pos.CENTER);

        for (int i = 0; i < 7; i++) {
            java.time.DayOfWeek day = DAYS_OF_WEEK[i];
            VBox dayColumn = new VBox(10);
            dayColumn.setPadding(new Insets(10));
            dayColumn.setStyle("-fx-background-color: #FFFFFF; -fx-border-radius: 5; -fx-background-radius: 5;");

            // FIX TASK 32: Define strict constraints for column width
            dayColumn.setMinWidth(120);
            dayColumn.setPrefWidth(150);
            dayColumn.setMaxWidth(220); // Prevent infinite stretching
            dayColumn.setPrefHeight(400);

            Label dayLabel = new Label(day.getDisplayName(TextStyle.SHORT, Locale.getDefault()));
            dayLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
            dayLabel.setMaxWidth(Double.MAX_VALUE);
            dayLabel.setAlignment(Pos.CENTER);
            dayLabel.setStyle("-fx-border-color: #BDBDBD; -fx-border-width: 0 0 1 0; -fx-padding: 5;");

            dayColumn.getChildren().add(dayLabel);
            hbox.getChildren().add(dayColumn);

            // FIX TASK 32: Use SOMETIMES instead of ALWAYS so it respects MaxWidth
            HBox.setHgrow(dayColumn, Priority.SOMETIMES);

            dayColumns.put(day, dayColumn);
        }
        return hbox;
    }

    public void refreshView() {
        System.out.println(">>> WorkoutCalendarPanel: Refreshing view...");
        clearWorkoutBlocks();
        loadWorkoutsForWeek(currentWeek);
        refreshHistory();
    }

    private void clearWorkoutBlocks() {
        for (VBox dayColumn : dayColumns.values()) {
            if (dayColumn.getChildren().size() > 1) {
                dayColumn.getChildren().remove(1, dayColumn.getChildren().size());
            }
        }
    }

    public void loadWorkoutsForWeek(LocalDate dateInWeek) {
        this.currentWeek = dateInWeek.with(DayOfWeek.MONDAY);
        updateTitleLabel();

        List<Workout> workouts = workoutCalendarController.getWorkoutsForWeek(this.currentWeek);

        for (Workout workout : workouts) {
            java.time.DayOfWeek day = workout.getScheduledDate().getDayOfWeek();
            VBox dayColumn = dayColumns.get(day);

            if (dayColumn != null) {
                VBox workoutBlock = createWorkoutBlock(workout);
                dayColumn.getChildren().add(workoutBlock);
            }
        }
    }

    private void refreshHistory() {
        if (historyContainer == null) return;
        historyContainer.getChildren().clear();

        List<Workout> history = workoutCalendarController.getHistoryWorkouts();

        if (history.isEmpty()) {
            Label emptyLabel = new Label("No completed or cancelled workouts yet.");
            emptyLabel.setTextFill(Color.GRAY);
            historyContainer.getChildren().add(emptyLabel);
            return;
        }

        for (Workout w : history) {
            HBox row = new HBox(10);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(5));
            row.setStyle("-fx-border-color: #EEE; -fx-border-width: 0 0 1 0;");

            Label statusLabel = new Label(w.getStatus().toString());
            statusLabel.setPrefWidth(100);
            statusLabel.setFont(Font.font("System", FontWeight.BOLD, 12));

            if (w.getStatus() == WorkoutStatus.CANCELLED) {
                statusLabel.setTextFill(Color.RED);
                statusLabel.setText("✖ CANCELLED");
            } else {
                statusLabel.setTextFill(Color.GREEN);
                statusLabel.setText("✓ COMPLETED");
            }

            VBox infoBox = new VBox(2);
            Label nameLabel = new Label(w.getName());
            nameLabel.setFont(Font.font("System", FontWeight.BOLD, 14));

            Label dateLabel = new Label(w.getScheduledDate().toString());
            dateLabel.setTextFill(Color.GRAY);

            infoBox.getChildren().addAll(nameLabel, dateLabel);

            if (w.getStatus() == WorkoutStatus.CANCELLED && w.getCancellationReason() != null && !w.getCancellationReason().isEmpty()) {
                Label reasonLabel = new Label("Reason: " + w.getCancellationReason());
                reasonLabel.setTextFill(Color.web("#D32F2F"));
                reasonLabel.setFont(Font.font("System", 11));
                infoBox.getChildren().add(reasonLabel);
            }

            row.getChildren().addAll(statusLabel, infoBox);
            historyContainer.getChildren().add(row);
        }
    }

    private VBox createWorkoutBlock(Workout workout) {
        VBox block = new VBox(5);
        block.setPadding(new Insets(8));

        // Style based on status
        String color = "#2196F3"; // Blue for scheduled
        if (workout.getStatus() == WorkoutStatus.COMPLETED) {
            color = "#4CAF50"; // Green
        } else if (workout.getStatus() == WorkoutStatus.CANCELLED) {
            color = "#9E9E9E"; // Grey for cancelled
        }

        block.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 5; -fx-cursor: hand;");

        // FIX TASK 32: Ensure block fills the column width
        block.setMaxWidth(Double.MAX_VALUE);

        Label nameLabel = new Label(workout.getName());
        nameLabel.setTextFill(Color.WHITE);
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        // FIX TASK 32: Wrap text if workout name is too long for the column
        nameLabel.setWrapText(true);

        if (workout.getStatus() == WorkoutStatus.CANCELLED) {
            nameLabel.setStyle("-fx-strikethrough: true;");
        }

        if (workout.getScheduledTime() != null) {
            Label timeLabel = new Label(workout.getScheduledTime().toString());
            timeLabel.setTextFill(Color.WHITE);
            timeLabel.setFont(Font.font("System", 10));
            block.getChildren().addAll(nameLabel, timeLabel);
        } else {
            block.getChildren().add(nameLabel);
        }

        block.setOnMouseClicked(event -> showWorkoutDetailsPopup(workout));
        return block;
    }

    private void showWorkoutDetailsPopup(Workout workout) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Workout Details");
        dialog.setHeaderText(workout.getName());

        VBox contentVBox = new VBox(10);
        contentVBox.setPadding(new Insets(10));

        StringBuilder content = new StringBuilder();
        content.append("Date: ").append(workout.getScheduledDate()).append("\n");
        if (workout.getScheduledTime() != null) {
            content.append("Time: ").append(workout.getScheduledTime()).append("\n");
        }
        content.append("Status: ").append(workout.getStatus()).append("\n");

        if (workout.getStatus() == WorkoutStatus.CANCELLED && workout.getCancellationReason() != null) {
            content.append("Reason: ").append(workout.getCancellationReason()).append("\n");
        }

        content.append("\nExercises:\n");

        List<WorkoutExercise> exercises = workout.getExercises();
        if (exercises.isEmpty()) {
            content.append(" - No exercises added.");
        } else {
            for (WorkoutExercise we : exercises) {
                Exercise exercise = exerciseLibraryController.getExerciseById(we.getExerciseId());
                String exName = (exercise != null) ? exercise.getName() : "Unknown Exercise";
                content.append(String.format(" • %s\n", exName));

                if (we.getCompletedSets() == null || we.getCompletedSets().isEmpty()) {
                    content.append(String.format("   (Planned: %d sets x %d reps)\n", we.getSets(), we.getReps()));
                } else {
                    for (com.gps.workout_data.SetCompletion set : we.getCompletedSets()) {
                        content.append(String.format("   - Set %d: %d reps - %.1f kg\n",
                                set.getSetNumber(), set.getRepsCompleted(), set.getWeightUsed()));
                    }
                }
            }
        }

        Label contentLabel = new Label(content.toString());
        contentLabel.setWrapText(true);
        contentVBox.getChildren().add(contentLabel);

        ScrollPane scrollPane = new ScrollPane(contentVBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(300);
        scrollPane.setPrefWidth(400);

        dialog.getDialogPane().setContent(scrollPane);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        if (workout.getStatus() == WorkoutStatus.SCHEDULED) {
            ButtonType completeButtonType = new ButtonType("Complete Workout", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().add(completeButtonType);

            ButtonType cancelButtonType = new ButtonType("Cancel Workout", ButtonBar.ButtonData.LEFT);
            dialog.getDialogPane().getButtonTypes().add(cancelButtonType);
        }

        if (workout.getStatus() == WorkoutStatus.COMPLETED) {
            ButtonType relogButtonType = new ButtonType("Re-log Workout", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().add(relogButtonType);
        }

        java.util.Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent()) {
            ButtonType type = result.get();
            if (type.getText().equals("Complete Workout") || type.getText().equals("Re-log Workout")) {
                showLogCompletionDialog(workout);
            } else if (type.getText().equals("Cancel Workout")) {
                showCancelConfirmationDialog(workout);
            }
        }
    }

    private void showCancelConfirmationDialog(Workout workout) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Cancel Workout");
        dialog.setHeaderText("Are you sure you want to cancel this workout?");

        VBox content = new VBox(10);
        content.setPadding(new Insets(10));

        Label reasonLabel = new Label("Reason (Optional):");
        TextArea reasonArea = new TextArea();
        reasonArea.setPromptText("Enter reason for cancellation...");
        reasonArea.setPrefRowCount(3);
        reasonArea.setWrapText(true);

        content.getChildren().addAll(reasonLabel, reasonArea);
        dialog.getDialogPane().setContent(content);

        ButtonType confirmButtonType = new ButtonType("Confirm", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(confirmButtonType, ButtonType.CANCEL);

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent() && result.get() == confirmButtonType) {
            String reason = reasonArea.getText().trim();
            workoutCalendarController.cancelWorkout(workout, reason.isEmpty() ? null : reason);

            Alert confirmation = new Alert(Alert.AlertType.INFORMATION);
            confirmation.setTitle("Success");
            confirmation.setHeaderText(null);
            confirmation.setContentText("Workout cancelled");
            confirmation.showAndWait();
        }
    }

    private void showLogCompletionDialog(Workout workout) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Log Workout Completion");
        dialog.setHeaderText("Log results for: " + workout.getName());

        Map<WorkoutExercise, List<Spinners>> exerciseSpinners = new HashMap<>();
        VBox content = new VBox(15);
        content.setPadding(new Insets(10));

        if (workout.getStatus() == WorkoutStatus.COMPLETED) {
            workout.clearCompletion();
        }

        for (WorkoutExercise we : workout.getExercises()) {
            Exercise exercise = exerciseLibraryController.getExerciseById(we.getExerciseId());
            String exName = (exercise != null) ? exercise.getName() : "Unknown Exercise";

            Label exLabel = new Label(exName);
            exLabel.setFont(Font.font("System", FontWeight.BOLD, 14));

            VBox setsBox = new VBox(5);
            setsBox.setPadding(new Insets(0, 0, 0, 10));

            List<Spinners> setSpinners = new ArrayList<>();
            exerciseSpinners.put(we, setSpinners);

            for (int i = 1; i <= we.getSets(); i++) {
                Label setLabel = new Label("Set " + i);
                Spinner<Integer> repsSpinner = new Spinner<>(0, 100, we.getReps());
                repsSpinner.setPrefWidth(70);
                Spinner<Double> weightSpinner = new Spinner<>(0.0, 500.0, we.getWeight(), 0.5);
                weightSpinner.setEditable(true);
                weightSpinner.setPrefWidth(80);

                HBox row = new HBox(10, setLabel, new Label("Reps:"), repsSpinner, new Label("Weight:"), weightSpinner);
                row.setAlignment(Pos.CENTER_LEFT);
                setsBox.getChildren().add(row);
                setSpinners.add(new Spinners(repsSpinner, weightSpinner));
            }
            content.getChildren().addAll(exLabel, setsBox);
        }

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefWidth(450);
        scrollPane.setPrefHeight(400);

        dialog.getDialogPane().setContent(scrollPane);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                for (Map.Entry<WorkoutExercise, List<Spinners>> entry : exerciseSpinners.entrySet()) {
                    WorkoutExercise we = entry.getKey();
                    List<Spinners> spinners = entry.getValue();
                    int setNumber = 1;
                    for (Spinners s : spinners) {
                        we.recordSetCompletion(setNumber, s.repsSpinner.getValue(), s.weightSpinner.getValue());
                        setNumber++;
                    }
                }
                workout.markAsComplete();
                workoutCalendarController.notifyUpdate();
            }
            return buttonType;
        });

        dialog.showAndWait();
    }

    private static class Spinners {
        final Spinner<Integer> repsSpinner;
        final Spinner<Double> weightSpinner;

        Spinners(Spinner<Integer> repsSpinner, Spinner<Double> weightSpinner) {
            this.repsSpinner = repsSpinner;
            this.weightSpinner = weightSpinner;
        }
    }
}