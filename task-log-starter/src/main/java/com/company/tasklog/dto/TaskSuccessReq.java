package com.company.tasklog.dto;

import lombok.Data;

@Data
public class TaskSuccessReq {
    private String fileKey;
    private Long fileSize;
    private Integer totalRows;
    private Long durationMs;
}
