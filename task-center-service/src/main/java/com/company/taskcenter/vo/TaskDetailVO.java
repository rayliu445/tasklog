package com.company.taskcenter.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TaskDetailVO {
    private String taskNo;
    private Long userId;
    private String bizType;
    private String taskName;
    private Integer status;
    private Integer progress;
    private String fileKey;
    private Long fileSize;
    private LocalDateTime expireTime;
    private String errorMsg;
    private LocalDateTime createTime;
    private LocalDateTime finishTime;
    private String queryParams;
    private String errorStack;
    private String execNodeIp;
    private Integer totalRows;
    private Long durationMs;
    private String clientIp;
    private String userAgent;
    private String downloadUrl;
    private Boolean isExpired;
}
