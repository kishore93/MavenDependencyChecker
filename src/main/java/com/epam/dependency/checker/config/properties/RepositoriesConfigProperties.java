package com.epam.dependency.checker.config.properties;

import com.epam.dependency.checker.config.RepositoryConfig;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@ConfigurationProperties(prefix = "app.config")
@Configuration
@Data
public class RepositoriesConfigProperties {

    /**
     * List of repositories to be used by the application.
     * Each repository is defined by its name and configuration.
     */
    private List<RepositoryConfig> repositories;

}
