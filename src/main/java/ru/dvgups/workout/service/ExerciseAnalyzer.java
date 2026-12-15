package ru.dvgups.workout.service;

import java.time.LocalDate;
import java.util.List;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.concurrent.Callable;
import ru.dvgups.workout.model.ExerciseStats;
import ru.dvgups.workout.model.Period;
import ru.dvgups.workout.model.Workout;

public class ExerciseAnalyzer implements Callable<ExerciseStats> {
  private final String exercise;
  private final List<Workout> workouts;
  private final Period period;

  public ExerciseAnalyzer(String exercise, List<Workout> workouts, Period period) {
    this.exercise = exercise;
    this.workouts = List.copyOf(workouts);
    this.period = period;
  }

  @Override
  public ExerciseStats call() {
    double totalVolume = 0;
    double periodVolume = 0;
    double maxWeight = 0;
    LocalDate maxWeightDate = null;
    NavigableMap<LocalDate, Double> progress = new TreeMap<>();
    for (Workout w : workouts) {
      totalVolume += w.volume();
      if (period.contains(w.date())) {
        periodVolume += w.volume();
      }
      progress.merge(w.date(), w.weight(), Math::max);
      if (maxWeightDate == null || w.weight() > maxWeight) {
        maxWeight = w.weight();
        maxWeightDate = w.date();
      }
    }
    return new ExerciseStats(
        exercise, progress.size(), totalVolume, periodVolume, maxWeight, maxWeightDate, progress);
  }
}
