package ru.dvgups.workout.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import ru.dvgups.workout.model.ExerciseStats;
import ru.dvgups.workout.model.Period;
import ru.dvgups.workout.model.Workout;

class WorkoutAnalyticsTest {
  private static final LocalDate D1 = LocalDate.of(2026, 10, 1);
  private static final LocalDate D2 = LocalDate.of(2026, 10, 3);
  private static final LocalDate D3 = LocalDate.of(2026, 11, 2);

  private final List<Workout> data =
      List.of(
          new Workout(D1, "Жим лёжа", 4, 8, 80),
          new Workout(D1, "Жим лёжа", 2, 5, 90),
          new Workout(D2, "Приседания", 4, 8, 100),
          new Workout(D3, "Жим лёжа", 4, 8, 85),
          new Workout(D3, "Приседания", 5, 5, 110));

  private final Period october = new Period(LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31));

  @Test
  void computesVolumesAndProgressForExercise() {
    ExerciseStats bench =
        new ExerciseAnalyzer(
                "Жим лёжа",
                data.stream().filter(w -> w.exercise().equals("Жим лёжа")).toList(),
                october)
            .call();

    assertEquals(2, bench.sessions());
    assertEquals(2560 + 900 + 2720, bench.totalVolume());
    assertEquals(2560 + 900, bench.periodVolume());
    assertEquals(90.0, bench.progress().get(D1));
    assertEquals(85.0, bench.progress().get(D3));
    assertEquals(90.0, bench.maxWeight());
    assertEquals(D1, bench.maxWeightDate());
  }

  @Test
  void totalAndTopForPeriod() {
    List<ExerciseStats> stats = WorkoutAnalytics.analyzeSequential(data, october);

    assertEquals(2560 + 900 + 3200, WorkoutAnalytics.totalPeriodVolume(stats));
    List<ExerciseStats> top = WorkoutAnalytics.topByPeriodVolume(stats, 1);
    assertEquals(1, top.size());
    assertEquals("Жим лёжа", top.get(0).exercise());
  }

  @Test
  void parallelResultEqualsSequential() throws InterruptedException {
    List<Workout> many = new ArrayList<>();
    String[] names = {"A", "B", "C", "D", "E", "F", "G", "H"};
    for (int day = 0; day < 200; day++) {
      for (String name : names) {
        many.add(new Workout(D1.plusDays(day), name, 3, 10, 20 + day % 50));
      }
    }
    Period all = new Period(D1, D1.plusDays(199));

    List<ExerciseStats> sequential = WorkoutAnalytics.analyzeSequential(many, all);
    for (int threads : new int[] {1, 2, 4, 8}) {
      assertEquals(sequential, WorkoutAnalytics.analyzeParallel(many, all, threads));
    }
  }

  @Test
  void groupsByExerciseInAlphabeticalOrder() {
    assertEquals(
        List.of("Жим лёжа", "Приседания"),
        List.copyOf(WorkoutAnalytics.groupByExercise(data).keySet()));
    assertTrue(WorkoutAnalytics.topByPeriodVolume(List.of(), 3).isEmpty());
  }
}
