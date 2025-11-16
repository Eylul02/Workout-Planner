package com.gps.workout_view;

import com.gps.workout_controller.WorkoutCalendarController;
import com.gps.workout_data.Workout;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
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

// Imports Adicionados (DOCUMENTAÇÃO)
import javafx.scene.control.Button; // Necessário para os botões < e >
import java.time.format.DateTimeFormatter; // Para formatar a data no título (ex: "11 Nov")
import java.time.DayOfWeek; // Para garantir que a semana começa na Segunda-feira


import com.gps.workout_controller.ExerciseLibraryController;
import com.gps.workout_data.Exercise;
import com.gps.workout_data.ExerciseLibrary;
import com.gps.workout_data.WorkoutExercise;
import com.gps.workout_data.WorkoutStatus;
import com.gps.workout_data.SetCompletion;

import javafx.scene.control.Dialog;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.Spinner;
import java.util.ArrayList;

public class WorkoutCalendarPanel {

    // Dias da semana (Segunda a Domingo)
    private static final java.time.DayOfWeek[] DAYS_OF_WEEK = java.time.DayOfWeek.values();

    // (DOCUMENTAÇÃO) Formato para o título da semana (ex: 11 Nov)
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("d MMM", Locale.getDefault());

    private final ExerciseLibraryController exerciseLibraryController;

    private final WorkoutCalendarController workoutCalendarController;
    private LocalDate currentWeek; // Para saber que semana estamos a ver

    private HBox daysContainer; // O novo container (HBox)
    private Map<java.time.DayOfWeek, VBox> dayColumns; // Mapa para encontrar a VBox de cada dia

    // (DOCUMENTAÇÃO) Label do título (agora uma variável de instância)
    // Isto permite-nos alterar o texto do título quando navegamos nas semanas.
    private Label weekTitleLabel;

    public WorkoutCalendarPanel(WorkoutCalendarController workoutCalendarController, ExerciseLibraryController exerciseLibraryController) {
        this.workoutCalendarController = workoutCalendarController;
        this.exerciseLibraryController = exerciseLibraryController;

        // (DOCUMENTAÇÃO) Garantimos que a 'currentWeek' começa sempre na Segunda-feira
        // da semana atual. Isto torna a lógica de 'plusWeeks' mais simples.
        this.currentWeek = LocalDate.now().with(DayOfWeek.MONDAY);
        this.dayColumns = new HashMap<>();

        this.workoutCalendarController.setView(this);
    }

    /**
     * Retorna o nó principal da UI (agora um VBox) para ser adicionado à cena.
     */
    public VBox getView() {
        VBox container = new VBox(10);
        container.setPadding(new Insets(20));
        container.setStyle("-fx-background-color: #FAFAFA;");

        // (DOCUMENTAÇÃO) Em vez de um título estático, criamos o cabeçalho de navegação
        // que contém os botões < e > e o título dinâmico.
        HBox navigationHeader = createNavigationHeader();

        this.daysContainer = createWeeklyView();

        // Carrega os treinos na nova vista
        loadWorkoutsForWeek(currentWeek);

        // (DOCUMENTAÇÃO) Adicionamos o novo cabeçalho de navegação
        container.getChildren().addAll(navigationHeader, daysContainer);
        VBox.setVgrow(daysContainer, Priority.ALWAYS);

        return container;
    }

