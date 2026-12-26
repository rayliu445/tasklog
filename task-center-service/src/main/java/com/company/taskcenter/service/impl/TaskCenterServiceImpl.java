package com.company.taskcenter.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.company.taskcenter.dto.TaskCreateReq;
import com.company.taskcenter.dto.TaskFailReq;
import com.company.taskcenter.dto.TaskSuccessReq;
import com.company.taskcenter.entity.DownloadTask;
import com.company.taskcenter.entity.DownloadTaskDetail;
import com.company.taskcenter.mapper.DownloadTaskDetailMapper;
import com.company.taskcenter.mapper.DownloadTaskMapper;
import com.company.taskcenter.oss.OssPresignService;
import com.company.taskcenter.oss.PresignedResult;
import com.company.taskcenter.service.TaskCenterService;
import com.company.taskcenter.vo.TaskDetailVO;
import com.company.taskcenter.vo.TaskItemVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class TaskCenterServiceImpl implements TaskCenterService {

    private final DownloadTaskMapper taskMapper;
    private final DownloadTaskDetailMapper detailMapper;
    private final OssPresignService ossPresignService;
    private final ObjectMapper objectMapper;

    public TaskCenterServiceImpl(DownloadTaskMapper taskMapper,
                                 DownloadTaskDetailMapper detailMapper,
                                 OssPresignService ossPresignService,
                                 ObjectMapper objectMapper) {
        this.taskMapper = taskMapper;
        this.detailMapper = detailMapper;
        this.ossPresignService = ossPresignService;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public String createTask(TaskCreateReq req) {
        String taskNo = generateTaskNo();
        DownloadTask task = new DownloadTask();
        task.setTaskNo(taskNo);
        task.setUserId(req.getUserId() == null ? 1L : req.getUserId());
        task.setBizType(req.getBizType());
        task.setTaskName(req.getTaskName());
        task.setStatus(0);
        task.setProgress(0);
        task.setFileSize(0L);
        task.setCreateTime(LocalDateTime.now());
        taskMapper.insert(task);

        DownloadTaskDetail detail = new DownloadTaskDetail();
        detail.setTaskId(task.getId());
        detail.setQueryParams(toJson(req.getQueryParams()));
        detail.setClientIp(req.getClientIp());
        detail.setUserAgent(req.getUserAgent());
        detail.setTotalRows(0);
        detail.setDurationMs(0L);
        detailMapper.insert(detail);
        return taskNo;
    }

    @Override
    public void markRunning(String taskNo, String execNodeIp) {
        LambdaUpdateWrapper<DownloadTask> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(DownloadTask::getTaskNo, taskNo)
                .in(DownloadTask::getStatus, 0, 1)
                .set(DownloadTask::getStatus, 1)
                .set(DownloadTask::getProgress, 0);
        taskMapper.update(null, wrapper);

        DownloadTask task = taskMapper.selectOne(new LambdaQueryWrapper<DownloadTask>().eq(DownloadTask::getTaskNo, taskNo));
        if (task != null) {
            DownloadTaskDetail detail = detailMapper.selectById(task.getId());
            if (detail != null) {
                detail.setExecNodeIp(execNodeIp);
                detailMapper.updateById(detail);
            }
        }
    }

    @Override
    public void reportProgress(String taskNo, int progress) {
        if (progress < 0) {
            progress = 0;
        }
        if (progress > 100) {
            progress = 100;
        }
        LambdaUpdateWrapper<DownloadTask> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(DownloadTask::getTaskNo, taskNo)
                .in(DownloadTask::getStatus, 0, 1)
                .set(DownloadTask::getProgress, progress);
        taskMapper.update(null, wrapper);
    }

    @Override
    public void markSuccess(String taskNo, TaskSuccessReq req) {
        LocalDateTime now = LocalDateTime.now();
        LambdaUpdateWrapper<DownloadTask> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(DownloadTask::getTaskNo, taskNo)
                .in(DownloadTask::getStatus, 0, 1)
                .set(DownloadTask::getStatus, 2)
                .set(DownloadTask::getProgress, 100)
                .set(DownloadTask::getFileKey, req.getFileKey())
                .set(DownloadTask::getFileSize, req.getFileSize() == null ? 0L : req.getFileSize())
                .set(DownloadTask::getExpireTime, now.plusDays(7))
                .set(DownloadTask::getFinishTime, now);
        taskMapper.update(null, wrapper);

        DownloadTask task = taskMapper.selectOne(new LambdaQueryWrapper<DownloadTask>().eq(DownloadTask::getTaskNo, taskNo));
        if (task != null) {
            DownloadTaskDetail detail = detailMapper.selectById(task.getId());
            if (detail != null) {
                detail.setTotalRows(req.getTotalRows() == null ? 0 : req.getTotalRows());
                detail.setDurationMs(req.getDurationMs() == null ? 0L : req.getDurationMs());
                detailMapper.updateById(detail);
            }
        }
    }

    @Override
    public void markFailed(String taskNo, TaskFailReq req) {
        LocalDateTime now = LocalDateTime.now();
        LambdaUpdateWrapper<DownloadTask> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(DownloadTask::getTaskNo, taskNo)
                .in(DownloadTask::getStatus, 0, 1)
                .set(DownloadTask::getStatus, 3)
                .set(DownloadTask::getErrorMsg, truncate(req.getErrorMsg(), 256))
                .set(DownloadTask::getFinishTime, now);
        taskMapper.update(null, wrapper);

        DownloadTask task = taskMapper.selectOne(new LambdaQueryWrapper<DownloadTask>().eq(DownloadTask::getTaskNo, taskNo));
        if (task != null) {
            DownloadTaskDetail detail = detailMapper.selectById(task.getId());
            if (detail != null) {
                detail.setErrorStack(truncate(req.getErrorStack(), 8000));
                detail.setTotalRows(req.getTotalRows() == null ? 0 : req.getTotalRows());
                detail.setDurationMs(req.getDurationMs() == null ? 0L : req.getDurationMs());
                detailMapper.updateById(detail);
            }
        }
    }

    @Override
    public List<TaskItemVO> recentTasks(Long userId) {
        Long actualUserId = userId == null ? 1L : userId;
        LambdaQueryWrapper<DownloadTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DownloadTask::getUserId, actualUserId)
                .orderByDesc(DownloadTask::getCreateTime)
                .last("LIMIT 10");
        List<DownloadTask> tasks = taskMapper.selectList(wrapper);
        return tasks.stream().map(this::toItemVO).toList();
    }

    @Override
    public TaskDetailVO taskDetail(String taskNo, Long userId) {
        Long actualUserId = userId == null ? 1L : userId;
        DownloadTask task = taskMapper.selectOne(new LambdaQueryWrapper<DownloadTask>().eq(DownloadTask::getTaskNo, taskNo));
        if (task == null) {
            throw new IllegalArgumentException("task not found: " + taskNo);
        }
        if (!actualUserId.equals(task.getUserId())) {
            throw new SecurityException("access denied");
        }
        DownloadTaskDetail detail = detailMapper.selectById(task.getId());
        TaskDetailVO vo = new TaskDetailVO();
        vo.setTaskNo(task.getTaskNo());
        vo.setUserId(task.getUserId());
        vo.setBizType(task.getBizType());
        vo.setTaskName(task.getTaskName());
        vo.setStatus(task.getStatus());
        vo.setProgress(task.getProgress());
        vo.setFileKey(task.getFileKey());
        vo.setFileSize(task.getFileSize());
        vo.setExpireTime(task.getExpireTime());
        vo.setErrorMsg(task.getErrorMsg());
        vo.setCreateTime(task.getCreateTime());
        vo.setFinishTime(task.getFinishTime());
        if (detail != null) {
            vo.setQueryParams(detail.getQueryParams());
            vo.setErrorStack(detail.getErrorStack());
            vo.setExecNodeIp(detail.getExecNodeIp());
            vo.setTotalRows(detail.getTotalRows());
            vo.setDurationMs(detail.getDurationMs());
            vo.setClientIp(detail.getClientIp());
            vo.setUserAgent(detail.getUserAgent());
        }
        PresignedResult result = ossPresignService.presign(task.getFileKey(), task.getExpireTime());
        vo.setDownloadUrl(result.getUrl());
        vo.setIsExpired(result.isExpired());
        return vo;
    }

    private TaskItemVO toItemVO(DownloadTask task) {
        TaskItemVO vo = new TaskItemVO();
        vo.setId(task.getId());
        vo.setTaskNo(task.getTaskNo());
        vo.setBizType(task.getBizType());
        vo.setTaskName(task.getTaskName());
        vo.setStatus(task.getStatus());
        vo.setProgress(task.getProgress());
        vo.setFileSize(task.getFileSize());
        vo.setExpireTime(task.getExpireTime());
        vo.setErrorMsg(task.getErrorMsg());
        vo.setCreateTime(task.getCreateTime());
        vo.setFinishTime(task.getFinishTime());
        PresignedResult result = ossPresignService.presign(task.getFileKey(), task.getExpireTime());
        vo.setDownloadUrl(result.getUrl());
        vo.setIsExpired(result.isExpired());
        return vo;
    }

    private String generateTaskNo() {
        return "EXP" + LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }

    private String toJson(Map<String, Object> value) {
        if (value == null) {
            return "{}";
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            return "{}";
        }
    }

    private String truncate(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        return value.length() > maxLength ? value.substring(0, maxLength) : value;
    }
}
