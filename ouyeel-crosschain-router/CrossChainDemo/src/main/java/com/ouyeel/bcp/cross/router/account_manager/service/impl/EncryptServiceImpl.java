package com.ouyeel.bcp.cross.router.account_manager.service.impl;

import com.ouyeel.bcp.cross.router.common.constants.Code;
import com.ouyeel.bcp.cross.router.account_manager.service.EncryptService;
import com.ouyeel.bcp.cross.router.common.exception.CrossChainRouterException;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import java.security.SecureRandom;
import java.util.Base64;

@Service
public class EncryptServiceImpl implements EncryptService {

    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/CBC/PKCS5Padding";
    private static final int IV_LENGTH = 16; // AES块大小为16字节

    @Resource
    private SecretKey secretKey;

    /**
     * 加密数据
     *
     * @param plainText 待加密的明文
     * @return 加密后的Base64编码字符串
     * @throws Exception 加密过程中可能出现的异常
     */
    public String encrypt(String plainText) throws Exception {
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
    public String decrypt(String encryptedText) throws Exception {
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
    private byte[] generateIV() {
        SecureRandom random = new SecureRandom();
        byte[] iv = new byte[IV_LENGTH];
        random.nextBytes(iv);
        return iv;
    }

    @Override
    public String encryptPriKey(String priKey) {
        try {
            return encrypt(priKey);
        } catch (Exception e) {
            throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_ENCRYPT_PRIKEY_FAILED.getCode(), Code.ACCOUNT_MANAGER_ENCRYPT_PRIKEY_FAILED.getMessage());
        }
    }

    @Override
    public String decryptPriKey(String encryptedPrikey) {
        try {
            return decrypt(encryptedPrikey);
        } catch (Exception e) {
            throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_DECRYPT_PRIKEY_FAILED.getCode(), Code.ACCOUNT_MANAGER_DECRYPT_PRIKEY_FAILED.getMessage());
        }
    }
}
