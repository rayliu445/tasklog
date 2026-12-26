package com.company.taskcenter.dto;

import lombok.Data;

@Data
public class TaskFailReq {
    private String errorMsg;
    private String errorStack;
    private Long durationMs;
    private Integer totalRows;
}
