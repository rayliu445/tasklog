package com.company.tasklog.event;

public class TaskFailedEvent extends BaseTaskEvent {
    private final Throwable exception;
    private final long startTime;
    private final long durationMs;
    private final String errorStack;

    public TaskFailedEvent(String taskNo, String bizType, Long userId, Throwable exception, long startTime, String errorStack) {
        super(taskNo, bizType, userId);
        this.exception = exception;
        this.startTime = startTime;
        this.durationMs = System.currentTimeMillis() - startTime;
        this.errorStack = errorStack;
    }

    public Throwable getException() {
        return exception;
    }

    public long getStartTime() {
        return startTime;
    }

    public long getDurationMs() {
        return durationMs;
    }

    public String getErrorStack() {
        return errorStack;
    }
}
