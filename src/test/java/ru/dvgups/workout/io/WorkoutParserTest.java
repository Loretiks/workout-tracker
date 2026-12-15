package ru.dvgups.workout.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import ru.dvgups.workout.model.Workout;

class WorkoutParserTest {

  @Test
  void parsesCorrectLine() throws WorkoutFormatException {
    Workout w = WorkoutParser.parse("2026-10-01; Жим лёжа ;4;8;87,5", 1);
    assertEquals(LocalDate.of(2026, 10, 1), w.date());
    assertEquals("Жим лёжа", w.exercise());
    assertEquals(4, w.sets());
    assertEquals(8, w.reps());
    assertEquals(87.5, w.weight());
    assertEquals(2800.0, w.volume());
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "2026-10-07;Жим лёжа;4;8",
        "2026-10-14;Приседания;четыре;8;80",
        "2026-13-02;Жим стоя;4;8;40",
        "2026-10-21;;4;8;60",
        "2026-10-28;Становая тяга;3;5;-100",
        "2026-10-28;Становая тяга;0;5;100",
        "2026-11-04;Жим ногами;4;12;140;лишнее"
      })
  void rejectsBrokenLine(String line) {
    WorkoutFormatException e =
        assertThrows(WorkoutFormatException.class, () -> WorkoutParser.parse(line, 7));
    assertEquals(7, e.getLineNumber());
    assertTrue(e.getMessage().startsWith("строка 7:"));
  }

  @Test
  void skipsCommentsAndBlankLines() {
    assertTrue(WorkoutParser.isSkippable("# date;exercise;sets;reps;weight"));
    assertTrue(WorkoutParser.isSkippable("   "));
    assertFalse(WorkoutParser.isSkippable("2026-10-01;Жим лёжа;4;8;80"));
  }
}
