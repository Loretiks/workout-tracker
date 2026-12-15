package ru.dvgups.workout.io;

import java.util.List;
import ru.dvgups.workout.model.Workout;

public record ReadResult(List<Workout> workouts, List<WorkoutFormatException> errors) {

  public ReadResult {
    workouts = List.copyOf(workouts);
    errors = List.copyOf(errors);
  }
}
