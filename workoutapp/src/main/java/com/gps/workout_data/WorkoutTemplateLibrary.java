package com.gps.workout_data;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.*;
import java.io.*;

/**
 * Library for managing reusable workout templates.
 * Similar to ExerciseLibrary but for complete workout structures.
 * Templates are indexed by name (which serves as unique ID).
 */
public class WorkoutTemplateLibrary {
    private HashMap<String, WorkoutTemplate> templates;
    private String filePath;
    
    public WorkoutTemplateLibrary() {
        this.templates = new HashMap<>();
        this.filePath = "workout_template_library.json";
        loadFromFile();
    }
    
    public WorkoutTemplateLibrary(String customFilePath) {
        this.templates = new HashMap<>();
        this.filePath = customFilePath;
        loadFromFile();
    }
    
    /**
     * Add a template to the library
     */
    public void addTemplate(WorkoutTemplate template) {
        if (template == null) {
            throw new IllegalArgumentException("WorkoutTemplate cannot be null");
        }
        if (template.getName() == null || template.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("WorkoutTemplate name cannot be null or empty");
        }
        templates.put(template.getName(), template);
        saveToFile();
    }
    
    /**
     * Add multiple templates without saving after each one
     */
    public void addTemplates(List<WorkoutTemplate> templateList) {
        if (templateList == null) {
            throw new IllegalArgumentException("Template list cannot be null");
        }
        for (WorkoutTemplate template : templateList) {
            if (template != null && template.getName() != null && !template.getName().trim().isEmpty()) {
                templates.put(template.getName(), template);
            }
        }
        saveToFile();
    }
    
    /**
     * Remove a template from the library by name
     */
    public boolean removeTemplate(String templateName) {
        boolean removed = (templates.remove(templateName) != null);
        if (removed) {
            saveToFile();
        }
        return removed;
    }
    
    /**
     * Get a template by name (which is the unique ID)
     */
    public WorkoutTemplate getTemplateByName(String name) {
        return templates.get(name);
    }
    
    /**
     * Get templates that use a specific exercise
     */
    public List<WorkoutTemplate> getTemplatesWithExercise(String exerciseId) {
        return templates.values()
                .stream()
                .filter(t -> t.getExercises().stream()
                        .anyMatch(we -> we.getExerciseId().equals(exerciseId)))
                .collect(java.util.stream.Collectors.toList());
    }
    
    /**
     * Search templates by name or description
     */
    public List<WorkoutTemplate> searchTemplates(String searchTerm) {
        String lowerSearch = searchTerm.toLowerCase();
        return templates.values()
                .stream()
                .filter(t -> t.getName().toLowerCase().contains(lowerSearch) ||
                           (t.getDescription() != null && t.getDescription().toLowerCase().contains(lowerSearch)))
                .collect(java.util.stream.Collectors.toList());
    }
    
    /**
     * Get templates within a duration range (in minutes)
     */
    public List<WorkoutTemplate> getTemplatesByDuration(int minMinutes, int maxMinutes) {
        return templates.values()
                .stream()
                .filter(t -> t.getEstimatedDurationMinutes() >= minMinutes && 
                           t.getEstimatedDurationMinutes() <= maxMinutes)
                .collect(java.util.stream.Collectors.toList());
    }
    
    /**
     * Get all templates
     */
    public List<WorkoutTemplate> getAllTemplates() {
        return new ArrayList<>(templates.values());
    }
    
    /**
     * Get template count
     */
    public int getTemplateCount() {
        return templates.size();
    }
    
    /**
     * Save the library to JSON file
     */
    public void saveToFile() {
        File file = new File(filePath);
        try {
            JacksonSingleton.INSTANCE.writeValue(file, templates.values());
        } catch (Exception e) {
            System.err.println("Error saving workout template library to file: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Load the library from JSON file
     */
    public void loadFromFile() {
        File file = new File(filePath);
        if (!file.exists()) {
            return;
        }
        
        try {
            // Parse JSON tree
            JsonNode root = JacksonSingleton.INSTANCE.readTree(file);

            // Iterate over array elements and deserialize one by one
            if (root.isArray()) {
                for (JsonNode node : root) {
                    String json = node.toString();
                    WorkoutTemplate template = JacksonSingleton.INSTANCE.readValue(json, WorkoutTemplate.class);
                    if (template.getName() != null && !template.getName().trim().isEmpty()) {
                        templates.put(template.getName(), template);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading workout template library from file: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Get the file path
     */
    public String getFilePath() {
        return filePath;
    }
}
