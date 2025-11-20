package com.gps.workout_data;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import java.time.LocalDate;
import java.time.DayOfWeek;
import java.util.*;
import java.util.stream.Collectors;

public class AITrainingPlan {
    // Default Gemini model
    static final String geminiModel = "gemini-2.0-flash";
    private final Client client;
    private final ObjectMapper objectMapper;
    private final ExerciseLibrary exerciseLibrary;
    private final String modelName;

    public AITrainingPlan(ExerciseLibrary exerciseLibrary) {
        this(exerciseLibrary, geminiModel);
    }

    public AITrainingPlan(ExerciseLibrary exerciseLibrary, String modelName) {
        // Validate that GOOGLE_API_KEY is set in environment
        String envApiKey = System.getenv("GOOGLE_API_KEY");
        if (envApiKey == null || envApiKey.isEmpty()) {
            throw new IllegalStateException(
                "GOOGLE_API_KEY environment variable is not set. " +
                "Please set it before using AITrainingPlan."
            );
        }
        
        this.client = new Client();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.exerciseLibrary = exerciseLibrary;
        this.modelName = modelName;
    }
    
    /**
     * Close the client when done
     */
    public void close() throws Exception {
        client.close();
    }

    /**
     * Generates a complete training plan (list of workouts) using Gemini API
     */
    public List<Workout> generateTrainingPlan(WorkoutParameters params) throws Exception {
        String prompt = buildPrompt(params);
        String jsonResponse = callGeminiAPI(prompt);
        return parseTrainingPlanFromJson(jsonResponse, params);
    }

