package com.company.tasklog.listener;

import com.company.tasklog.event.TaskCompletedEvent;
import com.company.tasklog.event.TaskFailedEvent;
import org.springframework.core.annotation.Order;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.io.File;

@Component
public class TempFileCleanListener {

    @EventListener
    @Order(99)
    public void onCompleted(TaskCompletedEvent event) {
        delete(event.getTempFile());
    }

    @EventListener
    @Order(99)
    public void onFailed(TaskFailedEvent event) {
        // Failed events do not carry a temp file in this implementation.
    }

    private void delete(File file) {
        if (file != null && file.exists() && !file.delete()) {
            file.deleteOnExit();
        }
    }
}
