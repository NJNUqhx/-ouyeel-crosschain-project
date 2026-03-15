package com.ouyeel.bcp.cross.router.utils;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

public class AESKeyGenerator {
    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/CBC/PKCS5Padding";
    private static final int IV_LENGTH = 16; // AES块大小为16字节

    public static SecretKey generateKey(int n) throws NoSuchAlgorithmException {
        KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
        keyGenerator.init(n);
        return keyGenerator.generateKey();
    }


    // 示例用法
    public static void main(String[] args) throws Exception {
        SecretKey key = generateKey(128); // 生成128位的AES密钥
        // 将密钥转换为Base64编码的字符串
        String encodedKey = Base64.getEncoder().encodeToString(key.getEncoded());
        System.out.println("AES Key: " + encodedKey);
    }

    public static SecretKey get() throws Exception {
        // 读取资源文件的输入流
        InputStream inputStream = Files.newInputStream(Paths.get("src/main/resources/aes-key.txt"));

        // 使用 BufferedReader 和 StringBuilder 读取内容
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, "UTF-8"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append(System.lineSeparator()); // 保持换行符，如果有的话
            }
        }

        // 获取 Base64 编码的字符串
        String encodedKey = sb.toString().trim(); // 使用 trim() 去除前后空白字符

        // 解码 Base64 字符串为字节数组
        byte[] decodedKey = Base64.getDecoder().decode(encodedKey);

        // 验证密钥长度（16, 24, 或 32 字节对应 AES-128, AES-192, AES-256）
        if (decodedKey.length != 16 && decodedKey.length != 24 && decodedKey.length != 32) {
            throw new IllegalArgumentException("密钥长度必须为 16, 24 或 32 字节");
        }

        // 创建并返回 SecretKey 对象
        return new SecretKeySpec(decodedKey, "AES");
    }

    private static void write() {
        try {
            SecretKey key = generateKey(128); // 生成128位的AES密钥
            // System.out.println("AES Key: " + bytesToHex(key.getEncoded()));
            // 将密钥转换为Base64编码的字符串
            String encodedKey = Base64.getEncoder().encodeToString(key.getEncoded());

            // 将密钥写入文件
            Files.write(Paths.get("src/main/resources/aes-key.txt"), encodedKey.getBytes());
        } catch (NoSuchAlgorithmException | IOException e) {
            e.printStackTrace();
        }
    }

    // 辅助方法：将字节数组转换为十六进制字符串
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    /**
     * 加密数据
     *
     * @param plainText 待加密的明文
     * @return 加密后的Base64编码字符串
     * @throws Exception 加密过程中可能出现的异常
     */
    public static String encrypt(String plainText, SecretKey secretKey) throws Exception {
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        byte[] iv = generateIV();
        IvParameterSpec ivSpec = new IvParameterSpec(iv);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec);
        byte[] encryptedBytes = cipher.doFinal(plainText.getBytes());
        // 将IV和加密后的数据一起编码
        byte[] ivAndEncrypted = new byte[IV_LENGTH + encryptedBytes.length];
        System.arraycopy(iv, 0, ivAndEncrypted, 0, IV_LENGTH);
        System.arraycopy(encryptedBytes, 0, ivAndEncrypted, IV_LENGTH, encryptedBytes.length);
        return Base64.getEncoder().encodeToString(ivAndEncrypted);
    }

    /**
     * 解密数据
     *
     * @param encryptedText 加密后的Base64编码字符串
     * @return 解密后的原始文本
     * @throws Exception 解密过程中可能出现的异常
     */
    public static String decrypt(String encryptedText, SecretKey secretKey) throws Exception {
        byte[] ivAndEncrypted = Base64.getDecoder().decode(encryptedText);
        // 提取IV
        byte[] iv = new byte[IV_LENGTH];
        System.arraycopy(ivAndEncrypted, 0, iv, 0, IV_LENGTH);
        IvParameterSpec ivSpec = new IvParameterSpec(iv);
        // 提取加密的数据
        byte[] encryptedBytes = new byte[ivAndEncrypted.length - IV_LENGTH];
        System.arraycopy(ivAndEncrypted, IV_LENGTH, encryptedBytes, 0, encryptedBytes.length);

        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);
        byte[] decryptedBytes = cipher.doFinal(encryptedBytes);
        return new String(decryptedBytes);
    }

    /**
     * 生成随机的初始化向量 (IV)
     *
     * @return IV的字节数组
     */
    private static byte[] generateIV() {
        SecureRandom random = new SecureRandom();
        byte[] iv = new byte[IV_LENGTH];
        random.nextBytes(iv);
        return iv;
    }
}
