package com.company.tasklog.context;

import java.util.Map;

public interface UserContextExtractor {
    ExportContext extract(String bizType, String taskName, Map<String, Object> queryParams);
}
