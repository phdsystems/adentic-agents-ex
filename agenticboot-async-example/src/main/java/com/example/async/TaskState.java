package com.example.async;

/** Task execution state. */
public enum TaskState {
  QUEUED,
  RUNNING,
  COMPLETED,
  FAILED,
  CANCELLED
}
