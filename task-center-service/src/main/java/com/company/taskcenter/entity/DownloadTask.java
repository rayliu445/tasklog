package com.company.taskcenter.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("download_task")
public class DownloadTask {
    @TableId(type = IdType.AUTO)
    private Long id;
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
}
