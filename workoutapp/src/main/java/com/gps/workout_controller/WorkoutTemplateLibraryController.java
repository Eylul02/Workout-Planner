package com.gps.workout_controller;

import com.gps.workout_data.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controller for managing Workout Template Library operations
 * Intermediates between the view and the data model
 */
public class WorkoutTemplateLibraryController {
    
    private final WorkoutTemplateLibrary templateLibrary;
    private final ExerciseLibraryController exerciseLibraryController;
    
    public WorkoutTemplateLibraryController(ExerciseLibraryController exerciseLibraryController) {
        this.templateLibrary = new WorkoutTemplateLibrary();
        this.exerciseLibraryController = exerciseLibraryController;
    }
    
    public WorkoutTemplateLibraryController(String customFilePath, ExerciseLibraryController exerciseLibraryController) {
        this.templateLibrary = new WorkoutTemplateLibrary(customFilePath);
        this.exerciseLibraryController = exerciseLibraryController;
    }
    
    /**
     * Get all templates from the library
     */
    public List<WorkoutTemplate> getAllTemplates() {
        return templateLibrary.getAllTemplates();
    }
    
    /**
     * Get total count of templates
     */
    public int getTemplateCount() {
        return templateLibrary.getTemplateCount();
    }
    
    /**
     * Get a specific template by name (which is the unique ID)
     */
    public WorkoutTemplate getTemplateByName(String name) {
        return templateLibrary.getTemplateByName(name);
    }
    
