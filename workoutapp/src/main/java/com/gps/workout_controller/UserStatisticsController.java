package com.gps.workout_controller;

import com.gps.workout_data.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import com.fasterxml.jackson.databind.ObjectMapper;

public class UserStatisticsController {
    private UserStatistics userStatistics;
    private ExerciseLibrary exerciseLibrary;
    private WorkoutCalendar workoutCalendar;

    public UserStatisticsController(UserStatistics userStatistics, ExerciseLibrary exerciseLibrary, WorkoutCalendar workoutCalendar) {
        this.userStatistics = userStatistics;
        this.exerciseLibrary = exerciseLibrary;
        this.workoutCalendar = workoutCalendar;
    }

    // ==================== NEW ADVANCED TRACKING DATA STRUCTURES ====================

    /** AC 1, 4: Simple structure to return data points for a chart. */
    public static class ProgressionDataPoint {
        private LocalDate date;
        private double maxWeight;

        public ProgressionDataPoint(LocalDate date, double maxWeight) {
            this.date = date;
            this.maxWeight = maxWeight;
        }

        public LocalDate getDate() { return date; }
        public double getMaxWeight() { return maxWeight; }
    }

    /** AC 2: Structure to return overall frequency statistics. */
    public static class FrequencyStatistics {
        public double avgPerWeek;
        public double avgPerMonth;
        public int totalWorkouts;

        public FrequencyStatistics(double avgPerWeek, double avgPerMonth, int totalWorkouts) {
            this.avgPerWeek = avgPerWeek;
            this.avgPerMonth = avgPerMonth;
            this.totalWorkouts = totalWorkouts;
        }
    }

    /** AC 7: Helper class for export format constants. */
    public static class ExportFormat {
        public static final String CSV = "csv";
        public static final String JSON = "json";
    }

    // ==================== EXISTING GETTER METHODS ====================

    public int getTotalWorkoutsCompleted() {
        return userStatistics.getTotalWorkoutsCompleted();
    }

    public double getTotalWeightLifted() {
        return userStatistics.getTotalWeightLifted();
    }

    public int getTotalMinutesExercised() {
        return userStatistics.getTotalMinutesExercised();
    }

    public double getCompletionRate() {
        return userStatistics.getCompletionRate();
    }

    public Map<ExerciseCategory, Integer> getWorkoutsByCategory() {
        return userStatistics.getWorkoutsByCategory();
    }

    public Map<LocalDate, Integer> getWorkoutsByDate() {
        return userStatistics.getWorkoutsByDate();
    }

    /** * FIX: Public getter for ExerciseLibrary needed by UserStatisticsPanel.
     */
    public ExerciseLibrary getExerciseLibrary() {
        return this.exerciseLibrary;
    }

    // ==================== NEW ADVANCED TRACKING METHODS ====================

