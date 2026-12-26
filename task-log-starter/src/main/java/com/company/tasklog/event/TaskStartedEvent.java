package com.company.tasklog.event;

public class TaskStartedEvent extends BaseTaskEvent {
    private final String execNodeIp;

    public TaskStartedEvent(String taskNo, String bizType, Long userId, String execNodeIp) {
        super(taskNo, bizType, userId);
        this.execNodeIp = execNodeIp;
    }

    public String getExecNodeIp() {
        return execNodeIp;
    }
}
