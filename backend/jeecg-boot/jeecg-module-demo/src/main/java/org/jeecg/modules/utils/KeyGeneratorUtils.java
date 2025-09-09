package org.jeecg.modules.utils;

import javax.xml.bind.DatatypeConverter;
import java.security.SecureRandom;

/**
 * 安全密钥生成工具类 (Java 8 兼容版)
 *
 * @author On1on
 */
public final class KeyGeneratorUtils {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    // 私有构造方法，防止实例化
    private KeyGeneratorUtils() {
        throw new UnsupportedOperationException("工具类不允许实例化");
    }

    /**
     * 生成随机字节数组密钥
     *
     * @param keySizeBytes 密钥长度（字节），例如 16 -> 128位，32 -> 256位
     * @return 随机密钥字节数组
     */
    public static byte[] generateRandomBytes(int keySizeBytes) {
        if (keySizeBytes <= 0) {
            throw new IllegalArgumentException("密钥长度必须大于0");
        }
        byte[] key = new byte[keySizeBytes];
        SECURE_RANDOM.nextBytes(key);
        return key;
    }

    /**
     * 生成随机十六进制字符串密钥
     *
     * @param keySizeBytes 密钥长度（字节）
     * @return 十六进制字符串（小写）
     */
    public static String generateRandomHex(int keySizeBytes) {
        return DatatypeConverter.printHexBinary(generateRandomBytes(keySizeBytes)).toLowerCase();
    }

    /**
     * 生成Base64编码的随机密钥
     *
     * @param keySizeBytes 密钥长度（字节）
     * @return Base64编码字符串
     */
    public static String generateRandomBase64(int keySizeBytes) {
        return DatatypeConverter.printBase64Binary(generateRandomBytes(keySizeBytes));
    }

}