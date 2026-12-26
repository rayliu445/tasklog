CREATE TABLE IF NOT EXISTS `download_task` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `task_no` VARCHAR(32) NOT NULL COMMENT '全局唯一任务编号',
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '创建人/操作员ID',
  `biz_type` VARCHAR(32) NOT NULL COMMENT '业务类型编码',
  `task_name` VARCHAR(128) NOT NULL COMMENT '任务展示文件名',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0-排队中, 1-生成中, 2-已完成, 3-失败',
  `progress` TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '执行进度百分比(0-100)',
  `file_key` VARCHAR(256) DEFAULT NULL COMMENT 'OSS/S3 对象存储路径Key',
  `file_size` BIGINT UNSIGNED DEFAULT 0 COMMENT '文件大小(字节)',
  `expire_time` DATETIME DEFAULT NULL COMMENT '文件过期时间',
  `error_msg` VARCHAR(256) DEFAULT NULL COMMENT '失败简短原因摘要',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `finish_time` DATETIME DEFAULT NULL COMMENT '完成时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_task_no` (`task_no`),
  KEY `idx_user_create` (`user_id`, `create_time` DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='下载任务主表';

CREATE TABLE IF NOT EXISTS `download_task_detail` (
  `task_id` BIGINT UNSIGNED NOT NULL COMMENT '主表ID',
  `query_params` JSON DEFAULT NULL COMMENT '导出时的筛选条件JSON快照',
  `error_stack` TEXT DEFAULT NULL COMMENT '完整异常堆栈信息',
  `exec_node_ip` VARCHAR(32) DEFAULT NULL COMMENT '执行节点服务器IP',
  `total_rows` INT UNSIGNED DEFAULT 0 COMMENT '导出数据总行数',
  `duration_ms` BIGINT UNSIGNED DEFAULT 0 COMMENT '总执行耗时(毫秒)',
  `client_ip` VARCHAR(32) DEFAULT NULL COMMENT '操作人客户端IP',
  `user_agent` VARCHAR(256) DEFAULT NULL COMMENT '操作人浏览器UA',
  PRIMARY KEY (`task_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='下载任务详情表';
