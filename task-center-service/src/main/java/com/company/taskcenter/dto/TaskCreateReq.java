package com.company.taskcenter.dto;

import lombok.Data;

import java.util.Map;

@Data
public class TaskCreateReq {
    private Long userId;
    private String userName;
    private String bizType;
    private String taskName;
    private Map<String, Object> queryParams;
    private String clientIp;
    private String userAgent;
}