    /**
     * (DOCUMENTAÇÃO) NOVO MÉTODO
     * Cria o cabeçalho de navegação com os botões < e > e o título da semana.
     * Este HBox substitui o antigo Label de título estático.
     */
    private HBox createNavigationHeader() {
        HBox navigationBox = new HBox(10);
        navigationBox.setAlignment(Pos.CENTER);

        // Botão Semana Anterior
        Button prevButton = new Button("<");
        prevButton.setFont(Font.font("System", FontWeight.BOLD, 18));
        prevButton.setStyle("-fx-cursor: hand; -fx-background-color: transparent; -fx-padding: 0 10;");
        // (DOCUMENTAÇÃO) Define a ação para subtrair uma semana e recarregar
        prevButton.setOnAction(e -> changeWeek(-1));

        // Título da Semana (agora é o weekTitleLabel)
        weekTitleLabel = new Label(); // O Label agora é uma variável de instância
        weekTitleLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
        weekTitleLabel.setAlignment(Pos.CENTER);
        weekTitleLabel.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(weekTitleLabel, Priority.ALWAYS); // Faz o título ocupar o espaço

        // Botão Próxima Semana
        Button nextButton = new Button(">");
        nextButton.setFont(Font.font("System", FontWeight.BOLD, 18));
        nextButton.setStyle("-fx-cursor: hand; -fx-background-color: transparent; -fx-padding: 0 10;");
        // (DOCUMENTAÇÃO) Define a ação para adicionar uma semana e recarregar
        nextButton.setOnAction(e -> changeWeek(1));

        navigationBox.getChildren().addAll(prevButton, weekTitleLabel, nextButton);
        return navigationBox;
    }

    /**
     * (DOCUMENTAÇÃO) NOVO MÉTODO
     * Atualiza a data da semana atual (currentWeek) e recarrega a vista.
     * @param weeksToAdd -1 para semana anterior, 1 para semana seguinte.
     */
    private void changeWeek(int weeksToAdd) {
        this.currentWeek = this.currentWeek.plusWeeks(weeksToAdd);
        // (DOCUMENTAÇÃO) Apenas recarregamos a vista. O loadWorkouts irá chamar o updateTitleLabel.
        refreshView();
    }

    /**
     * (DOCUMENTAÇÃO) NOVO MÉTODO
     * Atualiza o texto do Label do título com a semana atual.
     * (Ex: "Semana de 11 Nov a 17 Nov")
     */
    private void updateTitleLabel() {
        // A currentWeek é sempre segunda-feira (garantido no construtor e em loadWorkouts)
        LocalDate startOfWeek = this.currentWeek;
        LocalDate endOfWeek = this.currentWeek.plusDays(6); // Domingo

        // Formata o título
        String title = String.format("Week from %s to %s",
                startOfWeek.format(DATE_FORMATTER),
                endOfWeek.format(DATE_FORMATTER)
        );

        if(weekTitleLabel != null) {
            weekTitleLabel.setText(title);
        }
    }


    /**
     * Cria a nova vista: um HBox com 7 VBox (uma para cada dia).
     */
    private HBox createWeeklyView() {
        HBox hbox = new HBox(10); // 10px de espaçamento entre as colunas
        hbox.setPadding(new Insets(10));
        hbox.setStyle("-fx-background-color: #E0E0E0; -fx-border-radius: 5; -fx-background-radius: 5;");

        for (int i = 0; i < 7; i++) {
            java.time.DayOfWeek day = DAYS_OF_WEEK[i];

            VBox dayColumn = new VBox(10);
            dayColumn.setPadding(new Insets(10));
            dayColumn.setStyle("-fx-background-color: #FFFFFF; -fx-border-radius: 5; -fx-background-radius: 5;");
            dayColumn.setMinWidth(140);
            dayColumn.setPrefHeight(400);

            Label dayLabel = new Label(day.getDisplayName(TextStyle.SHORT, Locale.getDefault()));
            dayLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
            dayLabel.setMaxWidth(Double.MAX_VALUE);
            dayLabel.setAlignment(Pos.CENTER);
            dayLabel.setStyle("-fx-border-color: #BDBDBD; -fx-border-width: 0 0 1 0; -fx-padding: 5;");

            dayColumn.getChildren().add(dayLabel);

            hbox.getChildren().add(dayColumn);
            HBox.setHgrow(dayColumn, Priority.ALWAYS);

            dayColumns.put(day, dayColumn);
        }

        return hbox;
    }

    /**
     * Limpa e recarrega a vista do calendário.
     * Chamado pelo controlador quando os dados mudam ou quando navegamos na semana.
     */
    public void refreshView() {
        System.out.println(">>> WorkoutCalendarPanel: Refreshing view (List Style)...");
        clearWorkoutBlocks();
        loadWorkoutsForWeek(currentWeek);
    }

