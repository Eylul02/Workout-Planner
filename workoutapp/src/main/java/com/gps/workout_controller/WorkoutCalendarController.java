package com.gps.workout_controller;

import com.gps.workout_data.*;

public class WorkoutCalendarController {
  private final WorkoutCalendar workoutCalendar;
  
  public WorkoutCalendarController(String userId) {
    workoutCalendar = new WorkoutCalendar(userId);
  }

  // TODO
}
