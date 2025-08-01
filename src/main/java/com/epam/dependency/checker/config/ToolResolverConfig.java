package com.epam.dependency.checker.config;

import com.epam.dependency.checker.service.MavenDependencyService;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ToolResolverConfig {

    @Bean
    public ToolCallbackProvider toolCallbackProvider(MavenDependencyService dependencyService) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(dependencyService)
                .build();
    }

}
