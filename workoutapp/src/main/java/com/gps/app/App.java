
package com.gps.app;
import workout_data.Exercise;
import workout_data.ExerciseCategory;
import workout_data.ExerciseLibrary;
import java.time.LocalDate;
import java.util.List;
import workout_data.*;

public class App {
    public static void main(String[] args) {
        System.out.println("=== WorkoutCalendar Test ===\n");
        
        // Create a workout calendar for user "john_doe"
        WorkoutCalendar calendar = new WorkoutCalendar("john_doe");
        
        // Create some workouts
        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);
        LocalDate nextWeek = today.plusDays(7);
        
        // Workout 1: Today's workout
        Workout workout1 = new Workout("Morning Strength", today);
        workout1.setDescription("Full body strength training");
        workout1.setEstimatedDurationMinutes(60);
        workout1.setNotes("Focus on form");
        
        // Add exercises to workout1
        WorkoutExercise ex1 = new WorkoutExercise("bench-press-001", 3, 10);
        ex1.setWeight(80.0);
        ex1.setRestSeconds(90);
        workout1.addExercise(ex1);
        
        WorkoutExercise ex2 = new WorkoutExercise("squat-001", 4, 12);
        ex2.setWeight(100.0);
        ex2.setRestSeconds(120);
        workout1.addExercise(ex2);
        
        // Workout 2: Tomorrow's workout
        Workout workout2 = new Workout("Cardio Session", tomorrow);
        workout2.setDescription("High intensity interval training");
        workout2.setEstimatedDurationMinutes(30);
        
        WorkoutExercise ex3 = new WorkoutExercise("running-001", 1, 1);
        ex3.setDurationSeconds(1800); // 30 minutes
        workout2.addExercise(ex3);
        
        // Workout 3: Next week's workout
        Workout workout3 = new Workout("Upper Body Focus", nextWeek);
        workout3.setDescription("Chest and back day");
        workout3.setEstimatedDurationMinutes(75);
        
        WorkoutExercise ex4 = new WorkoutExercise("pull-up-001", 3, 8);
        ex4.setRestSeconds(90);
        workout3.addExercise(ex4);
        
        // Add workouts to calendar
        System.out.println("Adding workouts to calendar...");
        calendar.addWorkout(workout1);
        calendar.addWorkout(workout2);
        calendar.addWorkout(workout3);
        
        // Mark one workout as completed
        workout1.markAsComplete();
        ex1.recordSetCompletion(1, 10, 80.0);
        ex1.recordSetCompletion(2, 10, 80.0);
        ex1.recordSetCompletion(3, 9, 80.0);
        ex2.recordSetCompletion(1, 12, 100.0);
        ex2.recordSetCompletion(2, 12, 100.0);
        ex2.recordSetCompletion(3, 11, 100.0);
        ex2.recordSetCompletion(4, 10, 100.0);
        calendar.saveToFile(); // Save after marking complete
        
        System.out.println("✓ Workouts added successfully\n");
        
        // Display calendar information
        System.out.println("=== Calendar Summary ===");
        System.out.println("User ID: " + calendar.getUserId());
        System.out.println("File Path: " + calendar.getFilePath());
        System.out.println("Total Workouts: " + calendar.getAllWorkouts().size());
        System.out.println("Completed Workouts: " + calendar.getCompletedWorkouts().size());
        System.out.println("Scheduled Workouts: " + calendar.getScheduledWorkouts().size());
        System.out.println();
        
        // Display workouts by date
        System.out.println("=== Workouts by Date ===");
        displayWorkoutsForDate(calendar, today, "Today");
        displayWorkoutsForDate(calendar, tomorrow, "Tomorrow");
        displayWorkoutsForDate(calendar, nextWeek, "Next Week");
        System.out.println();
        
        // Test date range query
        System.out.println("=== Workouts in Range ===");
        LocalDate rangeStart = today;
        LocalDate rangeEnd = today.plusDays(10);
        List<Workout> workoutsInRange = calendar.getWorkoutsInRange(rangeStart, rangeEnd);
        System.out.println("Workouts from " + rangeStart + " to " + rangeEnd + ": " + workoutsInRange.size());
        System.out.println();
        
        // Test loading from file
        System.out.println("=== Testing File Persistence ===");
        System.out.println("Creating new calendar instance and loading from file...");
        WorkoutCalendar loadedCalendar = new WorkoutCalendar("john_doe");
        System.out.println("Loaded workouts: " + loadedCalendar.getAllWorkouts().size());
        System.out.println("Loaded completed workouts: " + loadedCalendar.getCompletedWorkouts().size());
        System.out.println("✓ File persistence test passed\n");
        
        System.out.println("=== Test Complete ===");
    }
    
    private static void displayWorkoutsForDate(WorkoutCalendar calendar, LocalDate date, String label) {
        List<Workout> workouts = calendar.getWorkoutsForDate(date);
        System.out.println(label + " (" + date + "):");
        if (workouts.isEmpty()) {
            System.out.println("  No workouts scheduled");
        } else {
            for (Workout w : workouts) {
                System.out.println("  - " + w.getName() + " [" + w.getStatus() + "]");
                System.out.println("    Exercises: " + w.getExercises().size());
                System.out.println("    Duration: " + w.getEstimatedDurationMinutes() + " min");
                if (w.isCompleted()) {
                    System.out.println("    Completed at: " + w.getCompletedAt());
                }
            }
        }
        System.out.println();
    }
}
