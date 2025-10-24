package workout_data;

import java.time.LocalDateTime;
import java.util.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.SerializationFeature;
import workout_data.Jsonable;

public class Exercise extends Jsonable {
    private String id;
    private String name;
    private String description;
    private ExerciseCategory category;
    private List<MuscleGroup> targetMuscles;
    private String equipment;
    private String imagePath;
    private LocalDateTime createdAt;

    public Exercise() {}

    public Exercise(String name, String description, ExerciseCategory category) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.description = description;
        this.category = category;
        this.createdAt = LocalDateTime.now();
    }
    
    public Exercise(String id, String name, String description, ExerciseCategory category) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.createdAt = LocalDateTime.now();
    }

    public Exercise(String id, String name, String description, ExerciseCategory category, List<MuscleGroup> targetMuscles) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.targetMuscles = targetMuscles;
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
    public void addTargetMuscle(MuscleGroup muscle) {
	    if(this.targetMuscles == null) {
		this.targetMuscles = new ArrayList<>();
	    }
	    this.targetMuscles.add(muscle);
    }
    public String getEquipment() { return equipment; }
    public void setEquipment(String equipment) { this.equipment = equipment; }
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
