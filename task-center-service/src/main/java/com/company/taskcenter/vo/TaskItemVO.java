package com.company.taskcenter.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TaskItemVO {
    private Long id;
    private String taskNo;
    private String bizType;
    private String taskName;
    private Integer status;
    private Integer progress;
    private Long fileSize;
    private LocalDateTime expireTime;
    private String errorMsg;
    private LocalDateTime createTime;
    private LocalDateTime finishTime;
    private String downloadUrl;
    private Boolean isExpired;
}
