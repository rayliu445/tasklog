package com.company.tasklog.core;

import com.company.tasklog.client.TaskCenterFeignClient;
import com.company.tasklog.context.ExportContext;
import com.company.tasklog.context.UserContextExtractor;
import com.company.tasklog.dto.TaskCreateReq;
import com.company.tasklog.event.TaskCompletedEvent;
import com.company.tasklog.event.TaskFailedEvent;
import com.company.tasklog.event.TaskStartedEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.Map;

@Component
public class TaskEventPublisher {

    private final TaskCenterFeignClient feignClient;
    private final UserContextExtractor userContextExtractor;
    private final ApplicationEventPublisher eventPublisher;

    public TaskEventPublisher(TaskCenterFeignClient feignClient,
                              UserContextExtractor userContextExtractor,
                              ApplicationEventPublisher eventPublisher) {
        this.feignClient = feignClient;
        this.userContextExtractor = userContextExtractor;
        this.eventPublisher = eventPublisher;
    }

    public String initTask(String bizType, String taskName, Map<String, Object> queryParams) {
        ExportContext context = userContextExtractor.extract(bizType, taskName, queryParams);
        TaskCreateReq req = new TaskCreateReq();
        req.setUserId(context.getUserId());
        req.setUserName(context.getUserName());
        req.setBizType(bizType);
        req.setTaskName(taskName);
        req.setQueryParams(queryParams);
        req.setClientIp(context.getClientIp());
        req.setUserAgent(context.getUserAgent());
        return feignClient.createTask(req);
    }

    public void publishStarted(String taskNo, String bizType) {
        eventPublisher.publishEvent(new TaskStartedEvent(taskNo, bizType, null, null));
    }

    public void publishCompleted(String taskNo, String bizType, File tempFile, int totalRows, long startTime) {
        eventPublisher.publishEvent(new TaskCompletedEvent(taskNo, bizType, null, tempFile, totalRows, startTime));
    }

    public void publishFailed(String taskNo, String bizType, Throwable exception, long startTime) {
        String stack = stackTrace(exception, 8000);
        eventPublisher.publishEvent(new TaskFailedEvent(taskNo, bizType, null, exception, startTime, stack));
    }

    private String stackTrace(Throwable throwable, int maxLength) {
        if (throwable == null) {
            return null;
        }
        StringBuilder builder = new StringBuilder();
        builder.append(throwable).append('\n');
        for (StackTraceElement element : throwable.getStackTrace()) {
            builder.append("\tat ").append(element).append('\n');
            if (builder.length() >= maxLength) {
                break;
            }
        }
        String result = builder.toString();
        return result.length() > maxLength ? result.substring(0, maxLength) : result;
    }
}
