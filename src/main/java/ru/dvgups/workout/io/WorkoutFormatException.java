package ru.dvgups.workout.io;

public class WorkoutFormatException extends Exception {
  private static final long serialVersionUID = 1L;

  private final int lineNumber;

  public WorkoutFormatException(int lineNumber, String message, Throwable cause) {
    super("строка " + lineNumber + ": " + message, cause);
    this.lineNumber = lineNumber;
  }

  public int getLineNumber() {
    return lineNumber;
  }
}
