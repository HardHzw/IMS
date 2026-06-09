package com.inventory.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.io.File;
import java.io.FileInputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

@Configuration
public class EnvConfig {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(EnvConfig.class);

    public EnvConfig(ConfigurableEnvironment environment) {
        try {
            File envFile = new File(".env");
            if (!envFile.exists()) {
                envFile = new File("backend/.env");
            }
            if (!envFile.exists()) {
                envFile = new File("../.env");
            }
            if (envFile.exists()) {
                Properties props = new Properties();
                props.load(new FileInputStream(envFile));
                Map<String, Object> map = new HashMap<>();
                for (String key : props.stringPropertyNames()) {
                    String value = props.getProperty(key);
                    if (value != null && !value.isEmpty() && System.getenv(key) == null) {
                        map.put(key, value);
                    }
                }
                if (!map.isEmpty()) {
                    environment.getPropertySources().addFirst(new MapPropertySource(".env", map));
                    log.info("Loaded .env file from {}", envFile.getAbsolutePath());
                }
            } else {
                log.warn(".env file not found at {} or {}", new File(".env").getAbsolutePath(), new File("../.env").getAbsolutePath());
            }
        } catch (Exception e) {
            log.error("Failed to load .env file", e);
        }
    }
}
