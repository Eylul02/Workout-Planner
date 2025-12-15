package com.gps.workout_data;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.*;
import java.io.*;


public class ExerciseLibrary {
    private HashMap<String, Exercise> exercises;
    private String filePath;
    
    public ExerciseLibrary() {
        this.exercises = new HashMap<>();
        this.filePath = "exercise_library.json";
        loadFromFile();
    }

    public ExerciseLibrary(String userId) {
        this.exercises = new HashMap<>();
        // Generates a unique file for this user: exercises_user123.json
        this.filePath = "exercises_" + userId + ".json";
        loadFromFile();
    }
    
    public void addExercise(Exercise exercise) {
        if (exercise == null) {
            throw new IllegalArgumentException("Exercise cannot be null");
        }
        exercises.put(exercise.getId(), exercise);
        saveToFile();
    }
    
    public boolean removeExercise(String exerciseId) {
        boolean removed = (exercises.remove(exerciseId) != null);
        if (removed) {
            saveToFile();
        }
        return removed;
    }
    
    public Exercise getExerciseById(String id) {
        return exercises.get(id);
    }

    public Exercise getExerciseByName(String name) {
        return exercises.values()
                .stream()
                .filter(e -> e.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public List<Exercise> getExercisesByCategory(ExerciseCategory category) {
        return exercises.values()
		        .stream()
                .filter(e -> e.getCategory() == category)
                .collect(java.util.stream.Collectors.toList());
    }
    
    public List<Exercise> getExercisesByMuscleGroup(MuscleGroup muscleGroup) {
        return exercises.values()
		        .stream()
                .filter(e -> e.getTargetMuscles().contains(muscleGroup))
                .collect(java.util.stream.Collectors.toList());
    }
    
    public List<Exercise> searchExercises(String searchTerm) {
        String lowerSearch = searchTerm.toLowerCase();
        return exercises.values()
		        .stream()
                .filter(e -> e.getName().toLowerCase().contains(lowerSearch) ||
                           e.getDescription().toLowerCase().contains(lowerSearch))
                .collect(java.util.stream.Collectors.toList());
    }
    
    public List<Exercise> getAllExercises() {
        return new ArrayList<>(exercises.values());
    }
    
    public int getExerciseCount() {
        return exercises.size();
    }
    
    public void saveToFile() {
        File file = new File(filePath);
        try {
            JacksonSingleton.INSTANCE.writeValue(file, exercises.values());
        } catch (Exception e) {
            System.err.println("Error saving exercise library to file: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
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
                    String json = node.toString();      // individual JSON string
                    Exercise exercise = JacksonSingleton.INSTANCE.readValue(json, Exercise.class);  // deserialize
                    this.addExercise(exercise);     // add exercise to map
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading exercise library from file: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public String getFilePath() {
        return filePath;
    }
}
