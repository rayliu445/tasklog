package com.company.tasklog.listener;

import com.company.tasklog.event.TaskCompletedEvent;
import org.springframework.core.annotation.Order;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class TaskNotifyListener {

    @EventListener
    @Order(2)
    public void onCompleted(TaskCompletedEvent event) {
        // Reserved extension point for in-app or WebSocket notifications.
    }
}
