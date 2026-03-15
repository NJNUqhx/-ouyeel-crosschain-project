package com.ouyeel.bcp.cross.router.account_manager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ouyeel.bcp.cross.router.account_manager.entity.IdentityChainMap;
import com.ouyeel.bcp.cross.router.account_manager.entity.PrimaryAccount;
import com.ouyeel.bcp.cross.router.account_manager.entity.SecondaryAccount;
import com.ouyeel.bcp.cross.router.account_manager.mapper.IdentityChainMapper;
import com.ouyeel.bcp.cross.router.account_manager.mapper.PrimaryAccountMapper;
import com.ouyeel.bcp.cross.router.account_manager.mapper.SecondaryAccountMapper;
import com.ouyeel.bcp.cross.router.account_manager.service.ValidationService;
import com.ouyeel.bcp.cross.router.common.constants.Code;
import com.ouyeel.bcp.cross.router.common.exception.CrossChainRouterException;
import com.ouyeel.bcp.cross.router.protocol.AccountRequest;
import com.ouyeel.bcp.cross.router.utils.AccountUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ValidationServiceImpl implements ValidationService {
    // role 最大值 和 最小值
    public static final Integer MAX_ROLE = 2;
    public static final Integer MIN_ROLE = 0;

    @Autowired
    private PrimaryAccountMapper primaryAccountMapper;

    @Autowired
    private SecondaryAccountMapper secondaryAccountMapper;

    @Autowired
    private IdentityChainMapper identityChainMapper;


    @Override
    public byte[] signAccountRequest(String priKey, AccountRequest accountRequest) {
        return AccountUtil.signData(priKey, accountRequest);
    }

    @Override
    public String getPrimaryAccountPubKey(String identity) {
        if (identity == null || identity.length() == 0) {
            throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_SENDER_NULL.getCode(), Code.ACCOUNT_REQUEST_SENDER_NULL.getMessage());
        }
        //// System.out.println("identity:"+identity);
        // 使用 QueryWrapper 查询数据库中的公钥
        PrimaryAccount primaryAccount = primaryAccountMapper.selectOne(
                new QueryWrapper<PrimaryAccount>().eq("identity", identity)
        );

        // 检查查询结果是否为空
        if (primaryAccount == null) {
            log.error("primaryAccount is null");
            throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_PRIMARY_ACCOUNT_NOT_FOUND.getCode(),
                    Code.ACCOUNT_MANAGER_PRIMARY_ACCOUNT_NOT_FOUND.getMessage());
        }
        // 返回公钥
        return primaryAccount.getPubKey();
    }

    @Override
    public void verifySignature(String sender, String originalData, byte[] signedData) {
        String pubKey = getPrimaryAccountPubKey(sender);
        if (!AccountUtil.verifySignature(pubKey, originalData, signedData)) {
            throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_SIGNATURE_VERIFICATION_FAILED.getCode(),
                    Code.ACCOUNT_REQUEST_SIGNATURE_VERIFICATION_FAILED.getMessage());
        }
    }

    @Override
    public void verifySignature(String sender, Object object) {
        String pubKey = getPrimaryAccountPubKey(sender);
        if (!AccountUtil.verifySignature(pubKey, object)) {
            throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_SIGNATURE_VERIFICATION_FAILED.getCode(),
                    Code.ACCOUNT_REQUEST_SIGNATURE_VERIFICATION_FAILED.getMessage());
        }
    }

    @Override
    public void validatePrimaryAccountIdentity(String identity) {
        if (identity == null || identity.isEmpty()) {
            throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_SENDER_NULL.getCode(), Code.ACCOUNT_REQUEST_SENDER_NULL.getMessage());
        }

        // 使用 QueryWrapper 查询数据库中的公钥
        PrimaryAccount primaryAccount = primaryAccountMapper.selectOne(
                new QueryWrapper<PrimaryAccount>().eq("identity", identity)
        );

        // 检查查询结果是否为空
        if (primaryAccount == null) {
            throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_PRIMARY_ACCOUNT_NOT_FOUND.getCode(),
                    Code.ACCOUNT_MANAGER_PRIMARY_ACCOUNT_NOT_FOUND.getMessage());
        }
        if (!primaryAccount.getIsAdmin()) {
            throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_PRIMARY_ACCOUNT_IDENTITY_VALIDATION_FAILED.getCode(),
                    Code.ACCOUNT_MANAGER_PRIMARY_ACCOUNT_IDENTITY_VALIDATION_FAILED.getMessage());
        }
    }

    @Override
    public void validatePrimaryAccountAccess(String sender, String chainName) {
        QueryWrapper<IdentityChainMap> wrapper = new QueryWrapper<>();
        wrapper.eq("identity", sender).eq("chain_name", chainName);
        IdentityChainMap identityChainMap = identityChainMapper.selectOne(wrapper);
        if (identityChainMap == null) {
            throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_PRIMARY_ACCOUNT_ACCESS_VALIDATION_FAILED.getCode(),
                    Code.ACCOUNT_MANAGER_PRIMARY_ACCOUNT_ACCESS_VALIDATION_FAILED.getMessage());
        }
    }

    @Override
    public void validateSecondaryAccountRole(String sender, String chainName, Integer type) {
        // 1. 查询二级账户
        SecondaryAccount secondaryAccount = secondaryAccountMapper.selectOne(new QueryWrapper<SecondaryAccount>().eq("identity", sender).eq("chain_name", chainName).eq("is_default", true));


        if (secondaryAccount == null) {
            throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_SECONDARY_ACCOUNT_NOT_FOUND.getCode(),
                    Code.ACCOUNT_MANAGER_SECONDARY_ACCOUNT_NOT_FOUND.getMessage());
        }

        Integer role = secondaryAccount.getRole();

        // 5. 检查 role 参数的合法性
        if (type < MIN_ROLE || type > MAX_ROLE) {
            throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_TYPE_ERROR.getCode(),
                    Code.ACCOUNT_REQUEST_TYPE_ERROR.getMessage());
        }

        // 6. 比较二级账户的 role 跟 type 的大小
        if (role < type) {
            throw new CrossChainRouterException(Code.ACCOUNT_MANAGER_SECONDARY_ACCOUNT_ROLE_VALIDATION_FAILED.getCode(),
                    Code.ACCOUNT_MANAGER_SECONDARY_ACCOUNT_ROLE_VALIDATION_FAILED.getMessage());
        }
    }
}