    /**
     * Search templates by name or description
     */
    public List<WorkoutTemplate> searchTemplates(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return getAllTemplates();
        }
        return templateLibrary.searchTemplates(searchTerm);
    }
    
    /**
     * Get templates within a duration range
     */
    public List<WorkoutTemplate> getTemplatesByDuration(int minMinutes, int maxMinutes) {
        return templateLibrary.getTemplatesByDuration(minMinutes, maxMinutes);
    }
    
    /**
     * Get templates that use a specific exercise
     */
    public List<WorkoutTemplate> getTemplatesWithExercise(String exerciseId) {
        return templateLibrary.getTemplatesWithExercise(exerciseId);
    }
    
    /**
     * Get templates that use a specific exercise by name
     */
    public List<WorkoutTemplate> getTemplatesWithExerciseName(String exerciseName) {
        Exercise exercise = exerciseLibraryController.getExerciseByName(exerciseName);
        if (exercise == null) {
            return List.of();
        }
        return templateLibrary.getTemplatesWithExercise(exercise.getId());
    }
    
    /**
     * Add a new template to the library
     */
    public void addTemplate(String name,
                           String description,
                           List<WorkoutExercise> exercises,
                           int estimatedDurationMinutes,
                           String notes) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Template name cannot be null or empty");
        }
        
        // Check if template with same name already exists
        if (templateExists(name)) {
            throw new IllegalArgumentException("Template with name '" + name + "' already exists");
        }
        
        // Create new WorkoutTemplate instance
        WorkoutTemplate template = new WorkoutTemplate(name);
        template.setDescription(description);
        template.setEstimatedDurationMinutes(estimatedDurationMinutes);
        template.setNotes(notes);
        
        // Add exercises
        if (exercises != null) {
            for (WorkoutExercise exercise : exercises) {
                template.addExercise(exercise);
            }
        }
        
        templateLibrary.addTemplate(template);
    }
    
    /**
     * Add a template directly (when already constructed)
     */
    public void addTemplate(WorkoutTemplate template) {
        if (template == null) {
            throw new IllegalArgumentException("Template cannot be null");
        }
        if (templateExists(template.getName())) {
            throw new IllegalArgumentException("Template with name '" + template.getName() + "' already exists");
        }
        templateLibrary.addTemplate(template);
    }
    
    /**
     * Remove a template from the library
     */
    public boolean removeTemplate(String templateName) {
        if (templateName == null || templateName.trim().isEmpty()) {
            throw new IllegalArgumentException("Template name cannot be null or empty");
        }
        return templateLibrary.removeTemplate(templateName);
    }
    
    /**
     * Check if a template exists by name
     */
    public boolean templateExists(String name) {
        return getTemplateByName(name) != null;
    }
    
    /**
     * Create a workout from a template for a specific date
     */
    public Workout instantiateTemplate(String templateName, LocalDate scheduledDate) {
        WorkoutTemplate template = getTemplateByName(templateName);
        if (template == null) {
            throw new IllegalArgumentException("Template '" + templateName + "' not found");
        }
        return template.instantiate(scheduledDate);
    }
    
    /**
     * Create a template from an existing workout
     */
    public WorkoutTemplate createTemplateFromWorkout(Workout workout, String templateName) {
        if (workout == null) {
            throw new IllegalArgumentException("Workout cannot be null");
        }
        if (templateName == null || templateName.trim().isEmpty()) {
            throw new IllegalArgumentException("Template name cannot be null or empty");
        }
        if (templateExists(templateName)) {
            throw new IllegalArgumentException("Template with name '" + templateName + "' already exists");
        }
        
        WorkoutTemplate template = WorkoutTemplate.fromWorkout(workout);
        // Override the name with the provided one
        template.setName(templateName);
        
        templateLibrary.addTemplate(template);
        return template;
    }
    
    /**
     * Update an existing template
     */
    public void updateTemplate(String originalName, WorkoutTemplate updatedTemplate) {
        if (originalName == null || originalName.trim().isEmpty()) {
            throw new IllegalArgumentException("Original template name cannot be null or empty");
        }
        if (updatedTemplate == null) {
            throw new IllegalArgumentException("Updated template cannot be null");
        }
        
        // If name changed, check new name doesn't conflict
        if (!originalName.equals(updatedTemplate.getName()) && 
            templateExists(updatedTemplate.getName())) {
            throw new IllegalArgumentException("Template with name '" + updatedTemplate.getName() + "' already exists");
        }
        
        // Remove old template and add updated one
        templateLibrary.removeTemplate(originalName);
        templateLibrary.addTemplate(updatedTemplate);
    }
    
    /**
     * Save the current state to file
     */
    public void save() {
        templateLibrary.saveToFile();
    }
    
    /**
     * Reload templates from file
     */
    public void reload() {
        templateLibrary.loadFromFile();
    }
    
    /**
     * Get statistics about the template library
     */
    public WorkoutTemplateStats getStats() {
        List<WorkoutTemplate> templates = getAllTemplates();
        
        int totalTemplates = templates.size();
        
        // Average duration
        double avgDuration = templates.stream()
            .mapToInt(WorkoutTemplate::getEstimatedDurationMinutes)
            .average()
            .orElse(0.0);
        
        // Average exercises per template
        double avgExercises = templates.stream()
            .mapToInt(t -> t.getExercises().size())
            .average()
            .orElse(0.0);
        
        // Most used exercise
        Exercise mostUsedExercise = null;
        long maxCount = 0;
        
        // Count exercise usage across all templates
        Map<String, Long> exerciseUsage = templates.stream()
            .flatMap(t -> t.getExercises().stream())
            .collect(Collectors.groupingBy(WorkoutExercise::getExerciseId, Collectors.counting()));
        
        for (Map.Entry<String, Long> entry : exerciseUsage.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                mostUsedExercise = exerciseLibraryController.getExerciseById(entry.getKey());
            }
        }
        
        // Duration distribution
        long shortTemplates = templates.stream()
            .filter(t -> t.getEstimatedDurationMinutes() < 30)
            .count();
        long mediumTemplates = templates.stream()
            .filter(t -> t.getEstimatedDurationMinutes() >= 30 && t.getEstimatedDurationMinutes() < 60)
            .count();
        long longTemplates = templates.stream()
            .filter(t -> t.getEstimatedDurationMinutes() >= 60)
            .count();
        
        return new WorkoutTemplateStats(
            totalTemplates,
            avgDuration,
            avgExercises,
            mostUsedExercise,
            shortTemplates,
            mediumTemplates,
            longTemplates
        );
    }
    
    /**
     * Inner class for template library statistics
     */
    public static class WorkoutTemplateStats {
        private final int totalTemplates;
        private final double averageDuration;
        private final double averageExercisesPerTemplate;
        private final Exercise mostUsedExercise;
        private final long shortTemplates;
        private final long mediumTemplates;
        private final long longTemplates;
        
        public WorkoutTemplateStats(int total, double avgDuration, double avgExercises,
                                   Exercise mostUsed, long shortCount, long mediumCount, long longCount) {
            this.totalTemplates = total;
            this.averageDuration = avgDuration;
            this.averageExercisesPerTemplate = avgExercises;
            this.mostUsedExercise = mostUsed;
            this.shortTemplates = shortCount;
            this.mediumTemplates = mediumCount;
            this.longTemplates = longCount;
        }
        
        public int getTotalTemplates() { return totalTemplates; }
        public double getAverageDuration() { return averageDuration; }
        public double getAverageExercisesPerTemplate() { return averageExercisesPerTemplate; }
        public Exercise getMostUsedExercise() { return mostUsedExercise; }
        public long getShortTemplates() { return shortTemplates; }
        public long getMediumTemplates() { return mediumTemplates; }
        public long getLongTemplates() { return longTemplates; }
        
        @Override
        public String toString() {
            return String.format(
                "Template Library Stats:\n" +
                "  Total Templates: %d\n" +
                "  Average Duration: %.1f minutes\n" +
                "  Average Exercises: %.1f\n" +
                "  Most Used Exercise: %s\n" +
                "  Duration Distribution:\n" +
                "    Short (<30min): %d\n" +
                "    Medium (30-60min): %d\n" +
                "    Long (60+min): %d",
                totalTemplates, averageDuration, averageExercisesPerTemplate,
                mostUsedExercise != null ? mostUsedExercise.getName() : "N/A",
                shortTemplates, mediumTemplates, longTemplates
            );
        }
    }
}
