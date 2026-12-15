package ru.dvgups.workout.model;

import java.time.LocalDate;
import java.util.Collections;
import java.util.NavigableMap;
import java.util.TreeMap;

public record ExerciseStats(
    String exercise,
    int sessions,
    double totalVolume,
    double periodVolume,
    double maxWeight,
    LocalDate maxWeightDate,
    NavigableMap<LocalDate, Double> progress) {

  public ExerciseStats {
    progress = Collections.unmodifiableNavigableMap(new TreeMap<>(progress));
  }
}
