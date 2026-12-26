package com.company.tasklog.event;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public abstract class BaseTaskEvent {
    private final String taskNo;
    private final String bizType;
    private final Long userId;
    private final LocalDateTime occurredAt;

    protected BaseTaskEvent(String taskNo, String bizType, Long userId) {
        this.taskNo = taskNo;
        this.bizType = bizType;
        this.userId = userId;
        this.occurredAt = LocalDateTime.now();
    }
}
