package ru.dvgups.workout.io;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import ru.dvgups.workout.model.Workout;

public final class WorkoutParser {
  public static final String SEPARATOR = ";";
  private static final int FIELDS = 5;

  private WorkoutParser() {}

  public static Workout parse(String line, int lineNumber) throws WorkoutFormatException {
    String[] parts = line.split(SEPARATOR, -1);
    if (parts.length != FIELDS) {
      throw new WorkoutFormatException(
          lineNumber, "ожидалось " + FIELDS + " полей, найдено " + parts.length, null);
    }
    try {
      LocalDate date = LocalDate.parse(parts[0].strip());
      int sets = Integer.parseInt(parts[2].strip());
      int reps = Integer.parseInt(parts[3].strip());
      double weight = Double.parseDouble(parts[4].strip().replace(',', '.'));
      return new Workout(date, parts[1], sets, reps, weight);
    } catch (DateTimeParseException e) {
      throw new WorkoutFormatException(lineNumber, "неверная дата «" + parts[0] + "»", e);
    } catch (NumberFormatException e) {
      throw new WorkoutFormatException(lineNumber, "неверное число: " + e.getMessage(), e);
    } catch (IllegalArgumentException e) {
      throw new WorkoutFormatException(lineNumber, e.getMessage(), e);
    }
  }

  public static boolean isSkippable(String line) {
    String s = line.strip();
    return s.isEmpty() || s.startsWith("#");
  }
}
