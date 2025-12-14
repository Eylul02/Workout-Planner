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

// AC 8 Imports for Auto-Dismissing Message
import javafx.stage.Stage;
import javafx.stage.Popup;
import javafx.animation.PauseTransition;
import javafx.util.Duration;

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

            // AC 1: History workouts clickable for edit/details
            row.setOnMouseClicked(event -> showWorkoutDetailsPopup(w));
            if (w.getStatus() == WorkoutStatus.COMPLETED) {
                row.setStyle(row.getStyle() + " -fx-background-color: #f5fff5; -fx-cursor: hand;");
            } else {
                row.setStyle(row.getStyle() + " -fx-background-color: #f7f7f7; -fx-cursor: hand;");
            }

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

            // AC 7: Display last modified timestamp (optional indicator)
            String dateText = w.getScheduledDate().toString();
            if (w.getLastModifiedAt() != null && !w.getLastModifiedAt().toLocalDate().isEqual(w.getScheduledDate())) {
                dateText += " (Modified: " + w.getLastModifiedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) + ")";
            }

            Label dateLabel = new Label(dateText);
            dateLabel.setTextFill(Color.GRAY);

            infoBox.getChildren().addAll(nameLabel, dateLabel);

            if (w.getStatus() == WorkoutStatus.CANCELLED && w.getCancellationReason() != null && !w.getCancellationReason().isEmpty()) {
                Label reasonLabel = new Label("Reason: " + w.getCancellationReason());
                reasonLabel.setTextFill(Color.web("#D32F2F"));
                reasonLabel.setFont(Font.font("System", 11));
                infoBox.getChildren().add(reasonLabel);
            }

            // AC 3: Display notes snippet in history
            if (w.getNotes() != null && !w.getNotes().isEmpty()) {
                String cleanNotes = w.getNotes().replace("\n", " ");
                if (cleanNotes.length() > 50) cleanNotes = cleanNotes.substring(0, 47) + "...";
                Label notesLabel = new Label("Notes: " + cleanNotes);
                notesLabel.setTextFill(Color.DARKGRAY);
                notesLabel.setFont(Font.font("System", 10));
                infoBox.getChildren().add(notesLabel);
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

    // AC 8: Helper method for auto-dismissing confirmation messages
    private void showAutoDismissingConfirmation(String title, String content) {
        // Fallback in case view is not yet initialized or parent is missing
        if (daysContainer == null || daysContainer.getScene() == null) {
            Alert fallback = new Alert(Alert.AlertType.INFORMATION);
            fallback.setTitle(title);
            fallback.setHeaderText(null);
            fallback.setContentText(content);
            fallback.show();
            return;
        }

        Stage stage = (Stage) daysContainer.getScene().getWindow();

        Label messageLabel = new Label(content);
        messageLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        messageLabel.setTextFill(Color.WHITE);

        StackPane popupLayout = new StackPane(messageLabel);
        popupLayout.setStyle("-fx-background-color: rgba(50, 200, 50, 0.9); -fx-padding: 15; -fx-background-radius: 5; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.4), 5, 0, 0, 0);");

        final Popup popup = new Popup();
        popup.getContent().add(popupLayout);

        // Position the popup near the center-bottom of the primary stage
        popup.show(stage,
                stage.getX() + (stage.getWidth() - popupLayout.prefWidth(-1)) / 2,
                stage.getY() + stage.getHeight() - 100);

        // Close the popup after 3 seconds
        PauseTransition delay = new PauseTransition(Duration.seconds(3));
        delay.setOnFinished(e -> popup.hide());
        delay.play();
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

        // AC 7: Display modified timestamp
        if (workout.getLastModifiedAt() != null) {
            content.append("Last Modified: ").append(workout.getLastModifiedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))).append("\n");
        }

        // AC 3: Notes in workout details view
        if (workout.getNotes() != null && !workout.getNotes().isEmpty()) {
            content.append("\nNotes:\n").append(workout.getNotes()).append("\n");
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
                        String durationInfo = set.getDurationSeconds() > 0 ? String.format(" - %d s", set.getDurationSeconds()) : "";
                        content.append(String.format("   - Set %d: %d reps - %.1f kg%s\n",
                                set.getSetNumber(), set.getRepsCompleted(), set.getWeightUsed(), durationInfo));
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

        // AC 1: Edit option is accessible from workout details view (for COMPLETED workouts)
        if (workout.getStatus() == WorkoutStatus.COMPLETED) {
            ButtonType editButtonType = new ButtonType("Edit Log", ButtonBar.ButtonData.OK_DONE); // AC 1
            dialog.getDialogPane().getButtonTypes().add(editButtonType);
        }

        // AC 5: Delete option for all workouts
        ButtonType deleteButtonType = new ButtonType("Delete Workout", ButtonBar.ButtonData.OTHER); // AC 5
        dialog.getDialogPane().getButtonTypes().add(deleteButtonType);


        java.util.Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent()) {
            ButtonType type = result.get();
            if (type.getText().equals("Complete Workout")) {
                showLogScheduledWorkoutDialog(workout);
            } else if (type.getText().equals("Edit Log")) { // AC 1, 2, 3, 4
                showEditWorkoutDialog(workout);
            } else if (type.getText().equals("Cancel Workout")) {
                showCancelConfirmationDialog(workout);
            } else if (type.getText().equals("Delete Workout")) { // AC 5
                showDeleteConfirmationDialog(workout);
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

            // AC 8: Confirmation using auto-dismissing helper
            showAutoDismissingConfirmation("Success", "Workout cancelled");
        }
    }

    // AC 5: Method to handle workout deletion
    private void showDeleteConfirmationDialog(Workout workout) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirm Deletion");
        // AC 5: Confirmation message
        confirmation.setHeaderText("Are you sure you want to delete this workout?");
        confirmation.setContentText("This action cannot be undone. The workout will be permanently removed from your calendar and history.");

        Optional<ButtonType> result = confirmation.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            workoutCalendarController.deleteWorkout(workout);

            // AC 8: Confirmation using auto-dismissing helper
            showAutoDismissingConfirmation("Success", "Workout deleted successfully.");
        }
    }

    // Renamed original method for logging a *scheduled* workout
    private void showLogScheduledWorkoutDialog(Workout workout) {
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

                // Spinners initialization
                Spinner<Integer> repsSpinner = new Spinner<>(0, 100, we.getReps());
                repsSpinner.setPrefWidth(70);
                Spinner<Double> weightSpinner = new Spinner<>(0.0, 500.0, we.getWeight(), 0.5);
                weightSpinner.setEditable(true);
                weightSpinner.setPrefWidth(80);

                // AC 2: Duration Spinner
                Spinner<Integer> durationSpinner = new Spinner<>(0, 999, we.getDurationSeconds());
                durationSpinner.setPrefWidth(80);

                HBox row = new HBox(10, setLabel,
                        new Label("Reps:"), repsSpinner,
                        new Label("Weight:"), weightSpinner);

                // Only show duration for exercises with non-zero planned duration
                if (we.getDurationSeconds() > 0 || we.getReps() == 0) {
                    row.getChildren().addAll(new Label("Duration (s):"), durationSpinner);
                }

                row.setAlignment(Pos.CENTER_LEFT);
                setsBox.getChildren().add(row);

                // Store all spinners
                setSpinners.add(new Spinners(repsSpinner, weightSpinner, durationSpinner));
            }
            content.getChildren().addAll(exLabel, setsBox);
        }

        // AC 1: Add Notes to Completed Workout
        Label notesLabel = new Label("Notes (Optional):"); // AC 6: Optional
        notesLabel.setFont(Font.font("System", FontWeight.BOLD, 14));

        TextArea notesArea = new TextArea();
        notesArea.setPromptText("Add notes about your workout..."); // AC 1: Placeholder
        notesArea.setWrapText(true);
        notesArea.setPrefRowCount(3);

        Label charCountLabel = new Label("0/1000"); // AC 4: Character limit display
        charCountLabel.setTextFill(Color.GRAY);
        charCountLabel.setFont(Font.font("System", 10));
        HBox charCountBox = new HBox(charCountLabel);
        charCountBox.setAlignment(Pos.CENTER_RIGHT);

        // AC 4: Enforce character limit
        notesArea.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.length() > 1000) {
                notesArea.setText(oldVal);
            } else {
                charCountLabel.setText(newVal.length() + "/1000");
                if (newVal.length() > 900) {
                    charCountLabel.setTextFill(Color.RED); // AC 4: Warn user
                } else {
                    charCountLabel.setTextFill(Color.GRAY);
                }
            }
        });

        content.getChildren().addAll(new Separator(), notesLabel, notesArea, charCountBox);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefWidth(450);
        scrollPane.setPrefHeight(450);

        dialog.getDialogPane().setContent(scrollPane);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                for (Map.Entry<WorkoutExercise, List<Spinners>> entry : exerciseSpinners.entrySet()) {
                    WorkoutExercise we = entry.getKey();
                    List<Spinners> spinners = entry.getValue();
                    int setNumber = 1;
                    for (Spinners s : spinners) {
                        // Use the new recordSetCompletion method with duration
                        we.recordSetCompletion(setNumber,
                                s.repsSpinner.getValue(),
                                s.weightSpinner.getValue(),
                                s.durationSpinner.getValue());
                        setNumber++;
                    }
                }
                workout.setNotes(notesArea.getText()); // Save notes
                workout.markAsComplete();
                workoutCalendarController.notifyUpdate();
                // AC 5: Confirmation message for log action
                showAutoDismissingConfirmation("Success", "Workout logged with notes.");
            }
            return buttonType;
        });

        dialog.showAndWait();
    }

    // AC 1, 2, 3, 4, 7: Method to handle editing a completed workout
    private void showEditWorkoutDialog(Workout workout) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit Logged Workout");
        dialog.setHeaderText("Editing results for: " + workout.getName());

        VBox content = new VBox(15);
        content.setPadding(new Insets(10));

        VBox exercisesContainer = new VBox(10);
        content.getChildren().add(exercisesContainer);

        // This map tracks the current state of exercises and their spinners in the dialog
        Map<WorkoutExercise, List<Spinners>> exerciseSpinners = new HashMap<>();

        // Utility Function to build an exercise row (AC 2)
        java.util.function.Consumer<WorkoutExercise> addExerciseRow = we -> {
            VBox exerciseRow = new VBox(5);

            HBox header = new HBox(10);
            header.setAlignment(Pos.CENTER_LEFT);

            Exercise exercise = exerciseLibraryController.getExerciseById(we.getExerciseId());
            String exName = (exercise != null) ? exercise.getName() : "Unknown Exercise";

            Label exLabel = new Label(exName);
            exLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
            HBox.setHgrow(exLabel, Priority.ALWAYS);

            Button removeButton = new Button("Remove"); // AC 3: Remove exercises
            removeButton.setStyle("-fx-text-fill: red; -fx-background-color: transparent; -fx-cursor: hand;");

            header.getChildren().addAll(exLabel, removeButton);
            exerciseRow.getChildren().add(header);

            VBox setsBox = new VBox(5);
            setsBox.setPadding(new Insets(0, 0, 0, 10));
            exerciseRow.getChildren().add(setsBox);

            List<Spinners> setSpinners = new ArrayList<>();
            exerciseSpinners.put(we, setSpinners);

            // Use the *completed* sets as the source of truth for editing (AC 2)
            List<SetCompletion> completedSets = we.getCompletedSets();

            if (completedSets == null || completedSets.isEmpty()) {
                // If completed sets are missing (e.g., from a newly added exercise), initialize them
                completedSets = new ArrayList<>();
                for (int i = 1; i <= we.getSets(); i++) {
                    completedSets.add(new SetCompletion(i, we.getReps(), we.getWeight(), we.getDurationSeconds()));
                }
            }

            int setNumber = 1;
            for (SetCompletion set : completedSets) {
                Label setLabel = new Label("Set " + setNumber);

                // AC 2: Reps/Weight/Duration modification
                Spinner<Integer> repsSpinner = new Spinner<>(0, 100, set.getRepsCompleted());
                repsSpinner.setPrefWidth(70);

                Spinner<Double> weightSpinner = new Spinner<>(0.0, 500.0, set.getWeightUsed(), 0.5);
                weightSpinner.setEditable(true);
                weightSpinner.setPrefWidth(80);

                // AC 2: Duration Spinner - read from SetCompletion
                Spinner<Integer> durationSpinner = new Spinner<>(0, 999, set.getDurationSeconds());
                durationSpinner.setPrefWidth(80);

                HBox row = new HBox(10, setLabel,
                        new Label("Reps:"), repsSpinner,
                        new Label("Weight:"), weightSpinner);

                // Only show duration if the logged set has duration or if it's a planned duration exercise (reps == 0)
                if (set.getDurationSeconds() > 0 || we.getReps() == 0) {
                    row.getChildren().addAll(new Label("Duration (s):"), durationSpinner);
                }

                row.setAlignment(Pos.CENTER_LEFT);
                setsBox.getChildren().add(row);

                // Store all spinners
                setSpinners.add(new Spinners(repsSpinner, weightSpinner, durationSpinner));
                setNumber++;
            }

            // AC 3: Remove button action
            removeButton.setOnAction(e -> {
                Alert confirmRemove = new Alert(Alert.AlertType.CONFIRMATION);
                confirmRemove.setTitle("Confirm Removal");
                confirmRemove.setHeaderText("Remove Exercise: " + exName + "?");
                confirmRemove.setContentText("This will remove all logged results for this exercise from the workout. This action cannot be undone on 'Cancel'."); // AC 3 Confirmation

                Optional<ButtonType> removeResult = confirmRemove.showAndWait();
                if (removeResult.isPresent() && removeResult.get() == ButtonType.OK) {
                    exercisesContainer.getChildren().remove(exerciseRow);
                    exerciseSpinners.remove(we); // Exclude from saving
                }
            });

            exercisesContainer.getChildren().add(exerciseRow);
        };

        // Populate the dialog with existing exercises
        workout.getExercises().forEach(addExerciseRow);

        // Add new exercise button (AC 3)
        Button addExerciseButton = new Button("+ Add Exercise");
        addExerciseButton.setOnAction(e -> {
            showAddExerciseDialog(newExercise -> {

                WorkoutExercise newWe = new WorkoutExercise(newExercise.getExerciseId(), newExercise.getSets(), newExercise.getReps());
                newWe.setWeight(newExercise.getWeight());
                newWe.setDurationSeconds(newExercise.getDurationSeconds()); // Preserve planned duration

                // Create the initial completed sets based on planned sets for editing
                for (int i = 1; i <= newExercise.getSets(); i++) {
                    newWe.recordSetCompletion(i, newExercise.getReps(), newExercise.getWeight(), newExercise.getDurationSeconds());
                }

                // Add the new row to the dialog (AC 3)
                addExerciseRow.accept(newWe);
            });
        });

        content.getChildren().add(addExerciseButton);

        // AC 2: Edit Existing Notes
        Label notesLabel = new Label("Notes:");
        notesLabel.setFont(Font.font("System", FontWeight.BOLD, 14));

        TextArea notesArea = new TextArea();
        notesArea.setPromptText("Add notes about your workout...");
        notesArea.setWrapText(true);
        notesArea.setPrefRowCount(3);
        // Pre-fill existing notes
        if (workout.getNotes() != null) {
            notesArea.setText(workout.getNotes());
        }

        Label charCountLabel = new Label((workout.getNotes() == null ? 0 : workout.getNotes().length()) + "/1000");
        charCountLabel.setTextFill(Color.GRAY);
        charCountLabel.setFont(Font.font("System", 10));
        HBox charCountBox = new HBox(charCountLabel);
        charCountBox.setAlignment(Pos.CENTER_RIGHT);

        // AC 4: Enforce character limit
        notesArea.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.length() > 1000) {
                notesArea.setText(oldVal);
            } else {
                charCountLabel.setText(newVal.length() + "/1000");
                if (newVal.length() > 900) {
                    charCountLabel.setTextFill(Color.RED);
                } else {
                    charCountLabel.setTextFill(Color.GRAY);
                }
            }
        });

        content.getChildren().addAll(new Separator(), notesLabel, notesArea, charCountBox);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefWidth(500);
        scrollPane.setPrefHeight(450);

        dialog.getDialogPane().setContent(scrollPane);

        ButtonType saveButtonType = new ButtonType("Save Changes", ButtonBar.ButtonData.OK_DONE); // AC 4
        ButtonType cancelButtonType = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE); // AC 4
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, cancelButtonType);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == saveButtonType) {
                // AC 4: Save Changes logic
                List<WorkoutExercise> updatedExercises = new ArrayList<>();

                for (Map.Entry<WorkoutExercise, List<Spinners>> entry : exerciseSpinners.entrySet()) {
                    WorkoutExercise we = entry.getKey();
                    List<Spinners> spinners = entry.getValue();

                    // Clear old set completions before recording new ones
                    if (we.getCompletedSets() != null) {
                        we.getCompletedSets().clear();
                    }

                    int setNumber = 1;
                    for (Spinners s : spinners) {
                        // AC 2: Record the new modified values, including duration
                        we.recordSetCompletion(setNumber,
                                s.repsSpinner.getValue(),
                                s.weightSpinner.getValue(),
                                s.durationSpinner.getValue());
                        setNumber++;
                    }

                    // Update the planned sets to reflect the number of logged sets
                    we.setSets(spinners.size());

                    // Re-calculate orderIndex and add to the new list
                    we.setOrderIndex(updatedExercises.size());
                    updatedExercises.add(we);
                }

                // Final update on the workout object
                workout.setExercises(updatedExercises);
                workout.setNotes(notesArea.getText()); // AC 2: Save updated notes

                // AC 4, 6: Persist changes and update statistics
                workoutCalendarController.updateWorkout(workout);

                // AC 5: Confirmation message for edit action
                showAutoDismissingConfirmation("Success", "Notes saved successfully");
            }
            return buttonType;
        });

        dialog.showAndWait();
    }

    // AC 3: Helper method for selecting and setting up a new exercise in the edit dialog
    private void showAddExerciseDialog(java.util.function.Consumer<WorkoutExercise> onExerciseAdded) {
        Dialog<WorkoutExercise> dialog = new Dialog<>();
        dialog.setTitle("Add Exercise");
        dialog.setHeaderText("Enter details for the new exercise.");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField exerciseIdField = new TextField();
        exerciseIdField.setPromptText("Enter Exercise ID (e.g., squat)");

        Spinner<Integer> setsSpinner = new Spinner<>(1, 20, 3);
        Spinner<Integer> repsSpinner = new Spinner<>(0, 100, 10);
        Spinner<Double> weightSpinner = new Spinner<>(0.0, 500.0, 0.0, 5.0);
        weightSpinner.setEditable(true);
        Spinner<Integer> durationSpinner = new Spinner<>(0, 999, 0); // New duration input

        grid.add(new Label("Exercise ID:"), 0, 0);
        grid.add(exerciseIdField, 1, 0);
        grid.add(new Label("Planned Sets:"), 0, 1);
        grid.add(setsSpinner, 1, 1);
        grid.add(new Label("Planned Reps:"), 0, 2);
        grid.add(repsSpinner, 1, 2);
        grid.add(new Label("Start Weight (kg):"), 0, 3);
        grid.add(weightSpinner, 1, 3);
        grid.add(new Label("Duration (s):"), 0, 4); // New duration input
        grid.add(durationSpinner, 1, 4);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.OK) {
                String exerciseId = exerciseIdField.getText();
                int sets = setsSpinner.getValue();
                int reps = repsSpinner.getValue();
                double weight = weightSpinner.getValue();
                int duration = durationSpinner.getValue();

                if (exerciseId.trim().isEmpty() /*|| exerciseLibraryController.getExerciseById(exerciseId) == null*/) {
                    Alert error = new Alert(Alert.AlertType.ERROR, "Invalid or unknown Exercise ID. Please enter a valid ID.", ButtonType.OK);
                    error.showAndWait();
                    return null;
                }

                // Create a temporary WorkoutExercise object holding the *planned* values
                WorkoutExercise we = new WorkoutExercise(exerciseId, sets, reps);
                we.setWeight(weight);
                we.setDurationSeconds(duration); // Store planned duration
                return we;
            }
            return null;
        });

        Optional<WorkoutExercise> result = dialog.showAndWait();
        result.ifPresent(onExerciseAdded);
    }


    private static class Spinners {
        final Spinner<Integer> repsSpinner;
        final Spinner<Double> weightSpinner;
        final Spinner<Integer> durationSpinner; // AC 2: New field

        Spinners(Spinner<Integer> repsSpinner, Spinner<Double> weightSpinner) {
            this(repsSpinner, weightSpinner, new Spinner<>(0, 999, 0));
        }

        Spinners(Spinner<Integer> repsSpinner, Spinner<Double> weightSpinner, Spinner<Integer> durationSpinner) {
            this.repsSpinner = repsSpinner;
            this.weightSpinner = weightSpinner;
            this.durationSpinner = durationSpinner;
        }
    }
}