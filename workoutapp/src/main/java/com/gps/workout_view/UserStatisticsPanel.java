package com.gps.workout_view;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.*;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import com.gps.workout_data.ExerciseCategory;
import com.gps.workout_data.Exercise;
import com.gps.workout_data.PersonalRecord;
import com.gps.workout_controller.UserStatisticsController;
import com.gps.workout_controller.UserStatisticsController.FrequencyStatistics;
import com.gps.workout_controller.UserStatisticsController.ProgressionDataPoint;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.LinkedHashMap;
import java.util.stream.Collectors;



public class UserStatisticsPanel {

    private UserStatisticsController controller;
    private BorderPane view;

    // Chart components
    private PieChart categoryChart;
    private BarChart<String, Number> weeklyChart;

    // AC 5: Time Period Selection variables
    private LocalDate currentStartDate;
    private LocalDate currentEndDate;
    private ChoiceBox<String> timePeriodSelector;
    private Map<String, LocalDate[]> periodMap; // Maps string to date range

    // Color scheme - consistent with ExerciseLibraryPanel
    private static final String PRIMARY_COLOR = "#FFFFFF";
    private static final String SECONDARY_COLOR = "#2196F3";
    private static final String ACCENT_COLOR = "#1976D2";
    private static final String ACCENT_LIGHT = "#64B5F6";
    private static final String TEXT_COLOR = "#212121";
    private static final String LIGHT_GRAY = "#F5F5F5";
    private static final String SHADOW_EFFECT = "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0.5, 0, 0);";

    /**
     * Constructor with controller injection.
     */
    public UserStatisticsPanel(UserStatisticsController controller) {
        this.controller = controller;
        initializeTimePeriods();
        controller.recalculateStatistics();
        view = new BorderPane();
        view.setStyle("-fx-background-color: " + LIGHT_GRAY + ";");

        initializeComponents();
    }

    /**
     * AC 5 Helper: Sets up the date ranges and the default period.
     */
    private void initializeTimePeriods() {
        currentEndDate = LocalDate.now();
        // LinkedHashMap to maintain display order
        periodMap = new LinkedHashMap<>();
        periodMap.put("Last 7 Days", new LocalDate[]{currentEndDate.minusDays(6), currentEndDate});
        periodMap.put("Last 30 Days", new LocalDate[]{currentEndDate.minusDays(29), currentEndDate});
        periodMap.put("Last 90 Days", new LocalDate[]{currentEndDate.minusDays(89), currentEndDate});
        periodMap.put("Last 1 Year", new LocalDate[]{currentEndDate.minusYears(1).plusDays(1), currentEndDate});

        // Default to the last 90 days
        currentStartDate = periodMap.get("Last 90 Days")[0];
    }

    /**
     * Returns the view component for integration into the main application.
     */
    public Node getView() {
        return view;
    }

    /**
     * Initializes all UI components and layout structure.
     */
    private void initializeComponents() {
        // Top: Header
        VBox header = createHeader();
        view.setTop(header);

        // Left: KPI Panel (Contains AC 2 frequency stats)
        VBox kpiPanel = createKpiPanel();
        view.setLeft(kpiPanel);

        // Center: Charts (Scrollable)
        VBox chartsPanel = createChartsPanel();

        // FIX: Wrap chartsPanel in ScrollPane and configure it for vertical scrolling
        ScrollPane scrollPane = new ScrollPane(chartsPanel);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER); // Disable horizontal scrolling
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");

        // Ensure the VBox content inside the ScrollPane can grow vertically
        chartsPanel.setFillWidth(true);

