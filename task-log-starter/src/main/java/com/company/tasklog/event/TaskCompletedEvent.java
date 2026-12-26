package com.company.tasklog.event;

import java.io.File;

public class TaskCompletedEvent extends BaseTaskEvent {
    private final File tempFile;
    private final int totalRows;
    private final long startTime;
    private final long durationMs;

    public TaskCompletedEvent(String taskNo, String bizType, Long userId, File tempFile, int totalRows, long startTime) {
        super(taskNo, bizType, userId);
        this.tempFile = tempFile;
        this.totalRows = totalRows;
        this.startTime = startTime;
        this.durationMs = System.currentTimeMillis() - startTime;
    }

    public File getTempFile() {
        return tempFile;
    }

    public int getTotalRows() {
        return totalRows;
    }

    public long getStartTime() {
        return startTime;
    }

    public long getDurationMs() {
        return durationMs;
    }
}
