package ru.dvgups.workout.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import ru.dvgups.workout.model.ExerciseStats;
import ru.dvgups.workout.model.Period;
import ru.dvgups.workout.model.Workout;

public final class WorkoutAnalytics {
  private static final Logger LOG = Logger.getLogger(WorkoutAnalytics.class.getName());

  private WorkoutAnalytics() {}

  public static Map<String, List<Workout>> groupByExercise(List<Workout> workouts) {
    return workouts.stream()
        .collect(Collectors.groupingBy(Workout::exercise, TreeMap::new, Collectors.toList()));
  }

  public static List<ExerciseStats> analyzeSequential(List<Workout> workouts, Period period) {
    List<ExerciseStats> result = new ArrayList<>();
    groupByExercise(workouts)
        .forEach(
            (exercise, list) -> result.add(new ExerciseAnalyzer(exercise, list, period).call()));
    return result;
  }

  public static List<ExerciseStats> analyzeParallel(
      List<Workout> workouts, Period period, int threads) throws InterruptedException {
    List<Callable<ExerciseStats>> tasks = new ArrayList<>();
    groupByExercise(workouts)
        .forEach((exercise, list) -> tasks.add(new ExerciseAnalyzer(exercise, list, period)));
    LOG.info("Запуск " + tasks.size() + " задач в пуле из " + threads + " потоков");
    List<ExerciseStats> result = new ArrayList<>();
    try (ExecutorService pool = Executors.newFixedThreadPool(threads)) {
      List<Future<ExerciseStats>> futures = pool.invokeAll(tasks);
      for (Future<ExerciseStats> future : futures) {
        try {
          result.add(future.get());
        } catch (ExecutionException e) {
          LOG.log(Level.SEVERE, "Сбой при расчёте упражнения", e.getCause());
        }
      }
    }
    LOG.info("Параллельный расчёт завершён: " + result.size() + " упражнений");
    return result;
  }

  public static double totalPeriodVolume(List<ExerciseStats> stats) {
    return stats.stream().mapToDouble(ExerciseStats::periodVolume).sum();
  }

  public static List<ExerciseStats> topByPeriodVolume(List<ExerciseStats> stats, int limit) {
    return stats.stream()
        .filter(s -> s.periodVolume() > 0)
        .sorted(Comparator.comparingDouble(ExerciseStats::periodVolume).reversed())
        .limit(limit)
        .toList();
  }
}
