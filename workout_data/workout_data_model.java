package workout_data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.io.*;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.json.bind.JsonbConfig;

// Enums
enum WorkoutStatus {
    SCHEDULED,
    COMPLETED,
    CANCELLED,
    MISSED
}

enum ExerciseCategory {
    STRENGTH,
    CARDIO,
    FLEXIBILITY,
    BALANCE,
    SPORTS
}

enum MuscleGroup {
    CHEST,
    BACK,
    SHOULDERS,
    ARMS,
    LEGS,
    CORE,
    FULL_BODY
}

// Exercise class - represents a single exercise in the library
class Exercise {
    private String id;
    private String name;
    private String description;
    private ExerciseCategory category;
    private List<MuscleGroup> targetMuscles;
    private String equipment;
    private String imagePath;
    private LocalDateTime createdAt;
    
    public Exercise(String name, String description, ExerciseCategory category) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.description = description;
        this.category = category;
        this.targetMuscles = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
    }
    
    // Getters and setters
    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public ExerciseCategory getCategory() { return category; }
    public void setCategory(ExerciseCategory category) { this.category = category; }
    public List<MuscleGroup> getTargetMuscles() { return targetMuscles; }
    public void addTargetMuscle(MuscleGroup muscle) { this.targetMuscles.add(muscle); }
    public String getEquipment() { return equipment; }
    public void setEquipment(String equipment) { this.equipment = equipment; }
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}

// WorkoutExercise - represents an exercise within a workout with specific sets/reps
class WorkoutExercise {
    private String id;
    private String exerciseId; // ID of the exercise it references
    private int sets;
    private int reps;
    private double weight; // in kg
    private int durationSeconds; // for cardio/timed exercises
    private int restSeconds;
    private String notes;
    private int orderIndex;
    private List<SetCompletion> completedSets; // Track actual reps completed per set
    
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
    
    public boolean isFullyCompleted() {
        return completedSets.size() == sets && 
               completedSets.stream().allMatch(s -> s.getRepsCompleted() >= reps);
    }
    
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

// SetCompletion - tracks actual performance of a single set
class SetCompletion {
    private int setNumber;
    private int repsCompleted;
    private double weightUsed;
    private LocalDateTime completedAt;
    
    public SetCompletion(int setNumber, int repsCompleted) {
        this.setNumber = setNumber;
        this.repsCompleted = repsCompleted;
        this.completedAt = LocalDateTime.now();
    }
    
    public SetCompletion(int setNumber, int repsCompleted, double weightUsed) {
        this.setNumber = setNumber;
        this.repsCompleted = repsCompleted;
        this.weightUsed = weightUsed;
        this.completedAt = LocalDateTime.now();
    }
    
    // Getters and setters
    public int getSetNumber() { return setNumber; }
    public void setSetNumber(int setNumber) { this.setNumber = setNumber; }
    public int getRepsCompleted() { return repsCompleted; }
    public void setRepsCompleted(int repsCompleted) { this.repsCompleted = repsCompleted; }
    public double getWeightUsed() { return weightUsed; }
    public void setWeightUsed(double weightUsed) { this.weightUsed = weightUsed; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
}

// Workout - represents a single workout session
class Workout {
    private String id;
    private String name;
    private String description;
    private List<WorkoutExercise> exercises;
    private LocalDate scheduledDate;
    private WorkoutStatus status;
    private LocalDateTime completedAt;
    private LocalDateTime cancelledAt;
    private int estimatedDurationMinutes;
    private String notes;
    private LocalDateTime createdAt;
    
    public Workout(String name, LocalDate scheduledDate) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.scheduledDate = scheduledDate;
        this.status = WorkoutStatus.SCHEDULED;
        this.exercises = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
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
    
    public boolean isCompleted() {
        return status == WorkoutStatus.COMPLETED;
    }
    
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
    public LocalDate getScheduledDate() { return scheduledDate; }
    public void setScheduledDate(LocalDate scheduledDate) { this.scheduledDate = scheduledDate; }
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

// User class
class User {
    private String id;
    private String username;
    private LocalDate dateOfBirth;
    private double weight; // in kg
    private double height; // in cm
    private List<String> fitnessGoals;
    private WorkoutCalendar workoutCalendar; 
    private UserStatistics statistics;
    private LocalDateTime createdAt;
    private ExerciseLibrary exerciseLibrary;    // reference to the library
    private static final Jsonb jsonb = JsonbBuilder.create(
            new JsonbConfig().withFormatting(true)
    );
     
    // WorkoutCalendar - manages scheduled workouts with JSON persistence
    class WorkoutCalendar {
        private Map<LocalDate, List<Workout>> workoutsByDate;
        private String filePath;
       
        public WorkoutCalendar() {
            this.workoutsByDate = new HashMap<>();
            this.filePath = "workouts_" + User.this.id + ".json";
            loadFromFile();
        }
        
