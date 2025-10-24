package workout_data;

import java.time.LocalDate;
import java.util.*;
import java.io.*;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.json.bind.JsonbConfig;

public class WorkoutCalendar {
    private Map<LocalDate, List<Workout>> workoutsByDate;
    private String filePath;
    private String userId;
    private static final Jsonb jsonb = JsonbBuilder.create(
            new JsonbConfig().withFormatting(true)
    );
   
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
    
    public void addWorkout(Workout workout) {
        workoutsByDate.computeIfAbsent(workout.getScheduledDate(), 
                                       k -> new ArrayList<>()).add(workout);
        saveToFile();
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
    
    public boolean hasWorkoutOnDate(LocalDate date) {
        return workoutsByDate.containsKey(date) && 
               !workoutsByDate.get(date).isEmpty();
    }
    
    public void saveToFile() {
        try (FileWriter writer = new FileWriter(filePath)) {
            List<Workout> allWorkouts = getAllWorkouts();
            String json = jsonb.toJson(allWorkouts);
            writer.write(json);
        } catch (IOException e) {
            System.err.println("Error saving workouts to file: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Error serializing workouts: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public void loadFromFile() {
        File file = new File(filePath);

        if (!file.exists()) {
            return;
        }
        
        try (FileReader reader = new FileReader(filePath)) {
            Workout[] workouts = jsonb.fromJson(reader, Workout[].class);
            
            if (workouts != null) {
                workoutsByDate.clear();
                for (Workout workout : workouts) {
                    workoutsByDate.computeIfAbsent(workout.getScheduledDate(), 
                                                   k -> new ArrayList<>()).add(workout);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading workouts from file: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Error deserializing workouts: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // Getters
    public String getUserId() { return userId; }
    public Map<LocalDate, List<Workout>> getWorkoutsByDate() { return workoutsByDate; }
    public String getFilePath() { return filePath; }
}
