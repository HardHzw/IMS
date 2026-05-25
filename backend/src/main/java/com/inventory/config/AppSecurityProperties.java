package com.inventory.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app")
public class AppSecurityProperties {

    private final Jwt jwt = new Jwt();
    private final Encryption encryption = new Encryption();

    @Data
    public static class Jwt {
        private String secret;
        private long accessExpirationMs;
        private long refreshExpirationMs;
    }

    @Data
    public static class Encryption {
        private String aesKey;
    }

    public Jwt getJwt() {
        return jwt;
    }

    public Encryption getEncryption() {
        return encryption;
    }
}
