package com.ouyeel.bcp.cross.router.account_manager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ouyeel.bcp.cross.router.protocol.Account;
import com.ouyeel.bcp.cross.router.account_manager.entity.IdentityChainMap;
import com.ouyeel.bcp.cross.router.account_manager.entity.PrimaryAccount;
import com.ouyeel.bcp.cross.router.account_manager.entity.SecondaryAccount;
import com.ouyeel.bcp.cross.router.account_manager.mapper.IdentityChainMapper;
import com.ouyeel.bcp.cross.router.account_manager.mapper.PrimaryAccountMapper;
import com.ouyeel.bcp.cross.router.account_manager.mapper.SecondaryAccountMapper;
import com.ouyeel.bcp.cross.router.common.constants.Code;
import com.ouyeel.bcp.cross.router.account_manager.service.AccountManagerService;
import com.ouyeel.bcp.cross.router.account_manager.service.EncryptService;
import com.ouyeel.bcp.cross.router.common.exception.CrossChainRouterException;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AccountManagerServiceImpl implements AccountManagerService {
    @Resource
    private PrimaryAccountMapper primaryAccountMapper;

    @Resource
    private SecondaryAccountMapper secondaryAccountMapper;

    @Resource
    private IdentityChainMapper identityChainMapper;

    @Resource
    private EncryptService encryptService;

    @Override
    public void registerPrimaryAccount(String identity, String pubKey, String priKey) {
        // 检查 identity 是否重复
        if (identity == null || identity.isEmpty()) {
            throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_SENDER_NULL.getCode(), Code.ACCOUNT_REQUEST_SENDER_NULL.getMessage());
        }

        long identityCount = primaryAccountMapper.selectCount(
                new QueryWrapper<PrimaryAccount>().eq("identity", identity)
        );
        if (identityCount > 0) {
            throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_SECONDARY_ACCOUNT_PUBKEY_NULL.getCode(), Code.ACCOUNT_MANAGER_SECONDARY_ACCOUNT_PUBKEY_NULL.getMessage());
        }

        // 检查 pubKey 是否重复
        long pubKeyCount = primaryAccountMapper.selectCount(
                new QueryWrapper<PrimaryAccount>().eq("pub_key", pubKey)
        );
        if (pubKeyCount > 0) {
            throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_PRIMARY_ACCOUNT_PUBKEY_DUPLICATE.getCode(), Code.ACCOUNT_MANAGER_PRIMARY_ACCOUNT_PUBKEY_DUPLICATE.getMessage());
        }

        // 插入新的 PrimaryAccount
        PrimaryAccount newAccount = new PrimaryAccount();
        newAccount.setIdentity(identity);
        newAccount.setPubKey(pubKey);
        newAccount.setPriKey(priKey);
        newAccount.setIsAdmin(false); // 默认设置为非管理员

        int cnt = primaryAccountMapper.insert(newAccount);
        if (cnt != 1) {
            throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_PRIMARY_ACCOUNT_INSERT_ERROR.getCode(), Code.ACCOUNT_MANAGER_PRIMARY_ACCOUNT_INSERT_ERROR.getMessage());
        }
    }

    @Override
    public void deletePrimaryAccount(String identity) {
        PrimaryAccount primaryAccount = getPrimaryAccount(identity);

        // 删除一级账户关联的所有二级账户
        secondaryAccountMapper.delete(
                new QueryWrapper<SecondaryAccount>().eq("identity", identity)
        );

        // 删除一级账户关联的区块链名映射表
        identityChainMapper.delete(
                new QueryWrapper<IdentityChainMap>().eq("identity", identity)
        );


        // 删除一级账户
        int cnt = primaryAccountMapper.deleteById(primaryAccount);

        if (cnt != 1) {
            throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_PRIMARY_ACCOUNT_DELETE_ERROR.getCode(), Code.ACCOUNT_MANAGER_PRIMARY_ACCOUNT_DELETE_ERROR.getMessage());
        }
    }

    @Override
    public PrimaryAccount getPrimaryAccount(String identity) {
        if (identity == null || identity.isEmpty()) {
            throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_SENDER_NULL.getCode(), Code.ACCOUNT_REQUEST_SENDER_NULL.getMessage());
        }

        PrimaryAccount primaryAccount = primaryAccountMapper.selectOne(
                new QueryWrapper<PrimaryAccount>().eq("identity", identity)
        );

        if (primaryAccount == null) {
            throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_PRIMARY_ACCOUNT_NOT_FOUND.getCode(), Code.ACCOUNT_MANAGER_PRIMARY_ACCOUNT_NOT_FOUND.getMessage());
        }

        return primaryAccount;
    }

    @Override
    public void deleteSecondaryAccount(String identity, String pubKey, String chainName) {
        // 唯一确定的一个二级账户
        SecondaryAccount secondaryAccount = secondaryAccountMapper.selectOne(
                new QueryWrapper<SecondaryAccount>().eq("identity", identity).eq("pub_key", pubKey).eq("chain_name", chainName)
        );

        if (secondaryAccount == null) {
            throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_SECONDARY_ACCOUNT_NOT_FOUND.getCode(), Code.ACCOUNT_MANAGER_SECONDARY_ACCOUNT_NOT_FOUND.getMessage());
        }

        // 判断是否是用户自己的二级账户 或者 管理员
        if (!secondaryAccount.getIdentity().equals(identity)) {
            throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_SECONDARY_ACCOUNT_DELETE_ERROR.getCode(), Code.ACCOUNT_MANAGER_SECONDARY_ACCOUNT_DELETE_ERROR.getMessage());
        }

        // 判断是否是默认二级账户，如果是，则设置任意一个二级账户为默认
        if (secondaryAccount.getIsDefault()) {
            List<SecondaryAccount> secondaryAccounts = listSecondaryAccount(identity);
            if(secondaryAccounts.size() > 1){
                for (SecondaryAccount account : secondaryAccounts) {
                    if (!account.getIsDefault()) {
                        account.setIsDefault(true);
                        secondaryAccountMapper.updateById(account);
                        break;
                    }
                }
            }
        }

        // 删除二级账户
        int cnt = secondaryAccountMapper.deleteById(secondaryAccount);
        if (cnt != 1) {
            throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_SECONDARY_ACCOUNT_DELETE_ERROR.getCode(), Code.ACCOUNT_MANAGER_SECONDARY_ACCOUNT_DELETE_ERROR.getMessage());
        }
    }

    @Override
    public void registerSecondaryAccount(String identity, String pubKey, String secKey, String chainName, String algType, Integer role) {
        // 1. 查询二级账户是否存在重复的公钥
        // 保证 一级账户 关联的 链账户名下 不能有重复的公钥
        // (identity, chainName, pubKey) 应该是唯一的
        List<SecondaryAccount> secondaryAccountList = listSecondaryAccount(identity);
        for (SecondaryAccount secondaryAccount : secondaryAccountList) {
            if (secondaryAccount.getChainName().equals(chainName) && secondaryAccount.getPubKey().equals(pubKey)) {
                throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_SECONDARY_ACCOUNT_PUBKEY_DUPLICATE.getCode(), Code.ACCOUNT_MANAGER_SECONDARY_ACCOUNT_PUBKEY_DUPLICATE.getMessage());
            }
        }

        // 3. 创建待插入的二级账户
        SecondaryAccount secondaryAccount = new SecondaryAccount();
        secondaryAccount.setIdentity(identity);
        secondaryAccount.setPubKey(pubKey);
        secondaryAccount.setSecKey(secKey);
        secondaryAccount.setChainName(chainName);
        secondaryAccount.setAlgType(algType);
        secondaryAccount.setRole(role);
        secondaryAccount.setIsDefault(true);

        // 4. 查看该一级账户名下是否其他该链名的二级账户，存在则取消设置为默认账户
        List<SecondaryAccount> secondaryAccounts = listSecondaryAccount(identity);
        if (secondaryAccounts != null) {
            for (SecondaryAccount account : secondaryAccounts) {
                if (account.getChainName().equals(chainName)) {
                    secondaryAccount.setIsDefault(false);
                }
            }
        }

        // 5. 插入创建好的二级账户
        int cnt = secondaryAccountMapper.insert(secondaryAccount);
        if (cnt != 1) {
            throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_SECONDARY_ACCOUNT_INSERT_ERROR.getCode(), Code.ACCOUNT_MANAGER_SECONDARY_ACCOUNT_INSERT_ERROR.getMessage());
        }
    }

    @Override
    public List<SecondaryAccount> listSecondaryAccount(String identity) {
        return secondaryAccountMapper.selectList(new QueryWrapper<SecondaryAccount>().eq("identity", identity));
    }

    @Override
    public Account getDefaultSecondaryAccount(String identity, String chainName) {
        for (SecondaryAccount account : listSecondaryAccount(identity)) {
            if (account.getChainName().equals(chainName) && account.getIsDefault()) {
                String encryptedPriKey = account.getSecKey();
                String priKey = encryptService.decryptPriKey(encryptedPriKey);
                return new Account(identity, account.getPubKey(), priKey);
            }
        }
        throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_DEFAULT_SECONDARY_ACCOUNT_NOT_FOUND.getCode(),
                Code.ACCOUNT_MANAGER_DEFAULT_SECONDARY_ACCOUNT_NOT_FOUND.getMessage());
    }

    @Override
    public void setDefaultSecondaryAccount(String identity, String pubKey, String chainName) {
        // 1. 列举所有的二级账户
        List<SecondaryAccount> accounts = listSecondaryAccount(identity);

        if (accounts.isEmpty()) {
            throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_SECONDARY_ACCOUNT_NOT_FOUND.getCode(),
                    Code.ACCOUNT_MANAGER_SECONDARY_ACCOUNT_NOT_FOUND.getMessage());
        }

        // 2. 查询公钥为 pubKey 的二级账户
        SecondaryAccount secondaryAccount = secondaryAccountMapper.selectOne(new QueryWrapper<SecondaryAccount>().eq("identity", identity).eq("pub_key", pubKey).eq("chain_name", chainName));

        if (secondaryAccount == null) {
            throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_SECONDARY_ACCOUNT_NOT_FOUND.getCode(),
                    Code.ACCOUNT_MANAGER_SECONDARY_ACCOUNT_NOT_FOUND.getMessage());
        }

        // 3. 将该链的其他二级账户默认账户属性设置为 false
        for (SecondaryAccount account : accounts) {
            if (chainName.equals(account.getChainName())) {
                account.setIsDefault(false);
                secondaryAccountMapper.updateById(account);
            }
        }

        // 4. 将发送的账户设置为 true
        secondaryAccount.setIsDefault(true);
        secondaryAccountMapper.updateById(secondaryAccount);
    }

    @Override
    public List<PrimaryAccount> listAllPrimaryAccount() {
        return primaryAccountMapper.selectList(null);
    }

    @Override
    public List<SecondaryAccount> listAllSecondaryAccount() {
        return secondaryAccountMapper.selectList(null);
    }

    @Override
    public void modifySecondaryRole(String identity, String pubKey, String chainName, Integer role) {
        // 1. 校验 role 字段是否合法
        if (role < 0 || role > 2) {
            throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_SECONDARY_ACCOUNT_ROLE_ERROR.getCode(),
                    Code.ACCOUNT_MANAGER_SECONDARY_ACCOUNT_ROLE_ERROR.getMessage());
        }

        // 2. 查询该账户是否存在
        SecondaryAccount secondaryAccount = secondaryAccountMapper.selectOne(new QueryWrapper<SecondaryAccount>().eq("identity", identity).eq("pub_key", pubKey).eq("chain_name", chainName));

        if (secondaryAccount == null){
            throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_SECONDARY_ACCOUNT_NOT_FOUND.getCode(), Code.ACCOUNT_MANAGER_SECONDARY_ACCOUNT_NOT_FOUND.getMessage());
        }

        // 3. 修改该账户的 role 字段
        secondaryAccount.setRole(role);
        int cnt = secondaryAccountMapper.updateById(secondaryAccount);
        if (cnt != 1) {
            throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_SECONDARY_ACCOUNT_ROLE_MODIFY_ERROR.getCode(), Code.ACCOUNT_MANAGER_SECONDARY_ACCOUNT_ROLE_MODIFY_ERROR.getMessage());
        }
    }

    @Override
    public List<String> listChain(String identity) {
        // 1. 查询获取到一级账户的编号
        if (identity == null || identity.isEmpty()) {
            throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_SENDER_NULL.getCode(), Code.ACCOUNT_REQUEST_SENDER_NULL.getMessage());
        }
        List<IdentityChainMap> list = identityChainMapper.selectList(new QueryWrapper<IdentityChainMap>().eq("identity", identity));

        return list.stream().map(IdentityChainMap::getChainName).collect(Collectors.toList());
    }

    @Override
    public void addChain(String identity, String chainName) {
        // 1. 查询获取到一级账户的编号
        if (identity == null || identity.isEmpty()) {
            throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_SENDER_NULL.getCode(), Code.ACCOUNT_REQUEST_SENDER_NULL.getMessage());
        }
        // 2. 查询是否已经存在该记录
        long count = identityChainMapper.selectCount(
                new QueryWrapper<IdentityChainMap>().eq("identity", identity).eq("chain_name", chainName)
        );

        if (count > 0) {
            throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_IDENTITY_CHAIN_ALREADY_EXISTS.getCode(), Code.ACCOUNT_MANAGER_IDENTITY_CHAIN_ALREADY_EXISTS.getMessage());
        }

        // 3. 插入新的记录
        IdentityChainMap record = new IdentityChainMap();
        record.setIdentity(identity);
        record.setChainName(chainName);

        // 4. 检查插入是否成功
        int cnt = identityChainMapper.insert(record);
        if (cnt != 1) {
            throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_IDENTITY_CHAIN_MAP_INSERT_ERROR.getCode(), Code.ACCOUNT_MANAGER_IDENTITY_CHAIN_MAP_INSERT_ERROR.getMessage());
        }
    }

    @Override
    public void deleteChain(String identity, String chainName) {

        // 1. 查询获取到一级账户的编号
        if (identity == null || identity.isEmpty()) {
            throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_SENDER_NULL.getCode(), Code.ACCOUNT_REQUEST_SENDER_NULL.getMessage());
        }

        // 2. 删除记录
        int cnt = identityChainMapper.delete(
                new QueryWrapper<IdentityChainMap>().eq("identity", identity).eq("chain_name", chainName)
        );

        // 3. 检查删除是否成功
        if (cnt != 1) {
            throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_IDENTITY_CHAIN_MAP_DELETE_ERROR.getCode(), Code.ACCOUNT_MANAGER_IDENTITY_CHAIN_MAP_DELETE_ERROR.getMessage());
        }
    }

    @Override
    public String getPriKey(String identity) {
        PrimaryAccount primaryAccount = primaryAccountMapper.selectOne(new QueryWrapper<PrimaryAccount>().eq("identity", identity));
        if (primaryAccount == null) {
            throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_PRIMARY_ACCOUNT_NOT_FOUND.getCode(), Code.ACCOUNT_MANAGER_PRIMARY_ACCOUNT_NOT_FOUND.getMessage());
        }
        return primaryAccount.getPriKey();
    }
}