        view.setCenter(scrollPane);
    }

    private VBox createHeader() {
        VBox header = new VBox();
        header.setStyle("-fx-background-color: " + SECONDARY_COLOR + "; -fx-padding: 20;");
        header.setAlignment(Pos.CENTER);

        Label titleLabel = new Label("Workout Statistics");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.WHITE);

        Label subtitleLabel = new Label("Track your progress and achievements");
        subtitleLabel.setFont(Font.font("System", 14));
        subtitleLabel.setTextFill(Color.WHITE);
        subtitleLabel.setStyle("-fx-opacity: 0.9;");

        header.getChildren().addAll(titleLabel, subtitleLabel);
        return header;
    }

    /**
     * Creates the KPI panel, updated with AC 2 (Workout Frequency Statistics).
     */
    private VBox createKpiPanel() {
        VBox kpiPanel = new VBox(15);
        kpiPanel.setPadding(new Insets(20));
        kpiPanel.setPrefWidth(280);
        kpiPanel.setStyle("-fx-background-color: " + PRIMARY_COLOR + ";");

        // Section title
        Label sectionLabel = new Label("Summary");
        sectionLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
        sectionLabel.setTextFill(Color.web(TEXT_COLOR));

        // AC 2, 5: Get filtered frequency stats
        FrequencyStatistics freqStats = controller.getWorkoutFrequency(currentStartDate, currentEndDate);

        // 1. Total Workouts (Filtered by period)
        VBox workoutsCard = createStatCard(
                "Workouts Completed (in period)",
                String.valueOf(freqStats.totalWorkouts),
                ""
        );

        // 2. Avg. Workouts / Week (AC 2)
        VBox avgWeeklyCard = createStatCard(
                "Avg. Workouts / Week",
                String.format("%.2f", freqStats.avgPerWeek),
                "🗓️"
        );

        // 3. Avg. Workouts / Month (AC 2)
        VBox avgMonthlyCard = createStatCard(
                "Avg. Workouts / Month",
                String.format("%.2f", freqStats.avgPerMonth),
                "📅"
        );

        // Existing KPIs
        VBox weightCard = createStatCard(
                "Total Weight Lifted (All Time)",
                String.format("%.0f kg", controller.getTotalWeightLifted()),
                ""
        );

        VBox timeCard = createStatCard(
                "Total Time Exercised (All Time)",
                String.format("%d min", controller.getTotalMinutesExercised()),
                ""
        );

        VBox completionCard = createStatCard(
                "Completion Rate",
                String.format("%.1f%%", controller.getCompletionRate()),
                ""
        );

        kpiPanel.getChildren().addAll(
                sectionLabel,
                workoutsCard,
                avgWeeklyCard,   // AC 2
                avgMonthlyCard,  // AC 2
                weightCard,
                timeCard,
                completionCard
        );

        return kpiPanel;
    }

    private VBox createStatCard(String title, String value, String emoji) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(15));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle(
                "-fx-background-color: " + LIGHT_GRAY + ";" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-color: " + SECONDARY_COLOR + ";" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 8;" +
                        SHADOW_EFFECT
        );

        Label emojiLabel = new Label(emoji);
        emojiLabel.setFont(Font.font("System", 24));

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("System", FontWeight.NORMAL, 13));
        titleLabel.setTextFill(Color.GRAY);
        titleLabel.setWrapText(true);

        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("System", FontWeight.BOLD, 22));
        valueLabel.setTextFill(Color.web(ACCENT_COLOR));

        card.getChildren().addAll(emojiLabel, titleLabel, valueLabel);
        return card;
    }

    /**
     * Creates the charts panel, including all new advanced components.
     */
    private VBox createChartsPanel() {
        VBox chartsPanel = new VBox(20);
        chartsPanel.setPadding(new Insets(20));
        chartsPanel.setStyle("-fx-background-color: " + PRIMARY_COLOR + ";");

        // Section title
        Label sectionLabel = new Label("Detailed Analytics");
        sectionLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
        sectionLabel.setTextFill(Color.web(TEXT_COLOR));

        // AC 5: Time Period Selector
        HBox timeSelector = createTimePeriodSelector();

        // Existing charts (Using all-time data)
        categoryChart = createCategoryChart();
        weeklyChart = createWeeklyProgressChart();

        // AC 1: Progression Chart Panel
        VBox progressionPanel = createProgressionChartPanel();

        // AC 3: Personal Records Panel
        VBox prPanel = createPersonalRecordsPanel();

        // AC 7: Data Export Button
        HBox exportBox = createDataExportButton();

        chartsPanel.getChildren().addAll(
                sectionLabel,
                timeSelector,     // AC 5
                categoryChart,
                weeklyChart,
                progressionPanel, // AC 1, (and implicitly AC 4 placeholder)
                prPanel,          // AC 3
                exportBox         // AC 7
        );

        return chartsPanel;
    }

    /**
     * AC 5: Creates the time period selector UI and handles refresh logic.
     */
    private HBox createTimePeriodSelector() {
        Label label = new Label("View Period-Filtered Data For:");
        label.setFont(Font.font("System", FontWeight.BOLD, 14));

        timePeriodSelector = new ChoiceBox<>(FXCollections.observableArrayList(periodMap.keySet()));

        // Set initial value based on currentStartDate
        String initialValue = periodMap.entrySet().stream()
                .filter(entry -> entry.getValue()[0].equals(currentStartDate))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse("Last 90 Days");

        timePeriodSelector.setValue(initialValue);
        timePeriodSelector.setPrefWidth(150);

        // Listener to update all components when selection changes
        timePeriodSelector.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && periodMap.containsKey(newVal)) {
                LocalDate[] dates = periodMap.get(newVal);
                currentStartDate = dates[0];
                currentEndDate = dates[1];
                refreshStatistics(); // Trigger full refresh
            }
        });

        HBox selectorBox = new HBox(10, label, timePeriodSelector);
        selectorBox.setAlignment(Pos.CENTER_LEFT);
        selectorBox.setPadding(new Insets(10, 0, 10, 0));
        return selectorBox;
    }

    /**
     * AC 1, 5: Creates the chart panel for weight progression tracking.
     */
    private VBox createProgressionChartPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(15));
        panel.setStyle("-fx-background-color: " + LIGHT_GRAY + "; -fx-background-radius: 8; " + SHADOW_EFFECT);

        Label title = new Label("💪 Weight Progression / Trend Analysis (AC 1, 4, 5)");
        title.setFont(Font.font("System", FontWeight.BOLD, 16));

        // 1. Exercise Selector
        List<Exercise> allExercises = controller.getExerciseLibrary().getAllExercises();
        ObservableList<String> exerciseNames = FXCollections.observableArrayList(
                allExercises.stream().map(Exercise::getName).collect(Collectors.toList())
        );

        ChoiceBox<String> exerciseSelector = new ChoiceBox<>(exerciseNames);
        exerciseSelector.setPrefWidth(250);

        String defaultExercise = exerciseNames.isEmpty() ? "No Exercises Found" : exerciseNames.get(0);
        exerciseSelector.setValue(defaultExercise);

        // 2. Chart Area
        final CategoryAxis xAxis = new CategoryAxis();
        final NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel("Date");
        yAxis.setLabel("Max Weight Lifted (kg)");
        final LineChart<String, Number> lineChart = new LineChart<>(xAxis, yAxis);
        lineChart.setTitle("Weight Progression for " + defaultExercise);
        lineChart.setPrefHeight(300); // Fixed height for scrolling stability

        // 3. Listener (on selection change, update chart)
        exerciseSelector.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                lineChart.setTitle("Weight Progression for " + newVal);
                updateProgressionChart(lineChart, newVal, allExercises);
            }
        });

        // 4. Initial Chart Population
        if (!exerciseNames.isEmpty()) {
            updateProgressionChart(lineChart, defaultExercise, allExercises);
        } else {
            lineChart.getData().clear();
            lineChart.setTitle("Weight Progression (No Data)");
        }

        panel.getChildren().addAll(title, exerciseSelector, lineChart);
        return panel;
    }

    private void updateProgressionChart(LineChart<String, Number> chart, String exerciseName, List<Exercise> allExercises) {
        chart.getData().clear();

        String exerciseId = allExercises.stream()
                .filter(e -> e.getName().equals(exerciseName))
                .findFirst()
                .map(Exercise::getId)
                .orElse(null);

        if (exerciseId == null) return;

        // AC 1, AC 5: Fetch filtered data
        List<ProgressionDataPoint> dataPoints = controller.getExerciseProgressionData(exerciseId, currentStartDate, currentEndDate);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName(exerciseName);

        for (ProgressionDataPoint point : dataPoints) {
            series.getData().add(new XYChart.Data<>(point.getDate().toString(), point.getMaxWeight()));
        }

        chart.getData().add(series);
    }

    /**
     * AC 3: Creates the panel to display all Personal Records.
     */
    private VBox createPersonalRecordsPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(15));
        panel.setStyle("-fx-background-color: " + LIGHT_GRAY + "; -fx-background-radius: 8; " + SHADOW_EFFECT);

        Label title = new Label("🏆 Personal Records (AC 3)");
        title.setFont(Font.font("System", FontWeight.BOLD, 16));

        VBox recordsBox = new VBox(5);
        recordsBox.setPadding(new Insets(5));
        recordsBox.setStyle("-fx-background-color: " + PRIMARY_COLOR + "; -fx-border-color: #DDD; -fx-border-radius: 4;");

        List<PersonalRecord> prs = controller.getAllPersonalRecords();

        if (prs.isEmpty()) {
            recordsBox.getChildren().add(new Label("No personal records achieved yet. Keep lifting!"));
        } else {
            // Header row
            HBox header = new HBox(10,
                    createPRLabel("Exercise", FontWeight.BOLD, 14, 200),
                    createPRLabel("Max Weight", FontWeight.BOLD, 14, 120),
                    createPRLabel("Date Achieved", FontWeight.BOLD, 14, 120)
            );
            header.setStyle("-fx-border-width: 0 0 1 0; -fx-border-color: #DDD; -fx-padding: 0 0 5 0;");
            recordsBox.getChildren().add(header);

            for (PersonalRecord pr : prs) {
                HBox row = new HBox(10,
                        createPRLabel(pr.getExerciseName(), FontWeight.NORMAL, 14, 200),
                        createPRLabel(String.format("%.1f kg", pr.getMaxWeight()), FontWeight.BOLD, 14, 120),
                        createPRLabel(pr.getDateAchieved().toString(), FontWeight.NORMAL, 14, 120)
                );
                recordsBox.getChildren().add(row);
            }
        }

        panel.getChildren().addAll(title, recordsBox);
        return panel;
    }

    private Label createPRLabel(String text, FontWeight weight, int size, int width) {
        Label label = new Label(text);
        label.setFont(Font.font("System", weight, size));
        label.setPrefWidth(width);
        return label;
    }

    /**
     * AC 7: Creates the data export button UI.
     */
    private HBox createDataExportButton() {
        Label label = new Label("Export All Historical Data (AC 7):");
        label.setFont(Font.font("System", FontWeight.BOLD, 14));

        Button csvButton = new Button("Export CSV");
        csvButton.setStyle("-fx-background-color: " + ACCENT_COLOR + "; -fx-text-fill: white;");
        csvButton.setOnAction(e -> {
            String data = controller.exportProgressData(UserStatisticsController.ExportFormat.CSV);
            System.out.println("--- CSV Export Initiated --- (See console for data sample)");
        });

        Button jsonButton = new Button("Export JSON");
        jsonButton.setStyle("-fx-background-color: " + ACCENT_COLOR + "; -fx-text-fill: white;");
        jsonButton.setOnAction(e -> {
            String data = controller.exportProgressData(UserStatisticsController.ExportFormat.JSON);
            System.out.println("--- JSON Export Initiated --- (See console for data sample)");
        });

        HBox exportBox = new HBox(10, label, csvButton, jsonButton);
        exportBox.setAlignment(Pos.CENTER_LEFT);
        exportBox.setPadding(new Insets(10, 0, 10, 0));
        return exportBox;
    }

    /**
     * Creates a pie chart showing workout distribution by category. (Uses ALL-TIME data)
     */
    private PieChart createCategoryChart() {
        Map<ExerciseCategory, Integer> categoryData = controller.getWorkoutsByCategory();

        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();

        if (categoryData.isEmpty()) {
            pieChartData.add(new PieChart.Data("No data available", 1));
        } else {
            for (Map.Entry<ExerciseCategory, Integer> entry : categoryData.entrySet()) {
                pieChartData.add(new PieChart.Data(
                        entry.getKey().toString(),
                        entry.getValue()
                ));
            }
        }

        PieChart chart = new PieChart(pieChartData);
        chart.setTitle("Workouts by Category (All Time)");
        chart.setLegendVisible(true);
        chart.setLabelsVisible(true);
        chart.setPrefHeight(300); // FIX: Set height for scrolling stability

        chart.setAnimated(false);
        String pieChartStyle =
                ".default-color0.chart-pie { -fx-pie-color: " + ACCENT_COLOR + "; }" +
                        ".default-color1.chart-pie { -fx-pie-color: " + SECONDARY_COLOR + "; }" +
                        ".default-color2.chart-pie { -fx-pie-color: " + ACCENT_LIGHT + "; }";
        chart.setStyle(pieChartStyle);

        return chart;
    }

    /**
     * Creates a bar chart showing weekly workout progress. (Uses ALL-TIME data)
     */
    private BarChart<String, Number> createWeeklyProgressChart() {
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Week");

        NumberAxis yAxis = new NumberAxis(0, 6, 1);
        yAxis.setLabel("Number of Workouts");
        yAxis.setMinorTickVisible(false);

        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle("Weekly Progress (All Time)");
        chart.setLegendVisible(false);
        chart.setPrefHeight(300); // FIX: Set height for scrolling stability

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Workouts");

        Map<LocalDate, Integer> dateData = controller.getWorkoutsByDate();
        Map<String, Integer> weeklyData = aggregateByWeek(dateData);

        if (weeklyData.isEmpty()) {
            series.getData().add(new XYChart.Data<>("No data", 0));
        } else {
            for (Map.Entry<String, Integer> entry : weeklyData.entrySet()) {
                series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
            }
        }

        chart.getData().add(series);

        chart.setAnimated(false);
        String barChartStyle = ".default-color0.chart-bar { -fx-bar-fill: " + SECONDARY_COLOR + "; }";
        chart.setStyle(barChartStyle);

        return chart;
    }

    /**
     * Aggregates daily workout data into weekly totals.
     */
    private Map<String, Integer> aggregateByWeek(Map<LocalDate, Integer> dailyData) {
        Map<String, Integer> weeklyData = new TreeMap<>();
        WeekFields weekFields = WeekFields.of(Locale.getDefault());

        for (Map.Entry<LocalDate, Integer> entry : dailyData.entrySet()) {
            LocalDate date = entry.getKey();
            int year = date.get(weekFields.weekBasedYear());
            int week = date.get(weekFields.weekOfWeekBasedYear());

            String weekLabel = year + " - Week " + week;
            weeklyData.merge(weekLabel, entry.getValue(), Integer::sum);
        }

        return weeklyData;
    }

    /**
     * Refreshes all statistics displays with current data, triggered by time period selection or workout completion.
     */
    public void refreshStatistics() {
        controller.recalculateStatistics();

        // Rebuild the UI to reflect new time period filters
        view.getChildren().clear();
        initializeComponents();
    }
}