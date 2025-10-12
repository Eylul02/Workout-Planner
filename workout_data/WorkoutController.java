package workout_data;
import workout_data.User;
import workout_data.User.UserStatistics;
import workout_data.User.WorkoutCalendar;

public class WorkoutController {
	public static void main(String[] args) {
		ExerciseLibrary lib = new ExerciseLibrary();
		User user_jay = new User("111", "jay", lib);

		WorkoutCalendar wc = user_jay.getWorkoutCalender();
		wc.addWorkout(null);
		wc.saveToFile();
	}
};
