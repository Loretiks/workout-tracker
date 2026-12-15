package ru.dvgups.workout.io;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import ru.dvgups.workout.model.Workout;

public final class WorkoutReader {
  private static final Logger LOG = Logger.getLogger(WorkoutReader.class.getName());

  private WorkoutReader() {}

  public static ReadResult read(Path file) throws IOException {
    List<Workout> workouts = new ArrayList<>();
    List<WorkoutFormatException> errors = new ArrayList<>();
    try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
      String line;
      int lineNumber = 0;
      while ((line = reader.readLine()) != null) {
        lineNumber++;
        if (WorkoutParser.isSkippable(line)) {
          continue;
        }
        try {
          workouts.add(WorkoutParser.parse(line, lineNumber));
        } catch (WorkoutFormatException e) {
          LOG.warning("Пропуск: " + e.getMessage() + " — «" + line + "»");
          errors.add(e);
        }
      }
    }
    LOG.info(
        "Прочитано " + workouts.size() + " записей из " + file + ", пропущено " + errors.size());
    return new ReadResult(workouts, errors);
  }
}
