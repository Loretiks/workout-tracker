package ru.dvgups.workout.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class OptionsTest {

  @Test
  void parsesAllOptions() {
    Options o =
        Options.parse(
            new String[] {
              "--input",
              "a.csv",
              "--from",
              "2026-10-01",
              "--to",
              "2026-10-31",
              "--exercise",
              "Приседания",
              "--top",
              "5",
              "--threads",
              "2",
              "--output",
              "r.txt"
            });
    assertEquals(Path.of("a.csv"), o.input());
    assertEquals(LocalDate.of(2026, 10, 1), o.from());
    assertEquals(LocalDate.of(2026, 10, 31), o.to());
    assertEquals("Приседания", o.exercise());
    assertEquals(5, o.top());
    assertEquals(2, o.threads());
    assertEquals(Path.of("r.txt"), o.output());
  }

  @Test
  void rejectsWrongValues() {
    assertThrows(IllegalArgumentException.class, () -> Options.parse(new String[] {"--top", "0"}));
    assertThrows(
        IllegalArgumentException.class, () -> Options.parse(new String[] {"--from", "01.10.2026"}));
    assertThrows(IllegalArgumentException.class, () -> Options.parse(new String[] {"--size", "1"}));
    assertThrows(IllegalArgumentException.class, () -> Options.parse(new String[] {"--input"}));
  }
}
