package com.gps.workout_data;
import java.time.LocalDate;
import java.util.*;
import java.io.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

public class User {
    // All user data fields live inside the inner UserData class
    private UserData data;

    @JsonIgnore
    private String filePath; // not part of serialized data

    /**
     * Constructor that loads an existing user from a JSON file.
    */
    public User(String filePath) throws IOException {
        this.filePath = filePath;
        loadFromFile();
        if (this.data == null) {
            throw new IOException("Invalid or empty JSON file: " + filePath);
        }
    }

    /**
     * Constructor that creates a new user with all required fields.
    */
    public User(String id, String username, LocalDate dateOfBirth, double weight, double height, List<String> fitnessGoals) {
        this.data = new UserData();
        this.data.id = id;
        this.data.username = username;
        this.data.dateOfBirth = dateOfBirth;
        this.data.weight = weight;
        this.data.height = height;
        this.data.fitnessGoals = fitnessGoals != null ? new ArrayList<>(fitnessGoals) : new ArrayList<>();
        this.filePath = id + ".json";
    }

    //  Direct accessors that provide read-only access to most fields 
    public String getId() { return data.id; }
    public String getUsername() { return data.username; }
    public LocalDate getDateOfBirth() { return data.dateOfBirth; }
    public double getWeight() { return data.weight; }
    public double getHeight() { return data.height; }
    public List<String> getFitnessGoals() {
        if (data.fitnessGoals == null) data.fitnessGoals = new ArrayList<>();
        return Collections.unmodifiableList(data.fitnessGoals);
    }

    //  Mutable fields: weight and fitnessGoals 
    public void updateWeight(double newWeight) {
        this.data.weight = newWeight;
    }

    public void addFitnessGoal(String goal) {
        if (goal == null || goal.isBlank()) return;
        if (this.data.fitnessGoals == null) this.data.fitnessGoals = new ArrayList<>();
        this.data.fitnessGoals.add(goal);
    }

    public void removeFitnessGoal(String goal) {
        if (goal == null || this.data.fitnessGoals == null) return;
        this.data.fitnessGoals.remove(goal);
    }

    public void clearFitnessGoals() {
        if (this.data.fitnessGoals != null) this.data.fitnessGoals.clear();
    }

    // expose the whole data object if needed (read-only)
    public UserData getUserData() { return data; }

    // allow callers to get file path (ignored for JSON)
    public String getFilePath() { return filePath; }

    // Data persistence: save/load only the inner UserData to/from JSON
    public void saveToFile() {
        if (filePath == null || filePath.isEmpty()) {
            String id = data.id;
            if (id == null || id.isEmpty()) {
                throw new IllegalStateException("Cannot determine file path: user id is null and filePath not set");
            }
            filePath = id + ".json";
        }

        File file = new File(filePath);
        try {
            JacksonSingleton.INSTANCE.writeValue(file, this.data);
        } catch (Exception e) {
            System.err.println("Error saving user data to file: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void loadFromFile() throws IOException {
        if (filePath == null || filePath.isEmpty()) {
            throw new IOException("File path not specified for loading user data.");
        }

        File file = new File(filePath);
        if (!file.exists()) {
            throw new FileNotFoundException("User file not found: " + filePath);
        }

        try {
            UserData loaded = JacksonSingleton.INSTANCE.readValue(file, UserData.class);
            if (loaded == null) {
                throw new IOException("User file content is invalid: " + filePath);
            }
            this.data = loaded;
        } catch (Exception e) {
            throw new IOException("Error loading user data from file: " + e.getMessage(), e);
        }
    }

    //  Inner class that holds all serializable fields 
    public static class UserData {
        private String id;
        private String username;
        private LocalDate dateOfBirth;
        private double weight;
        private double height;
        private List<String> fitnessGoals;

        // Required for Jackson
        public UserData() {}

        public String getId() { return id; }
        public String getUsername() { return username; }
        public LocalDate getDateOfBirth() { return dateOfBirth; }
        public double getWeight() { return weight; }
        public double getHeight() { return height; }
        public List<String> getFitnessGoals() { return fitnessGoals; }
    }
}

