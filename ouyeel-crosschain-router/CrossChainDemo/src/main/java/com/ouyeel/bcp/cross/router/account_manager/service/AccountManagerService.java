package com.ouyeel.bcp.cross.router.account_manager.service;

import com.ouyeel.bcp.cross.router.protocol.Account;
import com.ouyeel.bcp.cross.router.account_manager.entity.PrimaryAccount;
import com.ouyeel.bcp.cross.router.account_manager.entity.SecondaryAccount;

import java.util.List;

public interface AccountManagerService {
    /**
     * 注册一级账户
     *
     * @param identity 一级账户身份
     * @param pubKey   一级账户公钥
     * @param priKey   一级账户私钥
     */
    void registerPrimaryAccount(String identity, String pubKey, String priKey);

    /**
     * 删除一级账户
     *
     * @param identity 一级账户身份
     */
    void deletePrimaryAccount(String identity);

    /**
     * 删除二级账户
     *
     * @param identity
     * @param pubKey
     */
    void deleteSecondaryAccount(String identity, String pubKey, String chainName);

    /**
     * 获取一级账户
     * 一级账户不存在时抛出异常
     *
     * @param identity 一级账户身份
     * @return 一级账户
     */
    PrimaryAccount getPrimaryAccount(String identity);

    /**
     * 注册二级账户并添加到一级账户名下
     *
     * @param identity  一级账户身份
     * @param pubKey    二级账户公钥
     * @param secKey    二级账户私钥
     * @param chainName 链名
     * @param algType   算法类型
     * @param role      执行权限
     */
    void registerSecondaryAccount(String identity, String pubKey, String secKey, String chainName, String algType, Integer role);


    /**
     * 列举所属的二级账户
     *
     * @param identity 一级账户身份
     * @return 所属的二级账户
     */
    List<SecondaryAccount> listSecondaryAccount(String identity);

    /**
     * 获取默认二级账户
     *
     * @param identity  一级账户身份
     * @param chainName 链名
     * @return 默认二级账户
     */
    Account getDefaultSecondaryAccount(String identity, String chainName);

    /**
     * 设置默认二级账户
     *
     * @param identity 一级账户身份
     * @param pubKey   公钥
     */
    void setDefaultSecondaryAccount(String identity, String pubKey, String chainName);

    /**
     * 列举所有的一级账户
     *
     * @return 所有的一级账户
     */
    List<PrimaryAccount> listAllPrimaryAccount();

    /**
     * 列举所有的二级账户
     *
     * @return 所有的二级账户
     */
    List<SecondaryAccount> listAllSecondaryAccount();

    /**
     * 修改二级账户权限
     * @param identity
     * @param pubKey
     * @param chainName
     * @param role
     */
    void modifySecondaryRole(String identity, String pubKey, String chainName, Integer role);

    /**
     * 列举所有一级账户可以访问的链链
     *
     * @return 所有链
     */
    List<String> listChain(String identity);

    /**
     * 添加一级账户可以访问的链
     *
     * @param chainName 链名
     */
    void addChain(String identity, String chainName);

    /**
     * 删除一级账户可以访问链
     *
     * @param chainName 链名
     */
    void deleteChain(String identity, String chainName);

    /**
     * 获取一级账户私钥
     *
     * @param identity 一级账户身份
     * @return 一级账户私钥
     */
    String getPriKey(String identity);
}
