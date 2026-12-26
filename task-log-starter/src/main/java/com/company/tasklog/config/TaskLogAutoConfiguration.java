package com.company.tasklog.config;

import com.company.tasklog.client.TaskCenterFeignClient;
import com.company.tasklog.context.UserContextExtractor;
import com.company.tasklog.core.ProgressReporter;
import com.company.tasklog.core.TaskEventPublisher;
import com.company.tasklog.listener.TaskLifecycleListener;
import com.company.tasklog.listener.TaskNotifyListener;
import com.company.tasklog.listener.TempFileCleanListener;
import com.company.tasklog.oss.LocalOssStorageHelper;
import com.company.tasklog.oss.OssStorageHelper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Map;

@Configuration
@EnableFeignClients(basePackages = "com.company.tasklog.client")
@EnableConfigurationProperties
public class TaskLogAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public UserContextExtractor userContextExtractor() {
        return (bizType, taskName, queryParams) -> {
            com.company.tasklog.context.ExportContext context = new com.company.tasklog.context.ExportContext();
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                String userId = request.getHeader("X-User-Id");
                if (userId != null && !userId.isBlank()) {
                    context.setUserId(Long.valueOf(userId));
                }
                context.setUserName(request.getHeader("X-User-Name"));
                context.setClientIp(request.getRemoteAddr());
                context.setUserAgent(request.getHeader("User-Agent"));
            }
            context.setBizType(bizType);
            context.setTaskName(taskName);
            context.setQueryParams(queryParams);
            return context;
        };
    }

    @Bean
    @ConditionalOnMissingBean
    public OssStorageHelper ossStorageHelper() {
        return new LocalOssStorageHelper();
    }

    @Bean
    public TaskEventPublisher taskEventPublisher(TaskCenterFeignClient feignClient,
                                                UserContextExtractor userContextExtractor,
                                                org.springframework.context.ApplicationEventPublisher eventPublisher) {
        return new TaskEventPublisher(feignClient, userContextExtractor, eventPublisher);
    }

    @Bean
    public TaskLifecycleListener taskLifecycleListener(TaskCenterFeignClient feignClient, OssStorageHelper ossStorageHelper) {
        return new TaskLifecycleListener(feignClient, ossStorageHelper);
    }

    @Bean
    public TempFileCleanListener tempFileCleanListener() {
        return new TempFileCleanListener();
    }

    @Bean
    public TaskNotifyListener taskNotifyListener() {
        return new TaskNotifyListener();
    }

    @Bean
    public ProgressReporter progressReporter(TaskCenterFeignClient feignClient) {
        return new ProgressReporter(feignClient);
    }

    @Bean(name = "exportTaskExecutor")
    public TaskExecutor exportTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(8);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("export-task-");
        executor.initialize();
        return executor;
    }
}
