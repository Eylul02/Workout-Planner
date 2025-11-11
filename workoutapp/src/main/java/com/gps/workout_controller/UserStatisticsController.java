package com.gps.workout_controller;

import com.gps.workout_data.ExerciseCategory;
import com.gps.workout_data.UserStatistics;

import java.time.LocalDate;
import java.util.Map;

public class UserStatisticsController {
   private UserStatistics userStatistics;
  
   public UserStatisticsController(UserStatistics userStatistics) {
        this.userStatistics = userStatistics;
    }
    /**
     * Gets the total number of workouts completed by the user.
     * 
     * @return Total workout count
     */
    public int getTotalWorkoutsCompleted() {
        return userStatistics.getTotalWorkoutsCompleted();
    }

    /**
     * Gets the total weight lifted across all workouts.
     * 
     * @return Total weight in kilograms
     */
    public double getTotalWeightLifted() {
        return userStatistics.getTotalWeightLifted();
    }

    /**
     * Gets the total time spent exercising.
     * 
     * @return Total minutes exercised
     */
    public int getTotalMinutesExercised() {
        return userStatistics.getTotalMinutesExercised();
    }

    /**
     * Gets the workout completion rate as a percentage.
     * 
     * @return Completion rate (0-100)
     */
    public double getCompletionRate() {
        return userStatistics.getCompletionRate();
    }

    /**
     * Gets the distribution of workouts by category.
     * Used for pie chart visualization.
     * 
     * @return Map of exercise categories to workout counts
     */
    public Map<ExerciseCategory, Integer> getWorkoutsByCategory() {
        return userStatistics.getWorkoutsByCategory();
    }

    /**
     * Gets the daily workout counts by date.
     * Used for weekly progress chart.
     * 
     * @return Map of dates to workout counts
     */
    public Map<LocalDate, Integer> getWorkoutsByDate() {
        return userStatistics.getWorkoutsByDate();
    }

    // ==================== DATA MODIFICATION METHODS ====================
    // Future methods for updating statistics
    
    /**
     * Records a completed workout.
     * Updates relevant statistics and metrics.
     * 
     * @param date Date of the workout
     * @param category Exercise category
     * @param weightLifted Total weight lifted in kg
     * @param duration Duration in minutes
     */
    public void recordWorkout(LocalDate date, ExerciseCategory category, 
                             double weightLifted, int duration) {
        // TODO: Implement workout recording
        // This would:
        // 1. Update workoutsByDate
        // 2. Update workoutsByCategory
        // 3. Add to totalWeightLifted
        // 4. Add to totalMinutesExercised
        // 5. Increment totalWorkoutsCompleted
        // 6. Trigger persistence
        throw new UnsupportedOperationException("Not yet implemented");
    }

    /**
     * Updates the completion rate based on planned vs completed workouts.
     * 
     * @param planned Number of planned workouts
     * @param completed Number of completed workouts
     */
    public void updateCompletionRate(int planned, int completed) {
        if (planned > 0) {
            double rate = (completed * 100.0) / planned;
            userStatistics.setCompletionRate(rate);
        }
    }

    /**
     * Resets all statistics to zero.
     * Use with caution - this is irreversible without backup.
     */
    public void resetStatistics() {
        userStatistics = new UserStatistics();
    }

    // ==================== PERSISTENCE METHODS ====================
    
    /**
     * Recalculates all statistics from raw workout data.
     * Call this after workouts are added/modified.
     */
    public void recalculateStatistics() {
        // TODO: Implement recalculation logic
        // This would aggregate data from individual workouts
        throw new UnsupportedOperationException("Persistence not yet implemented");
    }

    /**
     * Saves current statistics to persistent storage.
     * 
     * @throws Exception if save operation fails
     */
    public void saveStatistics() throws Exception {
        // TODO: Implement persistence
        // This would save to database, file, or cloud storage
        throw new UnsupportedOperationException("Persistence not yet implemented");
    }

    /**
     * Loads statistics from persistent storage.
     * 
     * @throws Exception if load operation fails
     */
    public void loadStatistics() throws Exception {
        // TODO: Implement loading from persistence
        // This would load from database, file, or cloud storage
        throw new UnsupportedOperationException("Persistence not yet implemented");
    }

    // ==================== UTILITY METHODS ====================

    /**
     * Gets a summary string of current statistics.
     * Useful for logging or debugging.
     * 
     * @return Human-readable statistics summary
     */
    public String getStatisticsSummary() {
        return String.format(
            "Workouts: %d | Weight: %.1f kg | Time: %d min | Completion: %.1f%%",
            getTotalWorkoutsCompleted(),
            getTotalWeightLifted(),
            getTotalMinutesExercised(),
            getCompletionRate()
        );
    }

    /**
     * Checks if the user has any recorded workout data.
     * 
     * @return true if statistics exist, false if empty
     */
    public boolean hasData() {
        return getTotalWorkoutsCompleted() > 0 || 
               !getWorkoutsByCategory().isEmpty() ||
               !getWorkoutsByDate().isEmpty();
    }

    // ==================== MOCK DATA (TEMPORARY) ====================

    /**
     * Creates mock statistics data for development and testing.
     * This method simulates realistic workout data spanning multiple weeks.
     * 
     * TODO: Remove this method once real data persistence is implemented
     * 
     * @return UserStatistics object populated with mock data
     */
    private UserStatistics createMockStatistics() {
        UserStatistics mockStats = new UserStatistics();
        
        // Basic metrics
        mockStats.setTotalMinutesExercised(1250);
        mockStats.setTotalWeightLifted(15750.0); // Example: 15,750 kg total
        
        // Category distribution for pie chart
        mockStats.getWorkoutsByCategory().put(ExerciseCategory.STRENGTH, 12);
        mockStats.getWorkoutsByCategory().put(ExerciseCategory.CARDIO, 8);
        mockStats.getWorkoutsByCategory().put(ExerciseCategory.FLEXIBILITY, 5);
        
        // Weekly workout data for bar chart
        // Current week (Week 45 of 2025)
        mockStats.getWorkoutsByDate().put(LocalDate.now().minusDays(1), 2);
        mockStats.getWorkoutsByDate().put(LocalDate.now().minusDays(2), 1);
        mockStats.getWorkoutsByDate().put(LocalDate.now().minusDays(4), 2);
        
        // Previous week (Week 44)
        mockStats.getWorkoutsByDate().put(LocalDate.now().minusDays(7), 1);
        mockStats.getWorkoutsByDate().put(LocalDate.now().minusDays(9), 2);
        mockStats.getWorkoutsByDate().put(LocalDate.now().minusDays(10), 1);
        
        // Two weeks ago (Week 43)
        mockStats.getWorkoutsByDate().put(LocalDate.now().minusDays(14), 3);
        mockStats.getWorkoutsByDate().put(LocalDate.now().minusDays(16), 1);
        
        // Three weeks ago (Week 42)
        mockStats.getWorkoutsByDate().put(LocalDate.now().minusDays(21), 2);
        mockStats.getWorkoutsByDate().put(LocalDate.now().minusDays(23), 2);
        mockStats.getWorkoutsByDate().put(LocalDate.now().minusDays(24), 1);
        
        return mockStats;
    }
}
