package com.gps.workout_data;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.*;
import java.io.*;
import java.util.stream.Collectors;

/**
 * Library for managing user fitness goals with persistence
 */
public class GoalLibrary {
    private HashMap<String, FitnessGoal> goals;
    private String filePath;
    
    public GoalLibrary() {
        this.goals = new HashMap<>();
        this.filePath = "goals_user.json";
        loadFromFile();
    }
    
    public GoalLibrary(String userId) {
        this.goals = new HashMap<>();
        this.filePath = "goals_" + userId + ".json";
        loadFromFile();
    }
    
    /**
     * Add a goal to the library
     */
    public void addGoal(FitnessGoal goal) {
        if (goal == null) {
            throw new IllegalArgumentException("Goal cannot be null");
        }
        goals.put(goal.getId(), goal);
        saveToFile();
    }
    
    /**
     * Remove a goal from the library
     */
    public boolean removeGoal(String goalId) {
        boolean removed = (goals.remove(goalId) != null);
        if (removed) {
            saveToFile();
        }
        return removed;
    }
    
    /**
     * Get a goal by ID
     */
    public FitnessGoal getGoalById(String id) {
        return goals.get(id);
    }
    
    /**
     * Get all goals
     */
    public List<FitnessGoal> getAllGoals() {
        return new ArrayList<>(goals.values());
    }
    
    /**
     * Get active (incomplete) goals
     */
    public List<FitnessGoal> getActiveGoals() {
        return goals.values()
                .stream()
                .filter(g -> !g.isCompleted())
                .collect(Collectors.toList());
    }
    
    /**
     * Get completed goals
     */
    public List<FitnessGoal> getCompletedGoals() {
        return goals.values()
                .stream()
                .filter(FitnessGoal::isCompleted)
                .collect(Collectors.toList());
    }
    
    /**
     * Get goals by timeframe
     */
    public List<FitnessGoal> getGoalsByTimeframe(GoalTimeframe timeframe) {
        return goals.values()
                .stream()
                .filter(g -> g.getTimeframe() == timeframe)
                .collect(Collectors.toList());
    }
    
    /**
     * Get goals by type
     */
    public List<FitnessGoal> getGoalsByType(GoalType type) {
        return goals.values()
                .stream()
                .filter(g -> g.getGoalType() == type)
                .collect(Collectors.toList());
    }
    
    /**
     * Search goals by title
     */
    public List<FitnessGoal> searchGoals(String searchTerm) {
        String lowerSearch = searchTerm.toLowerCase();
        return goals.values()
                .stream()
                .filter(g -> g.getTitle().toLowerCase().contains(lowerSearch) ||
                           (g.getDescription() != null && 
                            g.getDescription().toLowerCase().contains(lowerSearch)))
                .collect(Collectors.toList());
    }
    
    /**
     * Get overdue goals
     */
    public List<FitnessGoal> getOverdueGoals() {
        return goals.values()
                .stream()
                .filter(FitnessGoal::isOverdue)
                .collect(Collectors.toList());
    }
    
    /**
     * Update goal progress
     */
    public void updateGoalProgress(String goalId, double newProgress) {
        FitnessGoal goal = goals.get(goalId);
        if (goal != null) {
            goal.updateProgress(newProgress);
            saveToFile();
        }
    }
    
    /**
     * Get total count of goals
     */
    public int getGoalCount() {
        return goals.size();
    }
    
    /**
     * Save to file
     */
    public void saveToFile() {
        File file = new File(filePath);
        try {
            JacksonSingleton.INSTANCE.writeValue(file, goals.values());
        } catch (Exception e) {
            System.err.println("Error saving goals to file: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Load from file
     */
    public void loadFromFile() {
        File file = new File(filePath);
        if (!file.exists()) {
            return;
        }
        
        try {
            JsonNode root = JacksonSingleton.INSTANCE.readTree(file);
            
            if (root.isArray()) {
                for (JsonNode node : root) {
                    String json = node.toString();
                    FitnessGoal goal = JacksonSingleton.INSTANCE.readValue(json, FitnessGoal.class);
                    goals.put(goal.getId(), goal);
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading goals from file: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Get file path
     */
    public String getFilePath() {
        return filePath;
    }
}