    /**
     * Limpa todos os blocos de workout da grelha.
     */
    private void clearWorkoutBlocks() {
        for (VBox dayColumn : dayColumns.values()) {
            if (dayColumn.getChildren().size() > 1) {
                dayColumn.getChildren().remove(1, dayColumn.getChildren().size());
            }
        }
    }

    /**
     * Carrega os treinos e preenche as colunas VBox.
     */
    public void loadWorkoutsForWeek(LocalDate dateInWeek) {
        // (DOCUMENTAÇÃO) Garante que a data é sempre a segunda-feira dessa semana
        this.currentWeek = dateInWeek.with(DayOfWeek.MONDAY);

        // (DOCUMENTAÇÃO) Atualiza o título (ex: "Semana de 11 Nov...")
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

    /**
     * Cria um "bloco" de VBox para um treino.
     */
    private VBox createWorkoutBlock(Workout workout) {
        VBox block = new VBox(5);
        block.setPadding(new Insets(8));
        block.setStyle("-fx-background-color: #2196F3; -fx-background-radius: 5; -fx-cursor: hand;");

        Label nameLabel = new Label(workout.getName());
        nameLabel.setTextFill(Color.WHITE);
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 12));

        if (workout.getScheduledTime() != null) {
            Label timeLabel = new Label(workout.getScheduledTime().toString());
            timeLabel.setTextFill(Color.WHITE);
            timeLabel.setFont(Font.font("System", 10));
            block.getChildren().addAll(nameLabel, timeLabel);
        } else {
            block.getChildren().add(nameLabel);
        }

        block.setOnMouseClicked(event -> {
            showWorkoutDetailsPopup(workout);
        });

