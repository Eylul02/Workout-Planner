package com.gps.workout_data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

public class Workout {
    private String id;
    private String name;
    private String description;
    private List<WorkoutExercise> exercises;
    private LocalDate scheduledDate;
    private LocalTime scheduledTime;
    private WorkoutStatus status;
    private LocalDateTime completedAt;
    private LocalDateTime cancelledAt;
    private String cancellationReason; // New field for AC 4
    private int estimatedDurationMinutes;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime lastModifiedAt; // AC 7: New field to track modifications

    public Workout() {}

    public Workout(String name, LocalDate scheduledDate) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.scheduledDate = scheduledDate;
        this.status = WorkoutStatus.SCHEDULED;
        this.exercises = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        this.lastModifiedAt = LocalDateTime.now(); // AC 7: Initialize
    }

    public Workout(String name, LocalDate scheduledDate, LocalTime scheduledTime) {
        this(name, scheduledDate);
        this.scheduledTime = scheduledTime;
    }

    public void addExercise(WorkoutExercise exercise) {
        exercise.setOrderIndex(exercises.size());
        exercises.add(exercise);
        this.lastModifiedAt = LocalDateTime.now(); // AC 7: Update on exercise change
    }

    public void markAsComplete() {
        this.status = WorkoutStatus.COMPLETED;
        this.completedAt = LocalDateTime.now();
        this.lastModifiedAt = LocalDateTime.now(); // AC 7: Update on completion
    }

    // Updated cancel method to support reason
    public void cancel(String reason) {
        this.status = WorkoutStatus.CANCELLED;
        this.cancelledAt = LocalDateTime.now();
        this.cancellationReason = reason;
        this.lastModifiedAt = LocalDateTime.now(); // AC 7: Update on cancel
    }

    public void cancel() {
        cancel(null);
    }

    public void clearCompletion() {
        this.status = WorkoutStatus.SCHEDULED;
        this.completedAt = null;
        this.cancelledAt = null;
        this.cancellationReason = null;
        for (WorkoutExercise we : exercises) {
            if (we.getCompletedSets() != null) {
                we.getCompletedSets().clear();
            }
        }
        this.lastModifiedAt = LocalDateTime.now(); // AC 7: Update on clearing completion
    }

    // AC 7: New method to update timestamp on edit
    public void markAsModified() {
        this.lastModifiedAt = LocalDateTime.now();
    }

    @JsonIgnore
    public boolean isCompleted() {
        return status == WorkoutStatus.COMPLETED;
    }

    @JsonIgnore
    public boolean isCancelled() {
        return status == WorkoutStatus.CANCELLED;
    }

    // Getters and setters
    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public List<WorkoutExercise> getExercises() { return exercises; }
    public void setExercises(List<WorkoutExercise> exercises) {
        this.exercises = exercises;
        this.lastModifiedAt = LocalDateTime.now(); // AC 7: Update on setting exercises (used during edit)
    }
    public LocalDate getScheduledDate() { return scheduledDate; }
    public void setScheduledDate(LocalDate scheduledDate) { this.scheduledDate = scheduledDate; }
    public LocalTime getScheduledTime() { return scheduledTime; }
    public void setScheduledTime(LocalTime scheduledTime) { this.scheduledTime = scheduledTime; }
    public WorkoutStatus getStatus() { return status; }
    public void setStatus(WorkoutStatus status) { this.status = status; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public LocalDateTime getCancelledAt() { return cancelledAt; }
    public String getCancellationReason() { return cancellationReason; }
    public void setCancellationReason(String cancellationReason) { this.cancellationReason = cancellationReason; }
    public int getEstimatedDurationMinutes() { return estimatedDurationMinutes; }
    public void setEstimatedDurationMinutes(int minutes) { this.estimatedDurationMinutes = minutes; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) {
        this.notes = notes;
        this.lastModifiedAt = LocalDateTime.now(); // AC 7: Update on setting notes
    }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getLastModifiedAt() { return lastModifiedAt; } // AC 7 Getter
    public void setLastModifiedAt(LocalDateTime lastModifiedAt) { this.lastModifiedAt = lastModifiedAt; } // AC 7 Setter
}