package com.company.taskcenter.controller;

import com.company.taskcenter.service.TaskCenterService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/internal/tasks")
public class InternalTaskController {

    private final TaskCenterService taskCenterService;

    public InternalTaskController(TaskCenterService taskCenterService) {
        this.taskCenterService = taskCenterService;
    }

    @PostMapping("/create")
    public String create(@RequestBody com.company.taskcenter.dto.TaskCreateReq req) {
        return taskCenterService.createTask(req);
    }

    @PostMapping("/{taskNo}/running")
    public void running(@PathVariable String taskNo, @RequestParam(value = "execNodeIp", required = false) String execNodeIp) {
        taskCenterService.markRunning(taskNo, execNodeIp);
    }

    @PostMapping("/{taskNo}/progress")
    public void progress(@PathVariable String taskNo, @RequestParam("progress") int progress) {
        taskCenterService.reportProgress(taskNo, progress);
    }

    @PostMapping("/{taskNo}/success")
    public void success(@PathVariable String taskNo, @RequestBody com.company.taskcenter.dto.TaskSuccessReq req) {
        taskCenterService.markSuccess(taskNo, req);
    }

    @PostMapping("/{taskNo}/failed")
    public void failed(@PathVariable String taskNo, @RequestBody com.company.taskcenter.dto.TaskFailReq req) {
        taskCenterService.markFailed(taskNo, req);
    }
}