    /**
     * Calls the Gemini API with the prompt using Google GenAI client
     */
    private String callGeminiAPI(String prompt) throws Exception {
        try {
            // Generate content using the client
            GenerateContentResponse response = client.models.generateContent(
                    modelName,
                    prompt,
                    null
            );
            
            // Extract the text from the response
            String textValue = response.text();
            
            // Clean up the response (remove markdown code blocks if present)
            textValue = textValue.replaceAll("```json\\s*", "").replaceAll("```\\s*$", "").trim();

            System.out.println("===========json Response===========");
            System.out.println(textValue);
            System.out.println("===========json Response END===========");
            return textValue;
            
        } catch (Exception e) {
            throw new RuntimeException("Error calling Gemini API: " + e.getMessage(), e);
        }
    }
    /**
     * Builds the prompt for Gemini API to generate a multi-week training plan
     */
    private String buildPrompt(WorkoutParameters params) {
        StringBuilder prompt = new StringBuilder();
        String validCategories = Arrays.stream(ExerciseCategory.values())
                .map(Enum::name)
                .collect(Collectors.joining("\", \""));
        prompt.append("You are a professional fitness trainer and program designer. Generate a comprehensive ")
              .append(params.getPlanDurationWeeks()).append("-week training plan with the following specifications:\n\n");
        
        prompt.append("CLIENT PROFILE:\n");
        prompt.append("- Fitness Level: ").append(params.getFitnessLevel()).append("\n");
        prompt.append("- Primary Goal: ").append(params.getGoal()).append("\n");
        prompt.append("- Primary Focus Muscle Groups: ").append(String.join(", ", params.getTargetMuscleGroups())).append("\n");
        prompt.append("- Session Duration: ").append(params.getSessionDurationMinutes()).append(" minutes\n");
        prompt.append("- Available Equipment: ").append(String.join(", ", params.getAvailableEquipment())).append("\n");
        prompt.append("- Training Frequency: ").append(params.getWeeklyFrequency()).append(" workouts per week\n");
        prompt.append("- Start Date: ").append(params.getStartDate()).append("\n");
        
        if (params.getAdditionalNotes() != null && !params.getAdditionalNotes().isEmpty()) {
            prompt.append("- Additional Notes: ").append(params.getAdditionalNotes()).append("\n");
        }
        
        prompt.append("\nPROGRAM DESIGN REQUIREMENTS:\n");
        prompt.append("1. Create ").append(params.getTotalWorkouts()).append(" total workouts (")
              .append(params.getWeeklyFrequency()).append(" per week × ")
              .append(params.getPlanDurationWeeks()).append(" weeks)\n");
        prompt.append("2. Distribute workouts evenly throughout each week\n");
        prompt.append("3. Include progressive overload across the weeks\n");
        prompt.append("4. Vary exercises to prevent plateaus and maintain engagement\n");
        prompt.append("5. **IMPORTANT: Design a BALANCED, FULL-BODY program that works ALL major muscle groups**\n");
        prompt.append("   - While emphasizing the focus areas (").append(String.join(", ", params.getTargetMuscleGroups()))
              .append("), ensure ALL muscle groups receive adequate training\n");
        prompt.append("   - Include exercises for: chest, back, shoulders, legs (quads, hamstrings, glutes), arms (biceps, triceps), core\n");
        prompt.append("   - Avoid muscle imbalances by training opposing muscle groups (push/pull, anterior/posterior)\n");
        prompt.append("   - Distribute volume appropriately across the entire body throughout the week\n");
        prompt.append("6. Include adequate rest and recovery between similar muscle groups\n");
        prompt.append("7. Each workout should have a clear focus but still maintain full-body balance over the week\n");
        prompt.append("   - Example split patterns: Upper/Lower, Push/Pull/Legs, Full Body, etc.\n\n");
        
        prompt.append("Generate the training plan in the following JSON format:\n");
        prompt.append("{\n");
        prompt.append("  \"planSummary\": \"Brief overview of the training plan structure\",\n");
        prompt.append("  \"weeklySchedule\": \"Description of typical weekly structure (e.g., Mon/Wed/Fri or Push/Pull/Legs)\",\n");
        prompt.append("  \"workouts\": [\n");
        prompt.append("    {\n");
        prompt.append("      \"weekNumber\": 1,\n");
        prompt.append("      \"dayOfWeek\": \"MONDAY or TUESDAY or WEDNESDAY or THURSDAY or FRIDAY or SATURDAY or SUNDAY\",\n");
        prompt.append("      \"workoutName\": \"Descriptive name (e.g., Upper Body Push - Week 1)\",\n");
        prompt.append("      \"workoutDescription\": \"Brief description of workout focus\",\n");
        prompt.append("      \"notes\": \"Important coaching notes for this session\",\n");
        prompt.append("      \"exercises\": [\n");
        prompt.append("        {\n");
        prompt.append("          \"exerciseName\": \"Name of exercise\",\n");
        prompt.append("          \"exerciseDescription\": \"Brief description or form cues\",\n");
        prompt.append("          \"exerciseCategory\": \"(CRITICAL: MUST be ONE of: [\"").append(validCategories).append("\"])\",\n");
//        prompt.append("          \"exerciseCategory\": \"STRENGTH or CARDIO or FLEXIBILITY or PLYOMETRIC or OLYMPIC_LIFTING\",\n");
        prompt.append("          \"targetMuscles\": [\"CHEST\", \"TRICEPS\", \"BICEPS\", \"BACK\", \"CALVES\", \"SHOULDERS\", \"GLUTES\", \"QUADS\", \"CORE\", \"FULL_BODY\"],\n");
        prompt.append("          \"equipment\": \"Equipment needed\",\n");
        prompt.append("          \"sets\": 3,\n");
        prompt.append("          \"reps\": 12,\n");
        prompt.append("          \"durationSeconds\": 0,\n");
        prompt.append("          \"restSeconds\": 60,\n");
        prompt.append("          \"notes\": \"Exercise-specific notes or progressions\"\n");
        prompt.append("        }\n");
        prompt.append("      ]\n");
        prompt.append("    }\n");
        prompt.append("  ]\n");
        prompt.append("}\n\n");
        prompt.append("IMPORTANT: \n");
        prompt.append("- Generate EXACTLY ").append(params.getTotalWorkouts()).append(" workouts\n");
        prompt.append("- Distribute them evenly: ").append(params.getWeeklyFrequency())
              .append(" workouts per week for ").append(params.getPlanDurationWeeks()).append(" weeks\n");
        prompt.append("- Use progressive overload (increase sets, reps, or intensity across weeks)\n");
        prompt.append("- **CRITICAL: Create a BALANCED program that trains ALL major muscle groups, not just the focus areas**\n");
        prompt.append("- Ensure proper volume distribution across chest, back, shoulders, legs, arms, and core throughout the week\n");
        prompt.append("- Provide ONLY the JSON output, no additional text or markdown formatting.\n");
        
        return prompt.toString();
    }

