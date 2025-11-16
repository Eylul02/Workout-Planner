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

import com.gps.workout_controller.ExerciseLibraryController;
import com.gps.workout_data.Exercise;
import com.gps.workout_data.ExerciseLibrary;
import com.gps.workout_data.WorkoutExercise;

public class WorkoutCalendarPanel {

    // Dias da semana (Segunda a Domingo)
    private static final java.time.DayOfWeek[] DAYS_OF_WEEK = java.time.DayOfWeek.values();

    private final ExerciseLibraryController exerciseLibraryController;

    private final WorkoutCalendarController workoutCalendarController;
    private LocalDate currentWeek; // Para saber que semana estamos a ver

    private HBox daysContainer; // O novo container (HBox)
    private Map<java.time.DayOfWeek, VBox> dayColumns; // Mapa para encontrar a VBox de cada dia

    public WorkoutCalendarPanel(WorkoutCalendarController workoutCalendarController, ExerciseLibraryController exerciseLibraryController) {
        this.workoutCalendarController = workoutCalendarController;
        this.exerciseLibraryController = exerciseLibraryController; // <-- AGORA RECEBE O PARÂMETRO
        this.currentWeek = LocalDate.now();
        this.dayColumns = new HashMap<>(); // Inicializa o mapa

        // Regista-se no controlador para "refresh" automático
        this.workoutCalendarController.setView(this);
    }

    /**
     * Retorna o nó principal da UI (agora um VBox) para ser adicionado à cena.
     */
    public VBox getView() {
        VBox container = new VBox(10);
        container.setPadding(new Insets(20));
        container.setStyle("-fx-background-color: #FAFAFA;");

        // Título (ex: "Semana de 4 a 10 de Novembro")
        Label title = createTitle();
        // TODO: Adicionar botões < > para mudar de semana e atualizar o título

        // O nosso novo HBox (que contém as 7 colunas VBox)
        this.daysContainer = createWeeklyView();

        // Carrega os treinos na nova vista
        loadWorkoutsForWeek(currentWeek);

        container.getChildren().addAll(title, daysContainer);
        VBox.setVgrow(daysContainer, Priority.ALWAYS); // Faz as colunas crescerem

        return container;
    }

    private Label createTitle() {
        Label title = new Label("Weekly Schedule (List View)");
        title.setFont(Font.font("System", FontWeight.BOLD, 18));
        return title;
    }

    /**
     * Cria a nova vista: um HBox com 7 VBox (uma para cada dia).
     */
    private HBox createWeeklyView() {
        HBox hbox = new HBox(10); // 10px de espaçamento entre as colunas
        hbox.setPadding(new Insets(10));
        hbox.setStyle("-fx-background-color: #E0E0E0; -fx-border-radius: 5; -fx-background-radius: 5;");

        // Começa em Segunda (índice 0) e acaba em Domingo (índice 6)
        for (int i = 0; i < 7; i++) {
            java.time.DayOfWeek day = DAYS_OF_WEEK[i];

            // 1. Cria a coluna vertical para o dia
            VBox dayColumn = new VBox(10); // 10px de espaçamento entre treinos
            dayColumn.setPadding(new Insets(10));
            dayColumn.setStyle("-fx-background-color: #FFFFFF; -fx-border-radius: 5; -fx-background-radius: 5;");
            dayColumn.setPrefWidth(150); // Largura fixa para cada coluna
            dayColumn.setPrefHeight(400); // Altura mínima

            // 2. Cria o cabeçalho do dia
            Label dayLabel = new Label(day.getDisplayName(TextStyle.SHORT, Locale.getDefault()));
            dayLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
            dayLabel.setMaxWidth(Double.MAX_VALUE);
            dayLabel.setAlignment(Pos.CENTER);
            dayLabel.setStyle("-fx-border-color: #BDBDBD; -fx-border-width: 0 0 1 0; -fx-padding: 5;");

            // 3. Adiciona o cabeçalho à coluna
            dayColumn.getChildren().add(dayLabel);

            // 4. Adiciona a coluna ao HBox principal
            hbox.getChildren().add(dayColumn);
            HBox.setHgrow(dayColumn, Priority.ALWAYS); // Faz a coluna crescer

            // 5. Guarda a VBox no mapa para a encontrarmos facilmente
            dayColumns.put(day, dayColumn);
        }

        return hbox;
    }

    /**
     * Limpa e recarrega a vista do calendário.
     * Chamado pelo controlador quando os dados mudam.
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
            // Remove todos os filhos da coluna, exceto o primeiro (o Label do dia)
            if (dayColumn.getChildren().size() > 1) {
                dayColumn.getChildren().remove(1, dayColumn.getChildren().size());
            }
        }
    }

    /**
     * Carrega os treinos e preenche as colunas VBox.
     */
    public void loadWorkoutsForWeek(LocalDate dateInWeek) {
        this.currentWeek = dateInWeek;

        List<Workout> workouts = workoutCalendarController.getWorkoutsForWeek(dateInWeek);

        for (Workout workout : workouts) {
            // Encontra a VBox correta (Seg, Ter, etc.)
            java.time.DayOfWeek day = workout.getScheduledDate().getDayOfWeek();
            VBox dayColumn = dayColumns.get(day);

            if (dayColumn != null) {
                // Cria o bloco de workout clicável
                VBox workoutBlock = createWorkoutBlock(workout);
                dayColumn.getChildren().add(workoutBlock); // Adiciona à VBox
            }
        }
    }

    /**
     * Cria um "bloco" de VBox para um treino.
     * Isto já inclui o pedido do teu líder (o pop-up).
     */
    private VBox createWorkoutBlock(Workout workout) {
        VBox block = new VBox(5);
        block.setPadding(new Insets(8));
        block.setStyle("-fx-background-color: #2196F3; -fx-background-radius: 5; -fx-cursor: hand;");

        Label nameLabel = new Label(workout.getName());
        nameLabel.setTextFill(Color.WHITE);
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 12));

        // Mostra a hora (se existir)
        if (workout.getScheduledTime() != null) {
            Label timeLabel = new Label(workout.getScheduledTime().toString());
            timeLabel.setTextFill(Color.WHITE);
            timeLabel.setFont(Font.font("System", 10));
            block.getChildren().addAll(nameLabel, timeLabel);
        } else {
            block.getChildren().add(nameLabel);
        }

        // ***** PASSO 2 DO TEU LÍDER: ADICIONAR O POP-UP *****
        block.setOnMouseClicked(event -> {
            showWorkoutDetailsPopup(workout);
        });

        return block;
    }

    /**
     * Mostra um pop-up com os detalhes do treino.
     */
    /**
     * Mostra um pop-up com os detalhes do treino,
     * incluindo a lista de exercícios.
     */
    /**
     * Mostra um pop-up com os detalhes do treino,
     * incluindo a lista de exercícios.
     */
    private void showWorkoutDetailsPopup(Workout workout) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Workout Details");
        alert.setHeaderText(workout.getName());

        // Constrói o texto do conteúdo
        StringBuilder content = new StringBuilder();
        content.append("Date: ").append(workout.getScheduledDate()).append("\n");
        if (workout.getScheduledTime() != null) {
            content.append("Time: ").append(workout.getScheduledTime()).append("\n");
        }
        content.append("Status: ").append(workout.getStatus()).append("\n\n");

        // --- AQUI ESTÁ A LÓGICA DOS EXERCÍCIOS ---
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
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE); // Faz o pop-up ajustar-se
        alert.showAndWait();
    }
}
