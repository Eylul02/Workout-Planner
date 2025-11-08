package com.gps.workout_view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import com.gps.workout_controller.WorkoutCalendarController;
import com.gps.workout_data.Workout;
import com.gps.workout_view.WorkoutCalendarPanel;
import java.util.ArrayList;
import javafx.scene.Node;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

public class WorkoutCalendarPanel {
    private static final String[] DAYS = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
    private static final int START_HOUR = 6; // Começar às 6:00
    private static final int END_HOUR = 23; // Terminar às 23:00



    private final WorkoutCalendarController workoutCalendarController;
    private GridPane gridPane;
    private LocalDate currentWeek; // Para saber que semana estamos a ver




    public WorkoutCalendarPanel(WorkoutCalendarController workoutCalendarController) {
        this.workoutCalendarController = workoutCalendarController;
        this.currentWeek = LocalDate.now(); // Começa na semana atual
        this.gridPane = createWeeklyView();

        // Avisa o controlador que esta view existe
        this.workoutCalendarController.setView(this);

        // Carrega os treinos (só uma vez)
        loadWorkoutsForWeek(currentWeek);
    }

    /**
     * Retorna o nó principal da UI (o GridPane) para ser adicionado à cena.
     */
    public VBox getView() {
        VBox container = new VBox(10);
        container.setPadding(new Insets(20));
        container.setStyle("-fx-background-color: #FAFAFA;"); // Cor de fundo

        // Título (ex: "Semana de 4 a 10 de Novembro")
        Label title = createTitle();
        // TODO: Adicionar botões < > para mudar de semana e atualizar o título

        container.getChildren().addAll(title, gridPane);
        return container;
    }


    private Label createTitle() {
        // Lógica simples para o título
        Label title = new Label("Horário Semanal");
        title.setFont(Font.font("System", FontWeight.BOLD, 18));
        return title;
    }

    private void clearWorkoutBlocks(){

        for (Node node : new ArrayList<>(gridPane.getChildren())) {
            if (node instanceof StackPane){
                StackPane cell = (StackPane) node;

                cell.getChildren().removeIf(child -> child instanceof VBox);
            }
        }
    }

    public void refreshView() {
        System.out.println(">>> WorkoutCalendarPanel: Refreshing view...");
        clearWorkoutBlocks();
        loadWorkoutsForWeek(currentWeek);
    }

    private GridPane createWeeklyView() {
        GridPane grid = new GridPane();
        grid.setGridLinesVisible(true); // Útil para debug
        grid.setHgap(1);
        grid.setVgap(1);

        // --- Criar Cabeçalho dos Dias (Colunas) ---
        grid.add(createHeaderCell("Hora"), 0, 0); // Canto superior esquerdo
        for (int i = 0; i < DAYS.length; i++) {
            grid.add(createHeaderCell(DAYS[i]), i + 1, 0);
        }

        // --- Criar Cabeçalho das Horas (Linhas) ---
        for (int hour = START_HOUR; hour <= END_HOUR; hour++) {
            int rowIndex = hour - START_HOUR + 1;
            String time = String.format("%02d:00", hour);
            grid.add(createHeaderCell(time), 0, rowIndex);
        }

        // --- Criar Células de Conteúdo ---
        for (int day = 0; day < DAYS.length; day++) {
            for (int hour = START_HOUR; hour <= END_HOUR; hour++) {
                int colIndex = day + 1;
                int rowIndex = hour - START_HOUR + 1;

                StackPane cellPane = createEmptyCell();
                grid.add(cellPane, colIndex, rowIndex);
            }
        }

        return grid;
    }

    // Carrega os treinos e preenche a grelha
    // Carrega os treinos e preenche a grelha
    public void loadWorkoutsForWeek(LocalDate dateInWeek) {
        this.currentWeek = dateInWeek;
        // TODO: Limpar workouts antigos da grelha

        List<Workout> workouts = workoutCalendarController.getWorkoutsForWeek(dateInWeek);

        for (Workout workout : workouts) {

            // SÓ DESENHA NO HORÁRIO SE TIVER HORA MARCADA
            if (workout.getScheduledTime() != null) {

                // Encontrar a célula correta
                int dayIndex = workout.getScheduledDate().getDayOfWeek().getValue() - 1; // 0=Seg, 6=Dom

                // --- 1ª CORREÇÃO ---
                // Usar o novo método getScheduledTime()
                int hour = workout.getScheduledTime().getHour();

                if (hour >= START_HOUR && hour <= END_HOUR) {
                    int colIndex = dayIndex + 1;
                    int rowIndex = hour - START_HOUR + 1;

                    // Apanha o StackPane que está nessa célula
                    StackPane cell = (StackPane) getNodeByRowColumnIndex(rowIndex, colIndex, gridPane);

                    if (cell != null) {
                        // Adiciona um "bloco" de workout
                        VBox workoutBlock = new VBox();
                        workoutBlock.setStyle("-fx-background-color: #2196F3; -fx-padding: 5;");

                        // --- 2ª CORREÇÃO ---
                        // Usar getName() em vez de getWorkoutName()
                        Label workoutLabel = new Label(workout.getName());

                        workoutLabel.setTextFill(Color.WHITE);
                        workoutLabel.setFont(Font.font("System", FontWeight.BOLD, 10));
                        workoutBlock.getChildren().add(workoutLabel);
                        cell.getChildren().add(workoutBlock); // Adiciona o bloco à célula
                    }
                }
            }
        }
    }

    // Célula de cabeçalho (Dias/Horas)
    private StackPane createHeaderCell(String text) {
        StackPane pane = new StackPane();
        pane.setPadding(new Insets(8));
        pane.setStyle("-fx-background-color: #E0E0E0; -fx-border-color: #BDBDBD; -fx-border-width: 0.5;");
        pane.setAlignment(Pos.CENTER);

        Label label = new Label(text);
        label.setFont(Font.font("System", FontWeight.BOLD, 12));
        pane.getChildren().add(label);
        return pane;
    }

    // Célula vazia do horário
    private StackPane createEmptyCell() {
        StackPane pane = new StackPane();
        pane.setPadding(new Insets(2));
        pane.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #EEEEEE; -fx-border-width: 0.5;");
        pane.setMinSize(120, 60); // Define um tamanho mínimo
        return pane;
    }

// Helper para encontrar um Nó (Node) no GridPane
    private javafx.scene.Node getNodeByRowColumnIndex(final int row, final int column, GridPane gridPane) {
        for (javafx.scene.Node node : gridPane.getChildren()) {

            // Obter os índices como Objetos Integer (que podem ser null)
            Integer nodeRow = GridPane.getRowIndex(node);
            Integer nodeCol = GridPane.getColumnIndex(node);

            // CORREÇÃO:
            // Verificar se os índices não são nulos ANTES de tentar compará-los.
            if (nodeRow != null && nodeCol != null) {
                if (nodeRow == row && nodeCol == column) {
                    return node;
                }
            }
        }
        return null;
    }
}
