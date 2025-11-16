package com.gps.workout_data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime; // IMPORTAR ISTO
import java.util.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

public class Workout {
    private String id;
    private String name;
    private String description;
    private List<WorkoutExercise> exercises;
    private LocalDate scheduledDate;
    private LocalTime scheduledTime; // <-- CAMPO ADICIONADO
    private WorkoutStatus status;
    private LocalDateTime completedAt;
    private LocalDateTime cancelledAt;
    private int estimatedDurationMinutes;
    private String notes;
    private LocalDateTime createdAt;

    public Workout() {}

    // Construtor antigo (bom para treinos sem hora definida)
    public Workout(String name, LocalDate scheduledDate) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.scheduledDate = scheduledDate;
        this.status = WorkoutStatus.SCHEDULED;
        this.exercises = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        // this.scheduledTime fica null por defeito
    }

    // NOVO CONSTRUTOR (para o nosso horário)
    public Workout(String name, LocalDate scheduledDate, LocalTime scheduledTime) {
        this(name, scheduledDate); // Chama o construtor de cima
        this.scheduledTime = scheduledTime; // Define a hora
    }

    public void addExercise(WorkoutExercise exercise) {
        exercise.setOrderIndex(exercises.size());
        exercises.add(exercise);
    }

    public void markAsComplete() {
        this.status = WorkoutStatus.COMPLETED;
        this.completedAt = LocalDateTime.now();
    }

    public void cancel() {
        this.status = WorkoutStatus.CANCELLED;
        this.cancelledAt = LocalDateTime.now();
    }

    public void clearCompletion() {
        this.status = WorkoutStatus.SCHEDULED;
        this.completedAt = null;
        for (WorkoutExercise we : exercises) {
            if (we.getCompletedSets() != null) {
                we.getCompletedSets().clear();
            }
        }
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
    public String getName() { return name; } // Este já existia!
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public List<WorkoutExercise> getExercises() { return exercises; }
    public void setExercises(List<WorkoutExercise> exercises) { this.exercises = exercises; }
    public LocalDate getScheduledDate() { return scheduledDate; }
    public void setScheduledDate(LocalDate scheduledDate) { this.scheduledDate = scheduledDate; }

    // GETTER E SETTER ADICIONADOS
    public LocalTime getScheduledTime() { return scheduledTime; }
    public void setScheduledTime(LocalTime scheduledTime) { this.scheduledTime = scheduledTime; }

    public WorkoutStatus getStatus() { return status; }
    public void setStatus(WorkoutStatus status) { this.status = status; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public LocalDateTime getCancelledAt() { return cancelledAt; }
    public int getEstimatedDurationMinutes() { return estimatedDurationMinutes; }
    public void setEstimatedDurationMinutes(int minutes) { this.estimatedDurationMinutes = minutes; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
