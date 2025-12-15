package com.gps.workout_data;

import java.time.LocalDate;
import java.util.*;
import java.io.*;
import com.fasterxml.jackson.core.type.TypeReference;



public class WorkoutCalendar {
    private Map<LocalDate, List<Workout>> workoutsByDate;
    private String filePath;
    private String userId;

    public WorkoutCalendar(String userId) {
        this.userId = userId;
        this.workoutsByDate = new HashMap<>();
        this.filePath = "workouts_" + userId + ".json";
        loadFromFile();
    }

    public WorkoutCalendar(String userId, String customFilePath) {
        this.userId = userId;
        this.workoutsByDate = new HashMap<>();
        this.filePath = customFilePath;
        loadFromFile();
    }

    // New private helper for update
    private void updateWorkoutIndex(Workout workout) {
        LocalDate oldDate = null;
        for (Map.Entry<LocalDate, List<Workout>> entry : workoutsByDate.entrySet()) {
            // Remove the old instance from the date map, if it exists, and re-add the updated one.
            if (entry.getValue().removeIf(w -> w.getId().equals(workout.getId()))) {
                oldDate = entry.getKey();
                break;
            }
        }





        // Add the updated workout to its scheduled date list
        workoutsByDate.computeIfAbsent(workout.getScheduledDate(),
                k -> new ArrayList<>()).add(workout);
    }

    public void addWorkout(Workout workout) {
        workoutsByDate.computeIfAbsent(workout.getScheduledDate(),
                k -> new ArrayList<>()).add(workout);
        saveToFile();
    }

    // AC 4: New method to update existing workout
    public void updateWorkout(Workout workout) {
        updateWorkoutIndex(workout);
        workout.markAsModified(); // AC 7: Update timestamp
        saveToFile();
    }

    // AC 5: New method to delete a workout
    public void deleteWorkout(Workout workout) {
        LocalDate date = workout.getScheduledDate();
        if (workoutsByDate.containsKey(date)) {
            workoutsByDate.get(date).removeIf(w -> w.getId().equals(workout.getId()));

            // Cleanup: remove date entry if list is empty
            if (workoutsByDate.get(date).isEmpty()) {
                workoutsByDate.remove(date);
            }
            saveToFile();
        }
    }

    public List<Workout> getWorkoutsForDate(LocalDate date) {
        return workoutsByDate.getOrDefault(date, new ArrayList<>());
    }

    public List<Workout> getWorkoutsInRange(LocalDate start, LocalDate end) {
        List<Workout> result = new ArrayList<>();
        LocalDate current = start;
        while (!current.isAfter(end)) {
            result.addAll(getWorkoutsForDate(current));
            current = current.plusDays(1);
        }
        return result;
    }

    public List<Workout> getAllWorkouts() {
        List<Workout> allWorkouts = new ArrayList<>();
        for (List<Workout> workouts : workoutsByDate.values()) {
            allWorkouts.addAll(workouts);
        }
        return allWorkouts;
    }

    public List<Workout> getCompletedWorkouts() {
        return getAllWorkouts().stream()
                .filter(Workout::isCompleted)
                .collect(java.util.stream.Collectors.toList());
    }

    public List<Workout> getScheduledWorkouts() {
        return getAllWorkouts().stream()
                .filter(w -> w.getStatus() == WorkoutStatus.SCHEDULED)
                .collect(java.util.stream.Collectors.toList());
    }

    public List<Workout> getCancelledWorkouts() {
        return getAllWorkouts().stream()
                .filter(w -> w.getStatus() == WorkoutStatus.CANCELLED)
                .collect(java.util.stream.Collectors.toList());
    }

    public boolean hasWorkoutOnDate(LocalDate date) {
        return workoutsByDate.containsKey(date) &&
                !workoutsByDate.get(date).isEmpty();
    }

    public void clear() {
        workoutsByDate.clear();
        saveToFile();
    }

    public void saveToFile() {
        File file = new File(filePath);
        try {
            JacksonSingleton.INSTANCE.writeValue(file, workoutsByDate);
        } catch (Exception e) {
            System.err.println("Error saving workout calendar to file: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void loadFromFile()
    {
        File file = new File(filePath);
        if (!file.exists()) {
            return;
        }

        try {
            workoutsByDate = JacksonSingleton.INSTANCE.readValue(file,
                    new TypeReference<Map<LocalDate, List<Workout>>>() {});
        } catch (Exception e) {
            System.err.println("Error loading workout calendar from file: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Getters
    public String getUserId() { return userId; }
    public Map<LocalDate, List<Workout>> getWorkoutsByDate() { return workoutsByDate; }
    public String getFilePath() { return filePath; }
}