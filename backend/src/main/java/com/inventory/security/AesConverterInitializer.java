package com.inventory.security;

import javax.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AesConverterInitializer {

    private final AesEncryptionUtil aesEncryptionUtil;

    @PostConstruct
    public void init() {
        AesEncryptionConverter.setAesUtil(aesEncryptionUtil);
    }
}