    /**
     * Parses the JSON response into a list of Workout objects
     */
    private List<Workout> parseTrainingPlanFromJson(String json, WorkoutParameters params) throws Exception {
        JsonNode rootNode = objectMapper.readTree(json);
        List<Workout> workouts = new ArrayList<>();
        
        JsonNode workoutsNode = rootNode.get("workouts");
        if (workoutsNode != null && workoutsNode.isArray()) {
            for (JsonNode workoutNode : workoutsNode) {
                Workout workout = parseWorkout(workoutNode, params);
                workouts.add(workout);
            }
        }
        
        return workouts;
    }

    /**
     * Parses a single workout from JSON
     */
    private Workout parseWorkout(JsonNode workoutNode, WorkoutParameters params) throws Exception {
        int weekNumber = workoutNode.get("weekNumber").asInt();
        String dayOfWeekStr = workoutNode.get("dayOfWeek").asText();
        String workoutName = workoutNode.get("workoutName").asText();
        
        // Calculate the scheduled date based on week number and day of week
        LocalDate scheduledDate = calculateScheduledDate(params.getStartDate(), weekNumber, dayOfWeekStr);
        
        Workout workout = new Workout(workoutName, scheduledDate);
        workout.setDescription(workoutNode.get("workoutDescription").asText());
        workout.setNotes(workoutNode.get("notes").asText());
        workout.setEstimatedDurationMinutes(params.getSessionDurationMinutes());
        
        JsonNode exercisesNode = workoutNode.get("exercises");
        if (exercisesNode != null && exercisesNode.isArray()) {
            for (JsonNode exerciseNode : exercisesNode) {
                WorkoutExercise workoutExercise = parseWorkoutExercise(exerciseNode);
                workout.addExercise(workoutExercise);
            }
        }
        
        return workout;
    }

    /**
     * Calculates the scheduled date for a workout based on week number and day of week
     */
    private LocalDate calculateScheduledDate(LocalDate startDate, int weekNumber, String dayOfWeekStr) {
        DayOfWeek targetDay = DayOfWeek.valueOf(dayOfWeekStr.trim().toUpperCase());
        
        // Start of the target week (week 1 = first week, week 2 = second week, etc.)
        LocalDate weekStart = startDate.plusWeeks(weekNumber - 1);
        
        // Find the target day in that week
        DayOfWeek currentDay = weekStart.getDayOfWeek();
        int daysToAdd = targetDay.getValue() - currentDay.getValue();
        if (daysToAdd < 0) {
            daysToAdd += 7; // Move to next week if the day has already passed
        }
        
        return weekStart.plusDays(daysToAdd);
    }

