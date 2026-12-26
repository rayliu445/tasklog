package com.company.tasklog.context;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExportContext {
    private Long userId;
    private String userName;
    private String clientIp;
    private String userAgent;
    private String bizType;
    private String taskName;
    private Map<String, Object> queryParams;
}
