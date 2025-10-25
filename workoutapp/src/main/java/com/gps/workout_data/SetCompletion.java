package workout_data;

import java.time.LocalDateTime;

public class SetCompletion extends Jsonable {
    private int setNumber;
    private int repsCompleted;
    private double weightUsed;
    private LocalDateTime completedAt;

    public SetCompletion() {}
    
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
