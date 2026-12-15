package ru.dvgups.workout.cli;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public record Options(
    Path input,
    Path output,
    LocalDate from,
    LocalDate to,
    String exercise,
    int top,
    int threads) {

  public static final String USAGE =
      "Параметры: --input <файл> --output <файл> --from <гггг-мм-дд> --to <гггг-мм-дд>"
          + " --exercise <название> --top <N> --threads <N>";

  public static Options parse(String[] args) {
    Path input = Path.of("data", "workouts.csv");
    Path output = Path.of("out", "report.txt");
    LocalDate from = null;
    LocalDate to = null;
    String exercise = "Жим лёжа";
    int top = 3;
    int threads = Runtime.getRuntime().availableProcessors();
    for (int i = 0; i < args.length; i += 2) {
      if (i + 1 >= args.length) {
        throw new IllegalArgumentException("нет значения для параметра " + args[i]);
      }
      String value = args[i + 1];
      switch (args[i]) {
        case "--input" -> input = Path.of(value);
        case "--output" -> output = Path.of(value);
        case "--from" -> from = parseDate(value);
        case "--to" -> to = parseDate(value);
        case "--exercise" -> exercise = value;
        case "--top" -> top = parsePositive(args[i], value);
        case "--threads" -> threads = parsePositive(args[i], value);
        default -> throw new IllegalArgumentException("неизвестный параметр " + args[i]);
      }
    }
    return new Options(input, output, from, to, exercise, top, threads);
  }

  private static LocalDate parseDate(String value) {
    try {
      return LocalDate.parse(value);
    } catch (DateTimeParseException e) {
      throw new IllegalArgumentException("неверная дата «" + value + "», нужен формат гггг-мм-дд", e);
    }
  }

  private static int parsePositive(String name, String value) {
    try {
      int n = Integer.parseInt(value);
      if (n <= 0) {
        throw new IllegalArgumentException(name + " должен быть больше нуля");
      }
      return n;
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException(name + ": «" + value + "» не число", e);
    }
  }
}