    /**
     * AC 1, 5: Gets the max weight lifted for a specific exercise on each date
     * within a time period for a progression chart.
     */
    public List<ProgressionDataPoint> getExerciseProgressionData(String exerciseId, LocalDate startDate, LocalDate endDate) {

        List<Workout> completedWorkouts = workoutCalendar.getCompletedWorkouts().stream()
                // AC 5: Filter by time period.
                .filter(w -> w.getScheduledDate().isAfter(startDate.minusDays(1)) && w.getScheduledDate().isBefore(endDate.plusDays(1)))
                .collect(Collectors.toList());

        Map<LocalDate, Double> maxWeightsByDate = new HashMap<>();

        for (Workout workout : completedWorkouts) {
            for (WorkoutExercise we : workout.getExercises()) {
                if (we.getExerciseId().equals(exerciseId)) {
                    double maxWeightInWorkout = 0.0;
                    if (we.getCompletedSets() != null) {
                        for (SetCompletion set : we.getCompletedSets()) {
                            maxWeightInWorkout = Math.max(maxWeightInWorkout, set.getWeightUsed());
                        }
                    }

                    if (maxWeightInWorkout > 0) {
                        maxWeightsByDate.merge(workout.getScheduledDate(), maxWeightInWorkout, Math::max);
                    }
                }
            }
        }

        return maxWeightsByDate.entrySet().stream()
                .map(entry -> new ProgressionDataPoint(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(ProgressionDataPoint::getDate))
                .collect(Collectors.toList());
    }

    /**
     * AC 4, 5: Calculates the average max weight for exercises targeting a muscle group
     * on each date within a time period for trend analysis.
     */
    public List<ProgressionDataPoint> getMuscleGroupProgressionData(MuscleGroup muscleGroup, LocalDate startDate, LocalDate endDate) {

        // 1. Find all exercises targeting this muscle group
        List<String> targetExerciseIds = exerciseLibrary.getAllExercises().stream()
                .filter(e -> e.getTargetMuscles() != null && e.getTargetMuscles().contains(muscleGroup))
                .map(Exercise::getId)
                .collect(Collectors.toList());

        List<Workout> completedWorkouts = workoutCalendar.getCompletedWorkouts().stream()
                // AC 5: Filter by time period
                .filter(w -> w.getScheduledDate().isAfter(startDate.minusDays(1)) && w.getScheduledDate().isBefore(endDate.plusDays(1)))
                .collect(Collectors.toList());

        Map<LocalDate, Double> averageMaxWeightByDate = new HashMap<>();

        for (Workout workout : completedWorkouts) {
            double totalMaxWeight = 0.0;
            int count = 0;

            for (WorkoutExercise we : workout.getExercises()) {
                if (targetExerciseIds.contains(we.getExerciseId())) {
                    double maxWeightInExercise = 0.0;
                    if (we.getCompletedSets() != null) {
                        for (SetCompletion set : we.getCompletedSets()) {
                            maxWeightInExercise = Math.max(maxWeightInExercise, set.getWeightUsed());
                        }
                    }
                    if (maxWeightInExercise > 0) {
                        totalMaxWeight += maxWeightInExercise;
                        count++;
                    }
                }
            }

            if (count > 0) {
                double averageMaxWeight = totalMaxWeight / count;
                averageMaxWeightByDate.merge(workout.getScheduledDate(), averageMaxWeight, Math::max);
            }
        }

        return averageMaxWeightByDate.entrySet().stream()
                .map(entry -> new ProgressionDataPoint(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(ProgressionDataPoint::getDate))
                .collect(Collectors.toList());
    }

    /**
     * AC 2, 5: Calculates total workouts and average frequency over a selected period.
     */
    public FrequencyStatistics getWorkoutFrequency(LocalDate startDate, LocalDate endDate) {
        long daysBetween = ChronoUnit.DAYS.between(startDate, endDate) + 1;

        long workoutCount = workoutCalendar.getCompletedWorkouts().stream()
                // AC 5: Filter by time period
                .filter(w -> w.getScheduledDate().isAfter(startDate.minusDays(1)) && w.getScheduledDate().isBefore(endDate.plusDays(1)))
                .count();

        if (daysBetween <= 0) {
            return new FrequencyStatistics(0, 0, (int) workoutCount);
        }

        double avgPerWeek = (double) workoutCount / daysBetween * 7.0;
        double avgPerMonth = (double) workoutCount / daysBetween * 30.44;

        return new FrequencyStatistics(avgPerWeek, avgPerMonth, (int) workoutCount);
    }

    /**
     * AC 3: Retrieves all personal records tracked by the system.
     */
    public List<PersonalRecord> getAllPersonalRecords() {
        return userStatistics.getPersonalRecords().values().stream()
                .sorted(Comparator.comparing(PersonalRecord::getMaxWeight).reversed())
                .collect(Collectors.toList());
    }

    /**
     * AC 7: Exports all historical progress data to CSV or JSON format.
     */
    public String exportProgressData(String format) {

        List<Map<String, Object>> exportData = workoutCalendar.getCompletedWorkouts().stream()
                .flatMap(workout ->
                        workout.getExercises().stream().flatMap(we -> {
                            Exercise ex = exerciseLibrary.getExerciseById(we.getExerciseId());
                            String exerciseName = ex != null ? ex.getName() : "Unknown";

                            if (we.getCompletedSets() == null) {
                                return Stream.<Map<String, Object>>empty();
                            }

                            return we.getCompletedSets().stream().map(set -> {
                                Map<String, Object> data = new HashMap<>();
                                data.put("date", workout.getScheduledDate().toString());
                                data.put("exerciseName", exerciseName);
                                data.put("setNumber", set.getSetNumber());
                                data.put("repsCompleted", set.getRepsCompleted());
                                data.put("weightUsed_kg", set.getWeightUsed());
                                data.put("durationSeconds", set.getDurationSeconds());
                                data.put("completedAt", set.getCompletedAt().toString());
                                return data;
                            });
                        })
                ).collect(Collectors.toList());

        if (ExportFormat.JSON.equalsIgnoreCase(format)) {
            try {
                ObjectMapper mapper = new ObjectMapper();
                return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(exportData);
            } catch (Exception e) {
                e.printStackTrace();
                return "{\"error\": \"Error exporting JSON. Check Jackson dependency and configuration.\", \"count\": " + exportData.size() + "}";
            }
        } else if (ExportFormat.CSV.equalsIgnoreCase(format)) {
            StringBuilder csv = new StringBuilder();
            csv.append("Date,Exercise Name,Set,Reps,Weight Used (kg),Duration (s),Completed At\n");

            for (Map<String, Object> record : exportData) {
                csv.append(String.format("%s,\"%s\",%d,%d,%.2f,%d,%s\n",
                        record.get("date"),
                        record.get("exerciseName"),
                        record.get("setNumber"),
                        record.get("repsCompleted"),
                        record.get("weightUsed_kg"),
                        record.get("durationSeconds"),
                        record.get("completedAt")
                ));
            }
            return csv.toString();
        } else {
            return "Unsupported export format. Please choose 'csv' or 'json'.";
        }
    }

    // ==================== DATA MODIFICATION / PERSISTENCE METHODS ====================

    public void recordWorkout(LocalDate date, ExerciseCategory category,
                              double weightLifted, int duration) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    public void resetStatistics() {
        userStatistics = new UserStatistics();
    }

    public void recalculateStatistics() {
        userStatistics.recalculate(exerciseLibrary, workoutCalendar);
    }

    public void saveStatistics() throws Exception {
        throw new UnsupportedOperationException("Persistence not yet implemented");
    }

    public void loadStatistics() throws Exception {
        throw new UnsupportedOperationException("Persistence not yet implemented");
    }

    public String getStatisticsSummary() {
        return String.format(
                "Workouts: %d | Weight: %.1f kg | Time: %d min | Completion: %.1f%%",
                getTotalWorkoutsCompleted(),
                getTotalWeightLifted(),
                getTotalMinutesExercised(),
                getCompletionRate()
        );
    }

    public boolean hasData() {
        return getTotalWorkoutsCompleted() > 0 ||
                !getWorkoutsByCategory().isEmpty() ||
                !getWorkoutsByDate().isEmpty();
    }
}