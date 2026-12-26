package com.company.tasklog.core;

import com.company.tasklog.client.TaskCenterFeignClient;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class ProgressReporter {

    private final TaskCenterFeignClient feignClient;
    private final ConcurrentMap<String, Integer> lastReportedProgress = new ConcurrentHashMap<>();

    public ProgressReporter(TaskCenterFeignClient feignClient) {
        this.feignClient = feignClient;
    }

    public void report(String taskNo, int progress) {
        if (progress < 0) {
            progress = 0;
        }
        if (progress > 100) {
            progress = 100;
        }
        int last = lastReportedProgress.getOrDefault(taskNo, 0);
        if (progress - last >= 10 || progress == 100) {
            feignClient.reportProgress(taskNo, progress);
            lastReportedProgress.put(taskNo, progress);
        }
    }
}
