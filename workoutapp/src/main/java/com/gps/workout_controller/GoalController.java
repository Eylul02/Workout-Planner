package com.gps.workout_controller;

import com.gps.workout_data.*;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller for managing fitness goals with automatic progress tracking
 * Integrates with UserStatistics to automatically update goal progress
 */
public class GoalController {
    
    private final GoalLibrary goalLibrary;
    private final UserStatisticsController statisticsController;
    private final WorkoutCalendarController calendarController;
    private final ExerciseLibraryController exerciseLibraryController;
    
    public GoalController(GoalLibrary goalLibrary, 
                         UserStatisticsController statisticsController,
                         WorkoutCalendarController calendarController,
                         ExerciseLibraryController exerciseLibraryController) {
        this.goalLibrary = goalLibrary;
        this.statisticsController = statisticsController;
        this.calendarController = calendarController;
        this.exerciseLibraryController = exerciseLibraryController;
        
        // ADDED: Update all goals at startup
        updateAllGoalsProgress();
    }
    
    /**
     * Create a new fitness goal
     */
    public FitnessGoal createGoal(String title, String description, GoalType goalType,
                                 double targetValue, GoalTimeframe timeframe, 
                                 LocalDate targetDate, ExerciseCategory specificCategory) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Goal title cannot be null or empty");
        }
        if (targetValue <= 0) {
            throw new IllegalArgumentException("Target value must be positive");
        }
        if (targetDate == null) {
            throw new IllegalArgumentException("Target date cannot be null");
        }
        
        FitnessGoal goal = new FitnessGoal(title, goalType, targetValue, timeframe, targetDate);
        goal.setDescription(description);
        
        if (goalType == GoalType.CATEGORY_WORKOUTS && specificCategory != null) {
            goal.setSpecificCategory(specificCategory);
        }
        
        goalLibrary.addGoal(goal);
        
        // Calculate initial progress
        updateGoalProgress(goal.getId());
        
        return goal;
    }
    
    /**
     * Update an existing goal
     */
    public void updateGoal(String goalId, String title, String description, 
                          double targetValue, LocalDate targetDate) {
        FitnessGoal goal = goalLibrary.getGoalById(goalId);
        if (goal == null) {
            throw new IllegalArgumentException("Goal not found: " + goalId);
        }
        
        if (title != null && !title.trim().isEmpty()) {
            goal.setTitle(title);
        }
        if (description != null) {
            goal.setDescription(description);
        }
        if (targetValue > 0) {
            goal.setTargetValue(targetValue);
        }
        if (targetDate != null) {
            goal.setTargetDate(targetDate);
        }
        
        goalLibrary.saveToFile();
        updateGoalProgress(goalId);
    }
    
    /**
     * Delete a goal
     */
    public boolean deleteGoal(String goalId) {
        return goalLibrary.removeGoal(goalId);
    }
    
    /**
     * Mark goal as complete manually
     */
    public void markGoalComplete(String goalId) {
        FitnessGoal goal = goalLibrary.getGoalById(goalId);
        if (goal != null) {
            goal.markAsComplete();
            goalLibrary.saveToFile();
        }
    }
    
    /**
     * Get all goals
     */
    public List<FitnessGoal> getAllGoals() {
        return goalLibrary.getAllGoals();
    }
    
    /**
     * Get active goals
     */
    public List<FitnessGoal> getActiveGoals() {
        return goalLibrary.getActiveGoals();
    }
    
    /**
     * Get completed goals
     */
    public List<FitnessGoal> getCompletedGoals() {
        return goalLibrary.getCompletedGoals();
    }
    
    /**
     * Get goals by timeframe
     */
    public List<FitnessGoal> getGoalsByTimeframe(GoalTimeframe timeframe) {
        return goalLibrary.getGoalsByTimeframe(timeframe);
    }
    
    /**
     * Search goals
     */
    public List<FitnessGoal> searchGoals(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return getAllGoals();
        }
        return goalLibrary.searchGoals(searchTerm);
    }
    
    /**
     * Get a specific goal by ID
     */
    public FitnessGoal getGoalById(String goalId) {
        return goalLibrary.getGoalById(goalId);
    }
    
    /**
     * Update progress for a specific goal based on current statistics
     * This is called automatically after workouts are completed
     */
    public void updateGoalProgress(String goalId) {
        FitnessGoal goal = goalLibrary.getGoalById(goalId);
        if (goal == null || goal.isCompleted()) {
            return;
        }
        
        double newProgress = calculateProgress(goal);
        goal.updateProgress(newProgress);
        goalLibrary.saveToFile();
    }
    
    /**
     * Update progress for all active goals
     * Call this after any workout is completed
     */
    public void updateAllGoalsProgress() {
        for (FitnessGoal goal : goalLibrary.getActiveGoals()) {
            updateGoalProgress(goal.getId());
        }
    }
    
    /**
     * Calculate current progress for a goal based on its type
     */
    private double calculateProgress(FitnessGoal goal) {
        switch (goal.getGoalType()) {
            case WORKOUT_COUNT:
                return statisticsController.getTotalWorkoutsCompleted();
                
            case TOTAL_WEIGHT:
                return statisticsController.getTotalWeightLifted();
                
            case TOTAL_DURATION:
                return statisticsController.getTotalMinutesExercised();
                
            case CATEGORY_WORKOUTS:
                if (goal.getSpecificCategory() != null) {
                    return statisticsController.getWorkoutsByCategory()
                        .getOrDefault(goal.getSpecificCategory(), 0);
                }
                return 0;
                
            case WORKOUT_STREAK:
                // Calculate current streak
                return calculateCurrentStreak();
                
            case TOTAL_DISTANCE:
                // This would require additional tracking in statistics
                // For now, return 0
                return 0;
                
            default:
                return 0;
        }
    }
    
    /**
     * Calculate current workout streak
     */
    private int calculateCurrentStreak() {
        // Get workouts sorted by date
        List<Workout> completedWorkouts = calendarController.getCompletedWorkouts();
        
        if (completedWorkouts.isEmpty()) {
            return 0;
        }
        
        // Sort by date descending
        completedWorkouts.sort((w1, w2) -> w2.getScheduledDate().compareTo(w1.getScheduledDate()));
        
        int streak = 0;
        LocalDate expectedDate = LocalDate.now();
        
        for (Workout workout : completedWorkouts) {
            LocalDate workoutDate = workout.getScheduledDate();
            
            // If workout is on expected date or yesterday
            if (workoutDate.equals(expectedDate) || workoutDate.equals(expectedDate.minusDays(1))) {
                streak++;
                expectedDate = workoutDate.minusDays(1);
            } else {
                break;
            }
        }
        
        return streak;
    }
    
    /**
     * Get all available goal types
     */
    public GoalType[] getAllGoalTypes() {
        return GoalType.values();
    }
    
    /**
     * Get all available timeframes
     */
    public GoalTimeframe[] getAllTimeframes() {
        return GoalTimeframe.values();
    }
    
    /**
     * Get all exercise categories (for category-specific goals)
     */
    public ExerciseCategory[] getAllCategories() {
        return ExerciseCategory.values();
    }
    
    /**
     * Get overdue goals
     */
    public List<FitnessGoal> getOverdueGoals() {
        return goalLibrary.getOverdueGoals();
    }
    
    /**
     * Save current state
     */
    public void save() {
        goalLibrary.saveToFile();
    }
}
