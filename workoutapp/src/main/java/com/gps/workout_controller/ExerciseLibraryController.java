package com.gps.workout_controller;

import com.gps.workout_data.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller for managing Exercise Library operations
 * Intermediates between the view and the data model
 */
public class ExerciseLibraryController {

    private final ExerciseLibrary exerciseLibrary;

    public ExerciseLibraryController(ExerciseLibrary exerciseLibrary) {
        this.exerciseLibrary = exerciseLibrary;
    }

    /**
     * Get all exercises from the library
     */
    public List<Exercise> getAllExercises() {
        return exerciseLibrary.getAllExercises();
    }


//    public ExerciseLibrary getExerciseLibrary() {
//        return this.exerciseLibrary;
//    }
//    This breaks encapsulation!

    /**
     * Get total count of exercises
     */
    public int getExerciseCount() {
        return exerciseLibrary.getExerciseCount();
    }

    /**
     * Get a specific exercise by ID
     */
    public Exercise getExerciseById(String id) {
        return exerciseLibrary.getExerciseById(id);
    }

    /**
     * Search exercises by name or description
     */
    public List<Exercise> searchExercises(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return getAllExercises();
        }
        return exerciseLibrary.searchExercises(searchTerm);
    }

    /**
     * Filter exercises by category
     */
    public List<Exercise> getExercisesByCategory(ExerciseCategory category) {
        return exerciseLibrary.getExercisesByCategory(category);
    }

    /**
     * Filter exercises by muscle group
     */
    public List<Exercise> getExercisesByMuscleGroup(MuscleGroup muscleGroup) {
        return exerciseLibrary.getExercisesByMuscleGroup(muscleGroup);
    }

    /**
     * AC 1, 2, 6: Toggles the favorite status of an exercise for the current user.
     * Also handles persistence of the favorite status by calling the LoginController's save method.
     *
     * @param exerciseId The ID of the exercise to toggle.
     * @return true if the exercise is now a favorite (added), false if it was unmarked (removed).
     * @throws IOException If the user data cannot be saved.
     */
    public boolean toggleFavorite(String exerciseId) throws IOException {
        User currentUser = LoginController.getCurrentUser();
        if (currentUser == null) {
            throw new IllegalStateException("No user is currently logged in.");
        }

        boolean isFavorite = currentUser.isFavoriteExercise(exerciseId);

        if (isFavorite) {
            currentUser.removeFavoriteExercise(exerciseId);
            isFavorite = false; // Now unmarked (AC 2)
        } else {
            currentUser.addFavoriteExercise(exerciseId);
            isFavorite = true; // Now marked as favorite (AC 1)
        }

        // AC 6: Save the updated user data to ensure persistence
        new LoginController().saveUser(currentUser);
        return isFavorite;
    }

    /**
     * AC 4: Retrieves the list of exercises, optionally filtered and sorted.
     * This method extends the existing advanced filter to include the favorites filter.
     */
    public List<Exercise> filterExercises(String searchTerm,
                                          ExerciseCategory category,
                                          MuscleGroup muscleGroup,
                                          boolean showOnlyFavorites) {

        List<Exercise> exercises = getAllExercises();
        User currentUser = LoginController.getCurrentUser();

        return exercises.stream()
                .filter(e -> {
                    // AC 4: Favorites filter
                    boolean matchesFavorite = !showOnlyFavorites ||
                            (currentUser != null && currentUser.isFavoriteExercise(e.getId()));

                    // Search filter
                    boolean matchesSearch = searchTerm == null || searchTerm.isEmpty() ||
                            e.getName().toLowerCase().contains(searchTerm.toLowerCase()) ||
                            (e.getDescription() != null &&
                                    e.getDescription().toLowerCase().contains(searchTerm.toLowerCase()));

                    // Category filter
                    boolean matchesCategory = category == null || e.getCategory() == category;

                    // Muscle group filter
                    boolean matchesMuscle = muscleGroup == null ||
                            (e.getTargetMuscles() != null &&
                                    e.getTargetMuscles().contains(muscleGroup));

                    return matchesSearch && matchesCategory && matchesMuscle && matchesFavorite;
                })
                .collect(Collectors.toList());
    }

    /**
     * AC 5: Retrieves the full list of exercises, prioritizing favorites at the top.
     * Used for exercise selection screens (e.g., in WorkoutTemplate creation).
     *
     * @return A list of exercises with favorites listed first.
     */
    public List<Exercise> getPrioritizedExercises() {
        User currentUser = LoginController.getCurrentUser();
        List<Exercise> allExercises = exerciseLibrary.getAllExercises();

        if (currentUser == null) {
            return allExercises; // Default to full list if no user
        }

        // Separate lists for favorites and non-favorites
        List<Exercise> favorites = new ArrayList<>();
        List<Exercise> nonFavorites = new ArrayList<>();

        for (Exercise e : allExercises) {
            if (currentUser.isFavoriteExercise(e.getId())) {
                favorites.add(e);
            } else {
                nonFavorites.add(e);
            }
        }

        // AC 5: Combine them, with favorites first
        List<Exercise> prioritizedList = new ArrayList<>();
        prioritizedList.addAll(favorites);
        prioritizedList.addAll(nonFavorites);

        return prioritizedList;
    }

    /**
     * Add a new exercise to the library
     * Creates Exercise instance from individual fields
     */
    public void addExercise(String name,
                            String description,
                            ExerciseCategory category,
                            List<MuscleGroup> targetMuscles,
                            String equipment,
                            String imagePath) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Exercise name cannot be null or empty");
        }
        if (category == null) {
            throw new IllegalArgumentException("Exercise category cannot be null");
        }

        // Check if exercise with same name already exists
        if (exerciseExists(name)) {
            throw new IllegalArgumentException("Exercise with name '" + name + "' already exists");
        }

        // Create new Exercise instance
        Exercise exercise = new Exercise(name, description, category);

        // Add target muscles
        if (targetMuscles != null) {
            for (MuscleGroup muscle : targetMuscles) {
                exercise.addTargetMuscle(muscle);
            }
        }

        // Set equipment
        if (equipment != null && !equipment.trim().isEmpty()) {
            exercise.setEquipment(equipment);
        }

        // Set image path
        if (imagePath != null && !imagePath.trim().isEmpty()) {
            exercise.setImagePath(imagePath);
        }

        exerciseLibrary.addExercise(exercise);
    }

    /**
     * Remove an exercise from the library
     */
    public boolean removeExercise(String exerciseId) {
        if (exerciseId == null || exerciseId.trim().isEmpty()) {
            throw new IllegalArgumentException("Exercise ID cannot be null or empty");
        }
        return exerciseLibrary.removeExercise(exerciseId);
    }

    /**
     * Get exercise by name (case-insensitive)
     */
    public Exercise getExerciseByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return null;
        }
        return exerciseLibrary.getExerciseByName(name);
    }

    /**
     * Check if an exercise exists by name
     */
    public boolean exerciseExists(String name) {
        return getExerciseByName(name) != null;
    }

    /**
     * Get all available exercise categories
     */
    public ExerciseCategory[] getAllCategories() {
        return ExerciseCategory.values();
    }

    /**
     * Get all available muscle groups
     */
    public MuscleGroup[] getAllMuscleGroups() {
        return MuscleGroup.values();
    }

    /**
     * Save the current state to file
     */
    public void save() {
        exerciseLibrary.saveToFile();
    }

    /**
     * Reload exercises from file
     */
    public void reload() {
        exerciseLibrary.loadFromFile();
    }

    /**
     * Get statistics about the exercise library
     */
    public ExerciseLibraryStats getStats() {
        List<Exercise> exercises = getAllExercises();

        int totalExercises = exercises.size();

        // Count by category
        int strengthCount = (int) exercises.stream()
                .filter(e -> e.getCategory() == ExerciseCategory.STRENGTH)
                .count();
        int cardioCount = (int) exercises.stream()
                .filter(e -> e.getCategory() == ExerciseCategory.CARDIO)
                .count();

        // Most targeted muscle group
        MuscleGroup mostTargeted = null;
        long maxCount = 0;
        for (MuscleGroup mg : MuscleGroup.values()) {
            long count = exercises.stream()
                    .filter(e -> e.getTargetMuscles() != null && e.getTargetMuscles().contains(mg))
                    .count();
            if (count > maxCount) {
                maxCount = count;
                mostTargeted = mg;
            }
        }

        return new ExerciseLibraryStats(totalExercises, strengthCount, cardioCount, mostTargeted);
    }

    /**
     * Inner class for library statistics
     */
    public static class ExerciseLibraryStats {
        private final int totalExercises;
        private final int strengthExercises;
        private final int cardioExercises;
        private final MuscleGroup mostTargetedMuscle;

        public ExerciseLibraryStats(int total, int strength, int cardio, MuscleGroup mostTargeted) {
            this.totalExercises = total;
            this.strengthExercises = strength;
            this.cardioExercises = cardio;
            this.mostTargetedMuscle = mostTargeted;
        }

        public int getTotalExercises() { return totalExercises; }
        public int getStrengthExercises() { return strengthExercises; }
        public int getCardioExercises() { return cardioExercises; }
        public MuscleGroup getMostTargetedMuscle() { return mostTargetedMuscle; }
    }
}