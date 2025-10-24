package workout_data;
import workout_data.JacksonSingleton;

// Base class for JSON serialization/deserialization
public class Jsonable {

    // Default constructor
    public Jsonable() {}

    // Constructor to create object from JSON string
    public Jsonable(String json) {
        try {
            // Populate 'this' object with JSON values
            JacksonSingleton.INSTANCE.readerForUpdating(this).readValue(json);
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize JSON", e);
        }
    }

    // Serialize object to JSON string
    public String toJson() {
        try {
            return JacksonSingleton.INSTANCE.writeValueAsString(this);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize to JSON", e);
        }
    }
}
