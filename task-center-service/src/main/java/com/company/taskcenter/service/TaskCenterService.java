package com.company.taskcenter.service;

import com.company.taskcenter.dto.TaskCreateReq;
import com.company.taskcenter.dto.TaskFailReq;
import com.company.taskcenter.dto.TaskSuccessReq;
import com.company.taskcenter.vo.TaskDetailVO;
import com.company.taskcenter.vo.TaskItemVO;

import java.util.List;

public interface TaskCenterService {
    String createTask(TaskCreateReq req);

    void markRunning(String taskNo, String execNodeIp);

    void reportProgress(String taskNo, int progress);

    void markSuccess(String taskNo, TaskSuccessReq req);

    void markFailed(String taskNo, TaskFailReq req);

    List<TaskItemVO> recentTasks(Long userId);

    TaskDetailVO taskDetail(String taskNo, Long userId);
}
