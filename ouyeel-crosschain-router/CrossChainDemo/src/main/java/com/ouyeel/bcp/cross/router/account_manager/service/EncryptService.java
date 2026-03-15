package com.ouyeel.bcp.cross.router.account_manager.service;

public interface EncryptService {
    /**
     * 加密私钥存储在数据库中
     * @param priKey 私钥
     * @return 加密后的私钥
     */
    String encryptPriKey(String priKey);

    /**
     * 解密私钥
     * @param encryptedPrikey 加密后的私钥
     * @return 解密后的私钥
     */
    String decryptPriKey(String encryptedPrikey);
}
