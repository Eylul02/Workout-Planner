package com.gps.workout_data;

import java.util.*;
import com.fasterxml.jackson.annotation.JsonIgnore;


public class WorkoutExercise {
    private String id;
    private String exerciseId;
    private int sets;
    private int reps;
    private double weight;
    private int durationSeconds;
    private int restSeconds;
    private String notes;
    private int orderIndex;
    private List<SetCompletion> completedSets;

    public WorkoutExercise() {}

    public WorkoutExercise(String exerciseId, int sets, int reps) {
        this.id = UUID.randomUUID().toString();
        this.exerciseId = exerciseId;
        this.sets = sets;
        this.reps = reps;
        this.completedSets = new ArrayList<>();
    }

    public void recordSetCompletion(int setNumber, int repsCompleted) {
        SetCompletion completion = new SetCompletion(setNumber, repsCompleted);
        completedSets.add(completion);
    }

    public void recordSetCompletion(int setNumber, int repsCompleted, double weightUsed) {
        SetCompletion completion = new SetCompletion(setNumber, repsCompleted, weightUsed);
        completedSets.add(completion);
    }

    // New method to record completion with durationSeconds (AC 2)
    public void recordSetCompletion(int setNumber, int repsCompleted, double weightUsed, int durationSeconds) {
        SetCompletion completion = new SetCompletion(setNumber, repsCompleted, weightUsed, durationSeconds);
        completedSets.add(completion);
    }

    @JsonIgnore
    public boolean isFullyCompleted() {
        return completedSets.size() == sets &&
                completedSets.stream().allMatch(s -> s.getRepsCompleted() >= reps);
    }

    @JsonIgnore
    public int getTotalRepsCompleted() {
        return completedSets.stream()
                .mapToInt(SetCompletion::getRepsCompleted)
                .sum();
    }

    // Getters and setters
    public String getId() { return id; }
    public String getExerciseId() { return exerciseId; }
    public void setExerciseId(String exerciseId) { this.exerciseId = exerciseId; }
    public int getSets() { return sets; }
    public void setSets(int sets) { this.sets = sets; }
    public int getReps() { return reps; }
    public void setReps(int reps) { this.reps = reps; }
    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }
    public int getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(int durationSeconds) { this.durationSeconds = durationSeconds; }
    public int getRestSeconds() { return restSeconds; }
    public void setRestSeconds(int restSeconds) { this.restSeconds = restSeconds; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public int getOrderIndex() { return orderIndex; }
    public void setOrderIndex(int orderIndex) { this.orderIndex = orderIndex; }
    public List<SetCompletion> getCompletedSets() { return completedSets; }
}