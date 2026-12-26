package com.company.tasklog.client;

import com.company.tasklog.dto.TaskCreateReq;
import com.company.tasklog.dto.TaskFailReq;
import com.company.tasklog.dto.TaskSuccessReq;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "task-center-service", url = "${tasklog.center.url:http://localhost:8081}")
public interface TaskCenterFeignClient {

    @PostMapping("/internal/tasks/create")
    String createTask(@RequestBody TaskCreateReq req);

    @PostMapping("/internal/tasks/{taskNo}/running")
    void markRunning(@PathVariable("taskNo") String taskNo, @RequestParam(value = "execNodeIp", required = false) String execNodeIp);

    @PostMapping("/internal/tasks/{taskNo}/progress")
    void reportProgress(@PathVariable("taskNo") String taskNo, @RequestParam("progress") int progress);

    @PostMapping("/internal/tasks/{taskNo}/success")
    void markSuccess(@PathVariable("taskNo") String taskNo, @RequestBody TaskSuccessReq req);

    @PostMapping("/internal/tasks/{taskNo}/failed")
    void markFailed(@PathVariable("taskNo") String taskNo, @RequestBody TaskFailReq req);
}
