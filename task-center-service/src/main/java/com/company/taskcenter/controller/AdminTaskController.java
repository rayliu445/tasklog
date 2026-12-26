package com.company.taskcenter.controller;

import com.company.taskcenter.service.TaskCenterService;
import com.company.taskcenter.vo.TaskDetailVO;
import com.company.taskcenter.vo.TaskItemVO;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/admin/tasks")
public class AdminTaskController {

    private final TaskCenterService taskCenterService;

    public AdminTaskController(TaskCenterService taskCenterService) {
        this.taskCenterService = taskCenterService;
    }

    @GetMapping("/recent")
    public List<TaskItemVO> recent(@RequestHeader(value = "X-User-Id", required = false) Long userId) {
        try {
            return taskCenterService.recentTasks(userId);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }
    }

    @GetMapping("/{taskNo}/detail")
    public TaskDetailVO detail(@PathVariable String taskNo,
                              @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        try {
            return taskCenterService.taskDetail(taskNo, userId);
        } catch (SecurityException e) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        }
    }
}