        public WorkoutCalendar(String customFilePath) {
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
           Jsonb jsonb = User.this.jsonb;
           try (FileWriter writer = new FileWriter(filePath)) {
                // Flatten workouts into a list for easier JSON serialization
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
            Jsonb jsonb = User.this.jsonb;

            if (!file.exists()) {
                return; // No file to load, start fresh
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
        public String getUserId() { return User.this.id; }
        public Map<LocalDate, List<Workout>> getWorkoutsByDate() { return workoutsByDate; }
        public String getFilePath() { return filePath; }
    }

    // UserStatistics (nested) - for tracking progress
    class UserStatistics {
        private int totalWorkoutsCompleted;
        private int totalWorkoutsCancelled;
        private int totalExercisesCompleted;
        private double totalWeightLifted; // in kg
        private int totalMinutesExercised;
        private LocalDate lastWorkoutDate;
        private Map<ExerciseCategory, Integer> workoutsByCategory;
        private Map<LocalDate, Integer> workoutsByDate; // for calendar heatmap
        
        public UserStatistics() {
            this.workoutsByCategory = new HashMap<>();
            this.workoutsByDate = new HashMap<>();
        }
        
        public void recordCompletedWorkout(Workout workout) {
            totalWorkoutsCompleted++;
            lastWorkoutDate = workout.getScheduledDate();
            
            // Update workout count for date
            workoutsByDate.merge(workout.getScheduledDate(), 1, Integer::sum);
            
            // Count exercises and categories
            for (WorkoutExercise we : workout.getExercises()) {
                totalExercisesCompleted += we.getSets();
                totalWeightLifted += we.getWeight() * we.getSets() * we.getReps();
                
                // Get Exercise ID which WorkoutExercise contains and use it get the original Exercise reference
                // and hence it's category...
                ExerciseCategory category = User.this.exerciseLibrary.getExerciseById(we.getExerciseId()).getCategory();
                workoutsByCategory.merge(category, 1, Integer::sum);
            }
        }
        
        public void recordCancelledWorkout() {
            totalWorkoutsCancelled++;
        }
        
        public double getCompletionRate() {
            int total = totalWorkoutsCompleted + totalWorkoutsCancelled;
            return total == 0 ? 0 : (double) totalWorkoutsCompleted / total * 100;
        }
        
        // Getters
        public int getTotalWorkoutsCompleted() { return totalWorkoutsCompleted; }
        public int getTotalWorkoutsCancelled() { return totalWorkoutsCancelled; }
        public int getTotalExercisesCompleted() { return totalExercisesCompleted; }
        public double getTotalWeightLifted() { return totalWeightLifted; }
        public int getTotalMinutesExercised() { return totalMinutesExercised; }
        public void setTotalMinutesExercised(int minutes) { this.totalMinutesExercised = minutes; }
        public LocalDate getLastWorkoutDate() { return lastWorkoutDate; }
        public Map<ExerciseCategory, Integer> getWorkoutsByCategory() { return workoutsByCategory; }
        public Map<LocalDate, Integer> getWorkoutsByDate() { return workoutsByDate; }
    }

    public User(String id, String username, ExerciseLibrary exerciseLibrary) {
        this.id = id;
        this.username = username;
        this.fitnessGoals = new ArrayList<>();
        this.workoutCalendar = new WorkoutCalendar();
        this.statistics = new UserStatistics();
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
    public WorkoutCalendar getWorkoutCalender() { return this.workoutCalendar; }
}

// ExerciseLibrary - manages exercise collection with JSON persistence
class ExerciseLibrary {
    private List<Exercise> exercises;
    private String filePath;
    private static final Jsonb jsonb = JsonbBuilder.create(
            new JsonbConfig().withFormatting(true)
    );
    
    public ExerciseLibrary() {
        this.exercises = new ArrayList<>();
        this.filePath = "exercise_library.json";
        loadFromFile();
    }
    
    public ExerciseLibrary(String customFilePath) {
        this.exercises = new ArrayList<>();
        this.filePath = customFilePath;
        loadFromFile();
    }
    
    public void addExercise(Exercise exercise) {
        if (exercise == null) {
            throw new IllegalArgumentException("Exercise cannot be null");
        }
        exercises.add(exercise);
        saveToFile();
    }
    
    public boolean removeExercise(String exerciseId) {
        boolean removed = exercises.removeIf(e -> e.getId().equals(exerciseId));
        if (removed) {
            saveToFile();
        }
        return removed;
    }
    
    public Exercise getExerciseById(String id) {
        return exercises.stream()
                .filter(e -> e.getId().equals(id))
                .findFirst()
                .orElse(null);
    }
    
    public List<Exercise> getExercisesByCategory(ExerciseCategory category) {
        return exercises.stream()
                .filter(e -> e.getCategory() == category)
                .collect(java.util.stream.Collectors.toList());
    }
    
    public List<Exercise> getExercisesByMuscleGroup(MuscleGroup muscleGroup) {
        return exercises.stream()
                .filter(e -> e.getTargetMuscles().contains(muscleGroup))
                .collect(java.util.stream.Collectors.toList());
    }
    
    public List<Exercise> searchExercises(String searchTerm) {
        String lowerSearch = searchTerm.toLowerCase();
        return exercises.stream()
                .filter(e -> e.getName().toLowerCase().contains(lowerSearch) ||
                           e.getDescription().toLowerCase().contains(lowerSearch))
                .collect(java.util.stream.Collectors.toList());
    }
    
    public List<Exercise> getAllExercises() {
        return new ArrayList<>(exercises);
    }
    
    public int getExerciseCount() {
        return exercises.size();
    }
    
    public void saveToFile() {
        try (FileWriter writer = new FileWriter(filePath)) {
            String json = jsonb.toJson(exercises);
            writer.write(json);
        } catch (IOException e) {
            System.err.println("Error saving exercise library to file: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Error serializing exercise library: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public void loadFromFile() {
        File file = new File(filePath);
        if (!file.exists()) {
            return; // No file to load, start fresh
        }
        
        try (FileReader reader = new FileReader(filePath)) {
            Exercise[] loadedExercises = jsonb.fromJson(reader, Exercise[].class);
            
            if (loadedExercises != null) {
                exercises = new ArrayList<>(Arrays.asList(loadedExercises));
            }
        } catch (IOException e) {
            System.err.println("Error loading exercise library from file: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Error deserializing exercise library: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public String getFilePath() {
        return filePath;
    }
}
