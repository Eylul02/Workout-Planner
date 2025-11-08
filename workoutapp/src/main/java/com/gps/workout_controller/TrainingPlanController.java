package com.gps.workout_controller;

import com.gps.workout_data.MuscleGroup;

/**
 * Controller for managing training plan generation and logic.
 * (Placeholder for now, just provides data for the UI)
 */
public class TrainingPlanController {

    /**
     * Gets all available muscle groups.
     * In a real app, this might come from a service or the data layer.
     *
     * @return Array of all MuscleGroup enum values
     */
    public MuscleGroup[] getAllMuscleGroups() {
        return MuscleGroup.values();
    }
}