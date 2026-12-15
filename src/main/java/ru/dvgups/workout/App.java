package ru.dvgups.workout;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.LogManager;
import java.util.logging.Logger;
import ru.dvgups.workout.cli.Options;
import ru.dvgups.workout.io.ReadResult;
import ru.dvgups.workout.io.WorkoutReader;
import ru.dvgups.workout.model.ExerciseStats;
import ru.dvgups.workout.model.Period;
import ru.dvgups.workout.model.Workout;
import ru.dvgups.workout.report.ReportBuilder;
import ru.dvgups.workout.report.ReportData;
import ru.dvgups.workout.report.ReportWriter;
import ru.dvgups.workout.service.WorkoutAnalytics;

public final class App {
  private static final Logger LOG = Logger.getLogger(App.class.getName());

  private App() {}

  public static void main(String[] args) {
    configureLogging();
    LOG.info("Старт трекера тренировок");
    try {
      run(Options.parse(args));
    } catch (IllegalArgumentException e) {
      LOG.severe("Неверные параметры: " + e.getMessage());
      System.out.println("Ошибка: " + e.getMessage());
      System.out.println(Options.USAGE);
    } catch (NoSuchFileException e) {
      LOG.severe("Файл не найден: " + e.getFile());
      System.out.println("Ошибка: файл не найден — " + e.getFile());
    } catch (IOException e) {
      LOG.log(Level.SEVERE, "Ошибка ввода-вывода", e);
      System.out.println("Ошибка ввода-вывода: " + e.getMessage());
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      LOG.log(Level.SEVERE, "Обработка прервана", e);
    }
    LOG.info("Завершение работы");
  }

  static void run(Options options) throws IOException, InterruptedException {
    ReadResult read = WorkoutReader.read(options.input());
    List<Workout> workouts = read.workouts();
    if (workouts.isEmpty()) {
      System.out.println("Во входном файле нет корректных записей.");
      return;
    }
    Period period = resolvePeriod(options, workouts);
    List<ExerciseStats> stats =
        WorkoutAnalytics.analyzeParallel(workouts, period, options.threads());
    boolean verified = stats.equals(WorkoutAnalytics.analyzeSequential(workouts, period));
    String report =
        ReportBuilder.build(
            new ReportData(
                options.input(),
                workouts.size(),
                read.errors().size(),
                period,
                options.threads(),
                verified,
                stats,
                options.exercise(),
                options.top()));
    System.out.print(report);
    ReportWriter.write(options.output(), report);
    System.out.println("Отчёт сохранён в " + options.output());
    LOG.info("Отчёт записан в " + options.output());
  }

  static Period resolvePeriod(Options options, List<Workout> workouts) {
    LocalDate first = workouts.stream().map(Workout::date).min(Comparator.naturalOrder()).get();
    LocalDate last = workouts.stream().map(Workout::date).max(Comparator.naturalOrder()).get();
    return new Period(
        options.from() != null ? options.from() : first,
        options.to() != null ? options.to() : last);
  }

  private static void configureLogging() {
    try (InputStream in = App.class.getResourceAsStream("/logging.properties")) {
      Files.createDirectories(Path.of("logs"));
      if (in != null) {
        LogManager.getLogManager().readConfiguration(in);
      }
    } catch (IOException e) {
      System.err.println("Не удалось настроить журнал: " + e.getMessage());
    }
  }
}
