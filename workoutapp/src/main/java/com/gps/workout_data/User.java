package com.gps.workout_data;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class User {

    private String id;
    private String username;
    private String password; // Novo campo para autenticação
    private LocalDate dateOfBirth;
    private double weight;
    private double height;
    private List<String> fitnessGoals;

    /**
     * Construtor vazio necessário para o Jackson (biblioteca JSON)
     */
    public User() {
        this.fitnessGoals = new ArrayList<>();
    }

    /**
     * Construtor completo para criar novos utilizadores
     */
    public User(String id, String username, String password, LocalDate dateOfBirth, double weight, double height, List<String> fitnessGoals) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.dateOfBirth = dateOfBirth;
        this.weight = weight;
        this.height = height;
        this.fitnessGoals = fitnessGoals != null ? new ArrayList<>(fitnessGoals) : new ArrayList<>();
    }

    // --- Getters e Setters ---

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

    // --- Métodos Utilitários ---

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

    @Override
    public String toString() {
        return "User{" +
                "username='" + username + '\'' +
                ", id='" + id + '\'' +
                '}';
    }
}