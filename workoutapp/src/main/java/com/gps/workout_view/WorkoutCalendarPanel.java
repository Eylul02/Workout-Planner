package com.gps.workout_view;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import com.gps.workout_controller.*;

public class WorkoutCalendarPanel {
    private static final String[] DAYS = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
    private static final int HOURS = 24;
    private final WorkoutCalendarController workoutCalendarController;

    public WorkoutCalendarPanel(WorkoutCalendarController workoutCalendarController) {
      this.workoutCalendarController = workoutCalendarController;
    }
}
