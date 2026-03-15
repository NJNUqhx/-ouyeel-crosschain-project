package com.ouyeel.bcp.cross.router.account_manager.service;

import com.ouyeel.bcp.cross.router.protocol.AccountRequest;

public interface ValidationService {

    /**
     * 签名账户管理请求体
     * @param accountRequest 账户管理请求
     * @return 签名数据
     */
    byte[] signAccountRequest(String priKey, AccountRequest accountRequest);
    /**
     * 获取一级账户的公钥
     * @param identity 一级账户身份
     * @return 一级账户公钥
     */
    String getPrimaryAccountPubKey(String identity);

    /**
     * 校验签名
     * @param sender 一级账户身份
     * @param originalData 原始数据
     * @param signedData 签名数据
     */
    void verifySignature(String sender, String originalData, byte[] signedData);

    /**
     * 校验签名
     * 失败则抛出异常
     * @param sender 一级账户身份
     * @param object 待校验的对象(Transaction, AccountRequest)
     */
    void verifySignature(String sender, Object object);

    /**
     * 校验一级账户身份
     * 查询数据库检查一级账户是否为管理员
     * 失败则抛出异常
     * @param identity 一级账户身份
     */
    void validatePrimaryAccountIdentity(String identity);

    /**
     * 校验一级账户访问权限
     * 查询数据库检查是否存在 (sender, chainName) 的元组
     * 失败则抛出异常
     * @param sender 一级账户身份
     * @param chainName 访问的链名
     */
    void validatePrimaryAccountAccess(String sender, String chainName);

    /**
     * 校验二级账户执行权限
     * 查询 sender与 chainName对应的二级账户，校验执行权限
     * 失败则抛出异常
     * @param sender 一级账户身份
     * @param chainName 二级账户访问的链名
     * @param type 执行的方法类型 三种 0：通用查询 1：call 2：sendTransaction
     */
    void validateSecondaryAccountRole(String sender, String chainName, Integer type);

}
