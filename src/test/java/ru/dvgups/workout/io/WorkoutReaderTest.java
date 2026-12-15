package ru.dvgups.workout.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class WorkoutReaderTest {

  @TempDir Path dir;

  @Test
  void readsValidLinesAndSkipsBroken() throws IOException {
    Path file = dir.resolve("w.csv");
    Files.writeString(
        file,
        String.join(
            "\n",
            "# комментарий",
            "2026-10-01;Жим лёжа;4;8;80",
            "2026-10-01;Приседания;четыре;8;80",
            "",
            "2026-10-03;Приседания;4;8;90",
            "2026-10-05;Жим лёжа;4"),
        StandardCharsets.UTF_8);

    ReadResult result = WorkoutReader.read(file);

    assertEquals(2, result.workouts().size());
    assertEquals(2, result.errors().size());
    assertEquals(3, result.errors().get(0).getLineNumber());
    assertEquals(6, result.errors().get(1).getLineNumber());
  }

  @Test
  void missingFileThrows() {
    assertThrows(NoSuchFileException.class, () -> WorkoutReader.read(dir.resolve("nope.csv")));
  }
}
