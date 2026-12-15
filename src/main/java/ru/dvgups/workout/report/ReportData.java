package ru.dvgups.workout.report;

import java.nio.file.Path;
import java.util.List;
import ru.dvgups.workout.model.ExerciseStats;
import ru.dvgups.workout.model.Period;

public record ReportData(
    Path input,
    int records,
    int skipped,
    Period period,
    int threads,
    boolean verified,
    List<ExerciseStats> stats,
    String exercise,
    int top) {}
