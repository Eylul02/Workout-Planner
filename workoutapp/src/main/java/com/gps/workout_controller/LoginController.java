package com.gps.workout_controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.gps.workout_data.User;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

public class LoginController {

    private static final String USERS_FILE = "users.json";
    private final ObjectMapper mapper;

    // Static field to hold the currently logged-in user (AC 5, 6)
    private static User currentUser = null;

    public LoginController() {
        // Initializes the Mapper and registers the date module (for LocalDate to work properly)
        this.mapper = new ObjectMapper();
        this.mapper.registerModule(new JavaTimeModule());

        // Ensures the file exists (creates an empty list if it doesn't)
        initFile();
    }

    /**
     * AC 5, 6: Provides access to the currently logged-in User instance.
     * This is essential for controllers to manage user-specific data like favorites.
     * @return The currently logged-in User object, or null.
     */
    public static User getCurrentUser() {
        return currentUser;
    }

    /**
     * Helper to set the current user (e.g., used by the main application class after login).
     * This method must be called successfully after the login operation.
     * @param user The user object to set as current.
     */
    public static void setCurrentUser(User user) {
        currentUser = user;
    }


    private void initFile() {
        File file = new File(USERS_FILE);
        if (!file.exists()) {
            try {
                mapper.writeValue(file, new ArrayList<User>());
            } catch (IOException e) {
                System.err.println("Error creating users.json file: " + e.getMessage());
            }
        }
    }

    /**
     * Loads all users from the users.json file
     */
    private List<User> loadUsers() throws IOException {
        File file = new File(USERS_FILE);
        if (!file.exists()) {
            return new ArrayList<>();
        }
        // Reads JSON as a List of User objects
        return mapper.readValue(file, new TypeReference<List<User>>() {});
    }

    /**
     * Saves the complete list of users to the users.json file
     */
    private void saveUsers(List<User> users) throws IOException {
        mapper.writerWithDefaultPrettyPrinter().writeValue(new File(USERS_FILE), users);
    }

    /**
     * AC 6: Updates an existing user's data in the users.json file.
     * This method is used by other controllers (like ExerciseLibraryController) to persist
     * user changes (e.g., saving favorite status).
     */
    public void saveUser(User userToSave) throws IOException {
        List<User> users = loadUsers();

        // Remove the old version of the user and add the new one
        users = users.stream()
                .filter(u -> !u.getId().equals(userToSave.getId()))
                .collect(Collectors.toList());

        users.add(userToSave);
        saveUsers(users);
    }

    /**
     * Deletes a user account and their associated data files.
     * @param user The user to delete
     * @throws IOException If file operations fail
     */
    public void deleteUser(User user) throws IOException {
        if (user == null) return;

        List<User> users = loadUsers();
        boolean removed = users.removeIf(u -> u.getId().equals(user.getId()));

        if (removed) {
            saveUsers(users);

            // Delete associated data files
            File workoutsFile = new File("workouts_" + user.getId() + ".json");
            if (workoutsFile.exists()) {
                workoutsFile.delete();
            }

            File goalsFile = new File("goals_" + user.getId() + ".json");
            if (goalsFile.exists()) {
                goalsFile.delete();
            }
        }
    }

    /**
     * Attempts to log in by searching for the user in the list.
     * Returns the User object upon success, but does NOT set the static currentUser field.
     */
    public User login(String username, String password) throws IllegalArgumentException, IOException {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Username and password are required.");
        }

        List<User> users = loadUsers();

        // Searches for the user by username
        Optional<User> match = users.stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username.trim()))
                .findFirst();

        if (match.isEmpty()) {
            throw new IllegalArgumentException("User not found.");
        }

        User user = match.get();
        if (!user.verifyPassword(password)) {
            throw new IllegalArgumentException("Invalid password.");
        }

        // IMPORTANT: The main application must call setCurrentUser(user) after this succeeds.

        return user;
    }

    /**
     * Registers a new user and updates the users.json file.
     */
    public User register(String username, String password, LocalDate dateOfBirth,
                         double weight, double height, List<String> fitnessGoals) throws IllegalArgumentException, IOException {

        if (username == null || username.isBlank()) throw new IllegalArgumentException("Username required.");
        if (password == null || password.length() < 3) throw new IllegalArgumentException("Password too short.");

        List<User> users = loadUsers();

        // Checks for duplicates
        boolean exists = users.stream()
                .anyMatch(u -> u.getUsername().equalsIgnoreCase(username.trim()));

        if (exists) {
            throw new IllegalArgumentException("Username '" + username + "' is already taken.");
        }

        // Creates the new user with a unique ID (UUID)
        String userId = UUID.randomUUID().toString();
        User newUser = new User(userId, username.trim(), password, dateOfBirth, weight, height, fitnessGoals);

        // Adds to the list and saves everything
        users.add(newUser);
        saveUsers(users);

        return newUser;
    }
}