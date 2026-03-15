package com.ouyeel.bcp.cross.router.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Base64;

/**
 * AES 配置类
 */
@Configuration
public class AESConfig {

    @Value("classpath:aes-key.txt")
    private Resource aesKeyFile;

    @Bean
    public SecretKey secretKey() throws Exception {
        // 读取资源文件的输入流
        InputStream inputStream = aesKeyFile.getInputStream();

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
}