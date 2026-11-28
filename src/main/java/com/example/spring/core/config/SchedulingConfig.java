package com.example.spring.core.config;



import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
@ConditionalOnProperty(
        prefix = "fincore.monitor",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true // Включено по умолчанию, если свойство забыли указать
)
public class SchedulingConfig {
}

