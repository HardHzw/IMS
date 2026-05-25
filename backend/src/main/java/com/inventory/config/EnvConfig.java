package com.inventory.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.FileInputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

@Configuration
public class EnvConfig {

    public EnvConfig(ConfigurableEnvironment environment) {
        try {
            File envFile = new File(".env");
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
                }
            }
        } catch (Exception e) {
            // .env file is optional in production
        }
    }
}
