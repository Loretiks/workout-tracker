package ru.dvgups.workout.report;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Optional;
import ru.dvgups.workout.model.ExerciseStats;
import ru.dvgups.workout.model.Period;
import ru.dvgups.workout.service.WorkoutAnalytics;

public final class ReportBuilder {
  private static final String NL = System.lineSeparator();

  private ReportBuilder() {}

  public static String build(ReportData data) {
    StringBuilder sb = new StringBuilder();
    List<ExerciseStats> stats = data.stats();
    sb.append("ОТЧЁТ ТРЕКЕРА ТРЕНИРОВОК").append(NL);
    sb.append("Входной файл: ").append(data.input()).append(NL);
    sb.append("Записей: ")
        .append(data.records())
        .append(", пропущено битых строк: ")
        .append(data.skipped())
        .append(NL);
    sb.append("Период: ")
        .append(data.period())
        .append("; упражнений: ")
        .append(stats.size())
        .append("; потоков в пуле: ")
        .append(data.threads())
        .append(NL);
    sb.append("Проверка: параллельный результат совпадает с последовательным — ")
        .append(data.verified() ? "да" : "НЕТ")
        .append(NL)
        .append(NL);

    sb.append("1. Суммарный тоннаж за период: ")
        .append(kg(WorkoutAnalytics.totalPeriodVolume(stats)))
        .append(" кг")
        .append(NL)
        .append(NL);

    List<ExerciseStats> top = WorkoutAnalytics.topByPeriodVolume(stats, data.top());
    sb.append("2. Топ-").append(data.top()).append(" упражнений по объёму за период:").append(NL);
    for (int i = 0; i < top.size(); i++) {
      sb.append(
          String.format(
              Locale.ROOT,
              "   %d) %-26s %12s кг%n",
              i + 1,
              top.get(i).exercise(),
              kg(top.get(i).periodVolume())));
    }
    if (top.isEmpty()) {
      sb.append("   за период тренировок нет").append(NL);
    }
    sb.append(NL);

    appendProgress(sb, stats, data.exercise(), data.period());

    sb.append("4. Сводка по упражнениям:").append(NL);
    sb.append(
        String.format(
            Locale.ROOT,
            "   %-26s %10s %14s %14s %10s%n",
            "Упражнение",
            "Трениров.",
            "Объём, кг",
            "За период",
            "Макс., кг"));
    for (ExerciseStats s : stats) {
      sb.append(
          String.format(
              Locale.ROOT,
              "   %-26s %10d %14s %14s %10.1f%n",
              s.exercise(),
              s.sessions(),
              kg(s.totalVolume()),
              kg(s.periodVolume()),
              s.maxWeight()));
    }
    return sb.toString();
  }

  private static void appendProgress(
      StringBuilder sb, List<ExerciseStats> stats, String exercise, Period period) {
    Optional<ExerciseStats> found =
        stats.stream().filter(s -> s.exercise().equalsIgnoreCase(exercise)).findFirst();
    sb.append("3. Прогресс «")
        .append(exercise)
        .append("» за период (макс. вес по датам):")
        .append(NL);
    if (found.isEmpty()) {
      sb.append("   упражнение не найдено; есть: ")
          .append(stats.stream().map(ExerciseStats::exercise).toList())
          .append(NL)
          .append(NL);
      return;
    }
    ExerciseStats s = found.get();
    NavigableMap<LocalDate, Double> inPeriod =
        s.progress().subMap(period.from(), true, period.to(), true);
    for (Map.Entry<LocalDate, Double> e : inPeriod.entrySet()) {
      sb.append(String.format(Locale.ROOT, "   %s %8.1f кг%n", e.getKey(), e.getValue()));
    }
    if (inPeriod.size() >= 2) {
      double first = inPeriod.firstEntry().getValue();
      double last = inPeriod.lastEntry().getValue();
      sb.append(
          String.format(
              Locale.ROOT,
              "   Изменение: %.1f → %.1f кг (%+.1f кг, %+.1f %%)%n",
              first,
              last,
              last - first,
              first == 0 ? 0 : (last - first) / first * 100));
    } else if (inPeriod.isEmpty()) {
      sb.append("   за период тренировок нет").append(NL);
    }
    sb.append(
        String.format(
            Locale.ROOT,
            "   Рекорд за всё время: %.1f кг (%s)%n%n",
            s.maxWeight(),
            s.maxWeightDate()));
  }

  static String kg(double value) {
    return String.format(Locale.ROOT, "%,.0f", value).replace(',', ' ');
  }
}
