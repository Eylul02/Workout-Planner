package workout_data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

public class User {
    private String id;
    private String username;
    private LocalDate dateOfBirth;
    private double weight;
    private double height;
    private List<String> fitnessGoals;
    private WorkoutCalendar workoutCalendar; 
    private UserStatistics statistics;
    private LocalDateTime createdAt;
    private ExerciseLibrary exerciseLibrary;

    public User(String id, String username, ExerciseLibrary exerciseLibrary) {
        this.id = id;
        this.username = username;
        this.fitnessGoals = new ArrayList<>();
        this.workoutCalendar = new WorkoutCalendar(id);
        this.statistics = new UserStatistics(exerciseLibrary);
        this.createdAt = LocalDateTime.now();
        this.exerciseLibrary = exerciseLibrary;
    }
    
    // Getters and setters
    public String getId() { return id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }
    public double getHeight() { return height; }
    public void setHeight(double height) { this.height = height; }
    public List<String> getFitnessGoals() { return fitnessGoals; }
    public void addFitnessGoal(String goal) { this.fitnessGoals.add(goal); }
    public UserStatistics getStatistics() { return statistics; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public WorkoutCalendar getWorkoutCalendar() { return this.workoutCalendar; }
}