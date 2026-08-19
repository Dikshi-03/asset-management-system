package com.assetmanagement.asset_management_backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
public class BulkUploadConfig {

    @Bean(name = "bulkUploadExecutor")
    public Executor bulkUploadExecutor() {

        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        // Number of threads that are immediately available
        executor.setCorePoolSize(4);

        // Maximum number of worker threads
        executor.setMaxPoolSize(8);

        // Tasks waiting for a worker thread
        executor.setQueueCapacity(100);

        // Makes thread names easy to identify in logs
        executor.setThreadNamePrefix("bulk-upload-");

        // Finish queued tasks gracefully when application shuts down
        executor.setWaitForTasksToCompleteOnShutdown(true);

        executor.setAwaitTerminationSeconds(30);

        executor.initialize();

        return executor;
    }
}
