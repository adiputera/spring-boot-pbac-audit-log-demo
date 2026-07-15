package id.adiputera.demo.pbac.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * Configuration class enabling Spring asynchronous processing and defining a thread pool executor.
 *
 * @author Yusuf F. Adiputera
 */
@Configuration
@EnableAsync
public class AsyncConfig {

    /**
     * Creates and configures the thread pool task executor used for background operations such as audit logging.
     *
     * @return The configured thread pool executor.
     */
    @Bean(name = "auditTaskExecutor")
    public Executor auditTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(500);
        executor.setThreadNamePrefix("audit-log-");
        executor.initialize();
        return executor;
    }
}
