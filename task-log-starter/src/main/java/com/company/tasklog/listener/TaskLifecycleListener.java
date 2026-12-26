package com.company.tasklog.listener;

import com.company.tasklog.client.TaskCenterFeignClient;
import com.company.tasklog.dto.TaskFailReq;
import com.company.tasklog.dto.TaskSuccessReq;
import com.company.tasklog.event.TaskCompletedEvent;
import com.company.tasklog.event.TaskFailedEvent;
import com.company.tasklog.event.TaskStartedEvent;
import com.company.tasklog.oss.OssStorageHelper;
import org.springframework.core.annotation.Order;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.net.InetAddress;

@Component
public class TaskLifecycleListener {

    private final TaskCenterFeignClient feignClient;
    private final OssStorageHelper ossStorageHelper;

    public TaskLifecycleListener(TaskCenterFeignClient feignClient, OssStorageHelper ossStorageHelper) {
        this.feignClient = feignClient;
        this.ossStorageHelper = ossStorageHelper;
    }

    @EventListener
    @Order(1)
    public void onStarted(TaskStartedEvent event) {
        String execNodeIp = event.getExecNodeIp();
        if (execNodeIp == null || execNodeIp.isBlank()) {
            try {
                execNodeIp = InetAddress.getLocalHost().getHostAddress();
            } catch (Exception e) {
                execNodeIp = "unknown";
            }
        }
        feignClient.markRunning(event.getTaskNo(), execNodeIp);
    }

    @EventListener
    @Order(1)
    public void onCompleted(TaskCompletedEvent event) {
        try {
            String fileKey = ossStorageHelper.upload(event.getTempFile(), event.getBizType());
            long fileSize = ossStorageHelper.fileSize(event.getTempFile());
            TaskSuccessReq req = new TaskSuccessReq();
            req.setFileKey(fileKey);
            req.setFileSize(fileSize);
            req.setTotalRows(event.getTotalRows());
            req.setDurationMs(event.getDurationMs());
            feignClient.markSuccess(event.getTaskNo(), req);
        } catch (Exception e) {
            TaskFailReq req = new TaskFailReq();
            req.setErrorMsg(truncate("OSS upload failed: " + e.getMessage(), 256));
            req.setErrorStack(stackTrace(e, 8000));
            req.setDurationMs(event.getDurationMs());
            req.setTotalRows(event.getTotalRows());
            feignClient.markFailed(event.getTaskNo(), req);
        }
    }

    @EventListener
    @Order(1)
    public void onFailed(TaskFailedEvent event) {
        TaskFailReq req = new TaskFailReq();
        String message = event.getException() == null ? "task failed" : event.getException().getMessage();
        req.setErrorMsg(truncate(message == null ? "task failed" : message, 256));
        req.setErrorStack(event.getErrorStack() == null ? stackTrace(event.getException(), 8000) : event.getErrorStack());
        req.setDurationMs(event.getDurationMs());
        req.setTotalRows(0);
        feignClient.markFailed(event.getTaskNo(), req);
    }

    private String truncate(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        return value.length() > maxLength ? value.substring(0, maxLength) : value;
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
