package com.gps.workout_controller;

import com.gps.workout_data.User;
import com.gps.workout_data.Workout;
import com.gps.workout_data.WorkoutCalendar;
import com.gps.workout_data.WorkoutStatus;
import javafx.application.Platform;
import javafx.scene.control.Alert;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.time.format.DateTimeFormatter;

/**
 * Handles the logic for checking and triggering workout notifications.
 * Due to JavaFX environment limitations, this only MOCKS OS-level notifications.
 */
public class NotificationService {

    private final WorkoutCalendar workoutCalendar;
    // User is needed to read notification preferences
    private User currentUser;

    public NotificationService(WorkoutCalendar workoutCalendar) {
        this.workoutCalendar = workoutCalendar;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    /**
     * Checks for upcoming workouts and "sends" notifications if the current time
     * is within the reminder window.
     * This method is designed to be run periodically or upon app launch (Criteria 5).
     */
    public void checkAndTriggerNotifications() {
        if (currentUser == null || !currentUser.isNotificationsEnabled()) {
            System.out.println("Notifications are disabled or user is not logged in. Skipping check.");
            return;
        }

        System.out.println("Checking for upcoming workouts...");

        int reminderMinutes = currentUser.getNotificationReminderMinutes();
        LocalDateTime now = LocalDateTime.now();

        List<Workout> todaysWorkouts = workoutCalendar.getWorkoutsForDate(now.toLocalDate());

        int triggeredCount = 0;

        for (Workout workout : todaysWorkouts) {
            // Check only scheduled workouts (Criteria 2)
            if (workout.getStatus() != WorkoutStatus.SCHEDULED || workout.getScheduledTime() == null) {
                continue;
            }

            LocalDateTime scheduledDateTime = LocalDateTime.of(
                    workout.getScheduledDate(),
                    workout.getScheduledTime()
            );

            long minutesUntilWorkout = now.until(scheduledDateTime, ChronoUnit.MINUTES);

            // Trigger if the workout is soon (within the reminder window) and hasn't passed
            if (minutesUntilWorkout > 0 && minutesUntilWorkout <= reminderMinutes) {
                triggerNotification(workout, minutesUntilWorkout);
                triggeredCount++;
            }
            // Criteria 4: The loop naturally handles multiple workouts on the same day.
        }

        if (triggeredCount > 0) {
            System.out.println("Successfully triggered " + triggeredCount + " workout notification(s).");
        } else {
            System.out.println("No immediate workouts found within the " + reminderMinutes + " minute window.");
        }
    }

    /**
     * Mocks the OS notification popup using a simple JavaFX Alert.
     * Implements Criteria 2, 3, and 6.
     */
    private void triggerNotification(Workout workout, long minutesUntil) {
        // Must run on the JavaFX thread
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Workout Reminder");

            String scheduledTimeStr = workout.getScheduledTime() != null
                    ? workout.getScheduledTime().format(DateTimeFormatter.ofPattern("HH:mm"))
                    : "an unspecified time";

            // Criteria 2: Notification includes workout name and scheduled time
            alert.setHeaderText(String.format("Upcoming Workout: %s", workout.getName()));

            // Criteria 6: Display sound/vibration status
            alert.setContentText(String.format("Your workout is scheduled for %s (in %d minutes).\n(Sound: %s, Vibration: %s)",
                    scheduledTimeStr,
                    minutesUntil,
                    currentUser.isNotificationSoundEnabled() ? "ON" : "OFF",
                    currentUser.isVibrationEnabled() ? "ON" : "OFF"));

            // Criteria 3: User can dismiss, and the alert disappears after being clicked/closed.
            alert.showAndWait();
        });
    }
}