package com.company.taskcenter.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("download_task_detail")
public class DownloadTaskDetail {
    @TableId(value = "task_id", type = IdType.INPUT)
    private Long taskId;
    private String queryParams;
    private String errorStack;
    private String execNodeIp;
    private Integer totalRows;
    private Long durationMs;
    private String clientIp;
    private String userAgent;
}