    /**
     * Parses a single exercise from JSON
     */
    private WorkoutExercise parseWorkoutExercise(JsonNode exerciseNode) throws Exception {
        String exerciseName = exerciseNode.get("exerciseName").asText();
        String exerciseDescription = exerciseNode.get("exerciseDescription").asText();
        ExerciseCategory category = ExerciseCategory.valueOf(exerciseNode.get("exerciseCategory").asText());
        
        // Check if exercise already exists in library by name
        Exercise exercise = exerciseLibrary.getExerciseByName(exerciseName);

        if (exercise == null) {
            // Exercise doesn't exist, create new one
            exercise = new Exercise(exerciseName, exerciseDescription, category);
            
            // Add target muscles
            JsonNode targetMusclesNode = exerciseNode.get("targetMuscles");
            if (targetMusclesNode != null && targetMusclesNode.isArray()) {
                for (JsonNode muscleNode : targetMusclesNode) {
                    try {
                        MuscleGroup muscle = MuscleGroup.valueOf(muscleNode.asText());
                        exercise.addTargetMuscle(muscle);
                    } catch (IllegalArgumentException e) {
                        // Skip invalid muscle groups
                    }
                }
            }
            
            // Set equipment
            if (exerciseNode.has("equipment")) {
                exercise.setEquipment(exerciseNode.get("equipment").asText());
            }
            
            // Add to library
            exerciseLibrary.addExercise(exercise);
        }
        
        // Get sets and reps (required for WorkoutExercise constructor)
        int sets = exerciseNode.has("sets") ? exerciseNode.get("sets").asInt() : 3;
        int reps = exerciseNode.has("reps") ? exerciseNode.get("reps").asInt() : 10;
        
        // Create WorkoutExercise with exerciseId (Exercise's UUID)
        WorkoutExercise workoutExercise = new WorkoutExercise(exercise.getId(), sets, reps);
        
        // Set additional workout-specific parameters
        if (exerciseNode.has("durationSeconds")) {
            workoutExercise.setDurationSeconds(exerciseNode.get("durationSeconds").asInt());
        }
        if (exerciseNode.has("restSeconds")) {
            workoutExercise.setRestSeconds(exerciseNode.get("restSeconds").asInt());
        }
        if (exerciseNode.has("notes")) {
            workoutExercise.setNotes(exerciseNode.get("notes").asText());
        }
        
        return workoutExercise;
    }

   // /**
   //  * Example usage
   //  */
   // public static void main(String[] args) {
   //     AITrainingPlan planner = null;
   //     try {
   //         ExerciseLibrary library = new ExerciseLibrary();
   //         planner = new AITrainingPlan(null, library);
   //         
   //         WorkoutParameters params = new WorkoutParameters.Builder()
   //                 .fitnessLevel("intermediate")
   //                 .goal("hypertrophy")
   //                 .targetMuscleGroups(Arrays.asList("CHEST", "BACK", "LEGS", "SHOULDERS", "ARMS"))
   //                 .sessionDurationMinutes(60)
   //                 .availableEquipment(Arrays.asList("barbell", "dumbbells", "bench", "pull-up bar"))
   //                 .startDate(LocalDate.now())
   //                 .weeklyFrequency(4) // 4 workouts per week
   //                 .planDurationWeeks(8) // 8-week program
   //                 .additionalNotes("Focus on progressive overload. Include both compound and isolation movements.")
   //                 .build();
   //         
   //         System.out.println("Generating " + params.getTotalWorkouts() + " workouts...");
   //         List<Workout> trainingPlan = planner.generateTrainingPlan(params);
   //         
   //         System.out.println("\nGenerated Training Plan:");
   //         System.out.println("Total Workouts: " + trainingPlan.size());
   //         System.out.println("Duration: " + params.getStartDate() + " to " + params.getEndDate());
   //         System.out.println("\nWorkout Schedule:");
   //         
   //         for (Workout workout : trainingPlan) {
   //             System.out.println("- " + workout.getScheduledDate() + ": " + workout.getName() 
   //                 + " (" + workout.getExercises().size() + " exercises)");
   //         }
   //         
   //     } catch (IllegalStateException e) {
   //         System.err.println("Error: " + e.getMessage());
   //         System.err.println("Please set GOOGLE_API_KEY environment variable before running.");
   //     } catch (Exception e) {
   //         e.printStackTrace();
   //     } finally {
   //         if (planner != null) {
   //             try {
   //                 planner.close();
   //             } catch (Exception e) {
   //                 e.printStackTrace();
   //             }
   //         }
   //     }
   // }
}
