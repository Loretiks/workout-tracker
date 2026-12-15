package ru.dvgups.workout.model;

import java.time.LocalDate;
import java.util.Objects;

public record Workout(LocalDate date, String exercise, int sets, int reps, double weight) {

  public Workout {
    Objects.requireNonNull(date, "date");
    if (exercise == null || exercise.isBlank()) {
      throw new IllegalArgumentException("название упражнения не может быть пустым");
    }
    if (sets <= 0 || reps <= 0) {
      throw new IllegalArgumentException("подходы и повторения должны быть больше нуля");
    }
    if (weight < 0) {
      throw new IllegalArgumentException("вес не может быть отрицательным");
    }
    exercise = exercise.strip();
  }

  public double volume() {
    return sets * reps * weight;
  }
}
