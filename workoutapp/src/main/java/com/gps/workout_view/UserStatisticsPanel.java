package com.gps.workout_view;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.*;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import com.gps.workout_data.ExerciseCategory;
import com.gps.workout_controller.UserStatisticsController;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;


public class UserStatisticsPanel {

    private UserStatisticsController controller;
    private BorderPane view;
    
    // KPI components for potential dynamic updates
    private Label workoutsLabel;
    private Label weightLabel;
    private Label timeLabel;
    private Label completionLabel;
    
    // Chart components
    private PieChart categoryChart;
    private BarChart<String, Number> weeklyChart;
    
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
     * Follows the same pattern as ExerciseLibraryPanel.
     * 
     * @param controller The controller handling statistics business logic
     */
    public UserStatisticsPanel(UserStatisticsController controller) {
        this.controller = controller;
        controller.recalculateStatistics();
        view = new BorderPane();
        view.setStyle("-fx-background-color: " + LIGHT_GRAY + ";");
        
        initializeComponents();
    }

    /**
     * Returns the view component for integration into the main application.
     * 
     * @return The root BorderPane containing all statistics UI
     */
    public Node getView() {
        return view;
    }

    /**
     * Initializes all UI components and layout structure.
     * Organizes the view into: Header (top), KPIs (left), Charts (center)
     */
    private void initializeComponents() {
        // Top: Header
        VBox header = createHeader();
        view.setTop(header);
        
        // Left: KPI Panel
        VBox kpiPanel = createKpiPanel();
        view.setLeft(kpiPanel);
        
        // Center: Charts
        VBox chartsPanel = createChartsPanel();
        view.setCenter(chartsPanel);
    }

    /**
     * Creates the header section with title.
     * Maintains consistency with ExerciseLibraryPanel header style.
     * 
     * @return VBox containing the header
     */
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
     * Creates the KPI (Key Performance Indicator) panel.
     * Displays summary statistics in card format.
     * Uses ONLY controller methods - no direct UserStatistics access.
     * 
     * @return VBox containing all KPI cards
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
        
        // Create KPI cards using controller methods
        VBox workoutsCard = createStatCard(
            "Workouts Completed", 
            String.valueOf(controller.getTotalWorkoutsCompleted()),
            ""
        );
        
        VBox weightCard = createStatCard(
            "Total Weight Lifted",
            String.format("%.0f kg", controller.getTotalWeightLifted()),
            ""
        );
        
        VBox timeCard = createStatCard(
            "Time Exercised",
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
            weightCard,
            timeCard,
            completionCard
        );
        
        return kpiPanel;
    }

    /**
     * Creates a single KPI card with consistent styling.
     * 
     * @param title The metric name
     * @param value The metric value
     * @param emoji Visual indicator (optional decoration)
     * @return VBox containing the formatted card
     */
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
     * Creates the charts panel containing category and weekly progress charts.
     * 
     * @return VBox containing both charts
     */
    private VBox createChartsPanel() {
        VBox chartsPanel = new VBox(20);
        chartsPanel.setPadding(new Insets(20));
        chartsPanel.setStyle("-fx-background-color: " + PRIMARY_COLOR + ";");
        
        // Section title
        Label sectionLabel = new Label("Detailed Analytics");
        sectionLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
        sectionLabel.setTextFill(Color.web(TEXT_COLOR));
        
        // Create charts
        categoryChart = createCategoryChart();
        weeklyChart = createWeeklyProgressChart();
        
        chartsPanel.getChildren().addAll(
            sectionLabel,
            categoryChart,
            weeklyChart
        );
        
        return chartsPanel;
    }

    /**
     * Creates a pie chart showing workout distribution by category.
     * Uses controller method to get category data.
     * 
     * @return PieChart displaying category breakdown
     */
    private PieChart createCategoryChart() {
        // Get data through controller method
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
        chart.setTitle("Workouts by Category");
        chart.setLegendVisible(true);
        chart.setLabelsVisible(true);
        
        // Apply custom colors
        chart.setAnimated(false);
        String pieChartStyle =
            ".default-color0.chart-pie { -fx-pie-color: " + ACCENT_COLOR + "; }" +
            ".default-color1.chart-pie { -fx-pie-color: " + SECONDARY_COLOR + "; }" +
            ".default-color2.chart-pie { -fx-pie-color: " + ACCENT_LIGHT + "; }";
        chart.setStyle(pieChartStyle);
        
        return chart;
    }

    /**
     * Creates a bar chart showing weekly workout progress.
     * Groups daily data into weekly aggregates.
     * Uses controller method to get date data.
     * 
     * @return BarChart displaying weekly workout counts
     */
    private BarChart<String, Number> createWeeklyProgressChart() {
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Week");
        
        // Y-axis with integer-only values
        NumberAxis yAxis = new NumberAxis(0, 6, 1);
        yAxis.setLabel("Number of Workouts");
        yAxis.setMinorTickVisible(false);
        
        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle("Weekly Progress");
        chart.setLegendVisible(false);
        
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Workouts");
        
        // Get data through controller method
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
        
        // Apply custom bar color
        chart.setAnimated(false);
        String barChartStyle = ".default-color0.chart-bar { -fx-bar-fill: " + SECONDARY_COLOR + "; }";
        chart.setStyle(barChartStyle);
        
        return chart;
    }

    /**
     * Aggregates daily workout data into weekly totals.
     * Uses ISO week-based year system for consistent grouping.
     * 
     * @param dailyData Map of dates to workout counts
     * @return Map of week labels to aggregated workout counts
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
     * Refreshes all statistics displays with current data.
     * Call this method when underlying data changes.
     */
    public void refreshStatistics() {
        controller.recalculateStatistics();
        initializeComponents();
    }
}
