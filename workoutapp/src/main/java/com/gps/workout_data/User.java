package com.gps.workout_data;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set; // Required for Set
import java.util.HashSet; // Required for HashSet
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class User {

    private String id;
    private String username;
    private String password; // Field for authentication
    private LocalDate dateOfBirth;
    private double weight;
    private double height;
    private List<String> fitnessGoals;

    // --- US10 ADDITIONS ---
    private boolean notificationsEnabled; // Criteria 1 & 5
    private int notificationReminderMinutes; // Criteria 2 & 6
    private boolean notificationSoundEnabled; // Criteria 5 & 6
    private boolean vibrationEnabled;         // Criteria 5 & 6
    // ----------------------

    // --- NEW PREFERENCES ---
    private String theme;           // Ex: "Light", "Dark"
    private String measurementUnit; // Ex: "Metric", "Imperial"
    // -----------------------

    // AC 6: Field to store IDs of favorite exercises for persistence
    private Set<String> favoriteExerciseIds = new HashSet<>();

    /**
     * Empty constructor required for Jackson (JSON library)
     */
    public User() {
        this.fitnessGoals = new ArrayList<>();
        // Set default values for new fields
        this.notificationsEnabled = true;
        this.notificationReminderMinutes = 30;
        this.notificationSoundEnabled = true;
        this.vibrationEnabled = true;

        // Default Preferences
        this.theme = "Light";
        this.measurementUnit = "Metric";
    }

    /**
     * Full constructor to create new users
     */
    public User(String id, String username, String password, LocalDate dateOfBirth, double weight, double height, List<String> fitnessGoals) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.dateOfBirth = dateOfBirth;
        this.weight = weight;
        this.height = height;
        this.fitnessGoals = fitnessGoals != null ? new ArrayList<>(fitnessGoals) : new ArrayList<>();

        // Initialize new fields
        this.notificationsEnabled = true;
        this.notificationReminderMinutes = 30;
        this.notificationSoundEnabled = true;
        this.vibrationEnabled = true;

        // Default Preferences
        this.theme = "Light";
        this.measurementUnit = "Metric";
    }

    // --- Getters and Setters ---

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }

    public double getHeight() { return height; }
    public void setHeight(double height) { this.height = height; }

    public List<String> getFitnessGoals() {
        if (fitnessGoals == null) fitnessGoals = new ArrayList<>();
        return fitnessGoals;
    }
    public void setFitnessGoals(List<String> fitnessGoals) {
        this.fitnessGoals = fitnessGoals;
    }

    // AC 6: Getter and Setter for favoriteExerciseIds (used by Jackson)
    public Set<String> getFavoriteExerciseIds() {
        return favoriteExerciseIds;
    }

    public void setFavoriteExerciseIds(Set<String> favoriteExerciseIds) {
        this.favoriteExerciseIds = favoriteExerciseIds;
    }

    // --- US10 ADDITIONS Getters/Setters ---
    public boolean isNotificationsEnabled() { return notificationsEnabled; }
    public void setNotificationsEnabled(boolean notificationsEnabled) { this.notificationsEnabled = notificationsEnabled; }

    public int getNotificationReminderMinutes() { return notificationReminderMinutes; }
    public void setNotificationReminderMinutes(int notificationReminderMinutes) {
        this.notificationReminderMinutes = notificationReminderMinutes;
    }

    public boolean isNotificationSoundEnabled() { return notificationSoundEnabled; }
    public void setNotificationSoundEnabled(boolean notificationSoundEnabled) { this.notificationSoundEnabled = notificationSoundEnabled; }

    public boolean isVibrationEnabled() { return vibrationEnabled; }
    public void setVibrationEnabled(boolean vibrationEnabled) { this.vibrationEnabled = vibrationEnabled; }
    // ----------------------------------------

    // --- NEW PREFERENCES GETTERS/SETTERS ---
    public String getTheme() {
        return theme == null ? "Light" : theme;
    }

    public void setTheme(String theme) {
        this.theme = theme;
    }

    public String getMeasurementUnit() {
        return measurementUnit == null ? "Metric" : measurementUnit;
    }

    public void setMeasurementUnit(String measurementUnit) {
        this.measurementUnit = measurementUnit;
    }
    // ---------------------------------------

    // --- Utility Methods ---

    public boolean verifyPassword(String inputPassword) {
        if (this.password == null) return false;
        return this.password.equals(inputPassword);
    }

    public void updateWeight(double newWeight) {
        this.weight = newWeight;
    }

    public void addFitnessGoal(String goal) {
        if (goal != null && !goal.isBlank()) {
            getFitnessGoals().add(goal);
        }
    }

    public void removeFitnessGoal(String goal) {
        getFitnessGoals().remove(goal);
    }

    // AC 1, 2, 7: Utility methods to manage favorites
    /**
     * AC 2, 6: Checks if an exercise is marked as favorite.
     * @param exerciseId The ID of the exercise.
     * @return true if it is a favorite, false otherwise.
     */
    @JsonIgnore
    public boolean isFavoriteExercise(String exerciseId) {
        return this.favoriteExerciseIds.contains(exerciseId);
    }

    /**
     * AC 1, 6: Marks an exercise as favorite.
     * @param exerciseId The ID of the exercise.
     */
    @JsonIgnore
    public void addFavoriteExercise(String exerciseId) {
        this.favoriteExerciseIds.add(exerciseId);
    }

    /**
     * AC 2, 6: Unmarks an exercise as favorite.
     * @param exerciseId The ID of the exercise.
     */
    @JsonIgnore
    public void removeFavoriteExercise(String exerciseId) {
        this.favoriteExerciseIds.remove(exerciseId);
    }

    @Override
    public String toString() {
        return "User{" +
                "username='" + username + '\'' +
                ", id='" + id + '\'' +
                '}';
    }
}