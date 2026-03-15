package com.ouyeel.bcp.cross.router.utils;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

public class AESKeyUtil {
    public static SecretKey generateKey(int n) throws NoSuchAlgorithmException {
        KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
        keyGenerator.init(n);
        return keyGenerator.generateKey();
    }

    public static void main(String[] args) throws NoSuchAlgorithmException {
        SecretKey key = generateKey(128); // 生成128位的AES密钥
        // 将密钥转换为Base64编码的字符串
        String encodedKey = Base64.getEncoder().encodeToString(key.getEncoded());
        System.out.println("AES Key: " + encodedKey);
    }
}
