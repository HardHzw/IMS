package com.inventory.security;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter
public class AesEncryptionConverter implements AttributeConverter<String, String> {

    private static volatile AesEncryptionUtil aesUtil;

    public static void setAesUtil(AesEncryptionUtil util) {
        aesUtil = util;
    }

    @Override
    public String convertToDatabaseColumn(String attribute) {
        if (attribute == null) {
            return null;
        }
        if (aesUtil == null) {
            throw new IllegalStateException("AesEncryptionUtil has not been initialized in AesEncryptionConverter");
        }
        return aesUtil.encrypt(attribute);
    }

    @Override
    public String convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        if (aesUtil == null) {
            return dbData;
        }
        try {
            return aesUtil.decrypt(dbData);
        } catch (Exception e) {
            return dbData;
        }
    }
}