        return block;
    }

    /**
     * Mostra um pop-up com os detalhes do treino,
     * incluindo a lista de exercícios.
     */
    /**
     * Mostra um pop-up com os detalhes do treino,
     * incluindo a lista de exercícios.
     */

    /// Workout Details Popup - original
    /*
    private void showWorkoutDetailsPopup(Workout workout) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Workout Details");
        alert.setHeaderText(workout.getName());

        StringBuilder content = new StringBuilder();
        content.append("Date: ").append(workout.getScheduledDate()).append("\n");
        if (workout.getScheduledTime() != null) {
            content.append("Time: ").append(workout.getScheduledTime()).append("\n");
        }
        content.append("Status: ").append(workout.getStatus()).append("\n\n");

        content.append("Exercises:\n");

        List<WorkoutExercise> exercises = workout.getExercises();
        if (exercises.isEmpty()) {
            content.append(" - No exercises added.");
        } else {
            for (WorkoutExercise we : exercises) {
                Exercise exercise = exerciseLibraryController.getExerciseById(we.getExerciseId());
                String exName = (exercise != null) ? exercise.getName() : "Unknown Exercise";

                // --- INÍCIO DA CORREÇÃO ---
                // Verifica se o exercício é baseado em tempo (duration) ou repetições (reps)

                if (we.getDurationSeconds() > 0) {
                    // Se for baseado em tempo (ex: Plank)
                    content.append(String.format(" - %s: %d sets x %d seconds\n",
                            exName,
                            we.getSets(),
                            we.getDurationSeconds())); // <-- Usa getDurationSeconds()
                } else {
                    // Se for baseado em repetições (ex: Pushup)
                    content.append(String.format(" - %s: %d sets x %d reps\n",
                            exName,
                            we.getSets(),
                            we.getReps())); // <-- Usa getReps()
                }
                // --- FIM DA CORREÇÃO ---
            }
        }

        alert.setContentText(content.toString());
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        alert.showAndWait();
    }
    */
    /// Workout Details Popup - com "Complete Workout"

    private void showWorkoutDetailsPopup(Workout workout) {
        // Use a Dialog instead of Alert for custom buttons
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Workout Details");
        dialog.setHeaderText(workout.getName());

        // --- Set up content ---
        VBox contentVBox = new VBox(10);
        contentVBox.setPadding(new Insets(10));

        StringBuilder content = new StringBuilder();
        content.append("Date: ").append(workout.getScheduledDate()).append("\n");
        if (workout.getScheduledTime() != null) {
            content.append("Time: ").append(workout.getScheduledTime()).append("\n");
        }
        content.append("Status: ").append(workout.getStatus()).append("\n\n");
        content.append("Exercises:\n");

        List<WorkoutExercise> exercises = workout.getExercises();
        if (exercises.isEmpty()) {
            content.append(" - No exercises added.");
        } else {
            for (WorkoutExercise we : exercises) {
                Exercise exercise = exerciseLibraryController.getExerciseById(we.getExerciseId());
                String exName = (exercise != null) ? exercise.getName() : "Unknown Exercise";
                content.append(String.format(" • %s\n", exName));

                // --- THIS IS THE NEW LOGIC ---
                // Check if completion data exists
                if (we.getCompletedSets() == null || we.getCompletedSets().isEmpty()) {
                    // Show PLANNED sets/reps
                    content.append(String.format("   (Planned: %d sets x %d reps)\n",
                            we.getSets(), we.getReps()));
                } else {
                    // Show COMPLETED sets/reps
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

        // --- Add Buttons ---
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        // Only show "Complete" button if the workout is not already completed
        if (workout.getStatus() == com.gps.workout_data.WorkoutStatus.SCHEDULED) {
            ButtonType completeButtonType = new ButtonType("Complete Workout", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().add(completeButtonType);
        }

        // Show a "Re-log Workout" button if it IS completed
        if (workout.getStatus() == com.gps.workout_data.WorkoutStatus.COMPLETED) {
            ButtonType relogButtonType = new ButtonType("Re-log Workout", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().add(relogButtonType);
        }

        // --- Handle Button Clicks ---
        dialog.setResultConverter(buttonType -> buttonType);

        java.util.Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent()) {
            if (result.get().getButtonData() == ButtonBar.ButtonData.OK_DONE) {
                // This was the "Complete" or "Re-log" button
                showLogCompletionDialog(workout);
            }
        }
    }

    /**
     * Shows a dialog to log the sets/reps/weight for each exercise in a workout.
     */
    private void showLogCompletionDialog(Workout workout) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Log Workout Completion");
        dialog.setHeaderText("Log results for: " + workout.getName());

        // This map will hold all the spinners to read their values on save
        Map<WorkoutExercise, List<Spinners>> exerciseSpinners = new HashMap<>();

        VBox content = new VBox(15);
        content.setPadding(new Insets(10));

        // If re-logging, clear old data first
        if (workout.getStatus() == com.gps.workout_data.WorkoutStatus.COMPLETED) {
            workout.clearCompletion();
        }

        for (WorkoutExercise we : workout.getExercises()) {
            Exercise exercise = exerciseLibraryController.getExerciseById(we.getExerciseId());
            String exName = (exercise != null) ? exercise.getName() : "Unknown Exercise";

            Label exLabel = new Label(exName);
            exLabel.setFont(Font.font("System", FontWeight.BOLD, 14));

            VBox setsBox = new VBox(5);
            setsBox.setPadding(new Insets(0, 0, 0, 10)); // Indent sets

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

        // --- Handle Save (OK button) ---
        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                // Save the data
                for (Map.Entry<WorkoutExercise, List<Spinners>> entry : exerciseSpinners.entrySet()) {
                    WorkoutExercise we = entry.getKey();
                    List<Spinners> spinners = entry.getValue();

                    int setNumber = 1;
                    for (Spinners s : spinners) {
                        int reps = s.repsSpinner.getValue();
                        double weight = s.weightSpinner.getValue();

                        // Use the data model method to record the set
                        we.recordSetCompletion(setNumber, reps, weight);
                        setNumber++;
                    }
                }

                // Mark the whole workout as complete
                workout.markAsComplete();

                // Notify the controller to save and refresh
                workoutCalendarController.notifyUpdate();
            }
            return buttonType;
        });

        dialog.showAndWait();
    }

    /**
     * Helper inner class to hold a pair of spinners for the log dialog.
     */
    private static class Spinners {
        final Spinner<Integer> repsSpinner;
        final Spinner<Double> weightSpinner;

        Spinners(Spinner<Integer> repsSpinner, Spinner<Double> weightSpinner) {
            this.repsSpinner = repsSpinner;
            this.weightSpinner = weightSpinner;
        }
    }
}
