package com.ouyeel.bcp.cross.router.account_manager.controller;

import com.ouyeel.bcp.cross.router.account_manager.entity.PrimaryAccount;
import com.ouyeel.bcp.cross.router.account_manager.entity.SecondaryAccount;
import com.ouyeel.bcp.cross.router.account_manager.service.AccountManagerService;
import com.ouyeel.bcp.cross.router.account_manager.service.EncryptService;
import com.ouyeel.bcp.cross.router.account_manager.service.ValidationService;
import com.ouyeel.bcp.cross.router.config.RouterConfig;
import com.ouyeel.bcp.cross.router.utils.AccountUtil;
import com.ouyeel.bcp.cross.router.common.constants.Code;
import com.ouyeel.bcp.cross.router.common.constants.OperationType;
import com.ouyeel.bcp.cross.router.common.exception.CrossChainRouterException;
import com.ouyeel.bcp.cross.router.protocol.AccountMethod;
import com.ouyeel.bcp.cross.router.protocol.AccountRequest;
import com.ouyeel.bcp.cross.router.protocol.AccountResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * 账户管理控制层
 */
@Slf4j
@RestController
@Validated
@RequestMapping("/api/account")
public class AccountManagerController {
    @Resource
    private AccountManagerService accountManagerService;

    @Resource
    private ValidationService validationService;

    @Resource
    private EncryptService encryptService;

    @Autowired
    private RouterConfig routerConfig;

    @PostMapping("/register")
    public AccountResponse processAccountRegister(@Valid @RequestBody AccountRequest accountRequest) {
        log.info("AccountManager: /api/account/register 接收到请求");
        log.info(accountRequest.toString());
        AccountResponse accountResponse = new AccountResponse(Code.ACCOUNT_MANAGER_SUCCESS.getCode(), Code.ACCOUNT_MANAGER_SUCCESS.getMessage(), null);
        try {
            String method = accountRequest.getMethod();
            // 检查 method
            switch (method) {
                case AccountMethod.REGISTER_PRIMARY_ACCOUNT: {
                    String[] args = accountRequest.getArgs();
                    // 存储加密后的私钥
                    if (args.length == 3) {
                        String encryptedPriKey = encryptService.encryptPriKey(args[2]);
                        accountManagerService.registerPrimaryAccount(args[0], args[1], encryptedPriKey);
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.INIT_PRIMARY_ACCOUNT: {
                    String[] args = accountRequest.getArgs();

                    if (args.length == 1) {
                        // 随机生成一对公私钥
                        List<String> keyPair = AccountUtil.generateKeyPair();
                        String pubKey = keyPair.get(0);
                        String secKey = keyPair.get(1);

                        String encryptedPriKey = encryptService.encryptPriKey(secKey);
                        accountManagerService.registerPrimaryAccount(args[0], pubKey, encryptedPriKey);

                        String[] res = new String[3];
                        res[0] = args[0];
                        res[1] = pubKey;
                        res[2] = secKey;
                        accountResponse.setResult(res);
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                default: {
                    throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_METHOD_ERROR.getCode(), Code.ACCOUNT_REQUEST_METHOD_ERROR.getMessage());
                }
            }

        } catch (CrossChainRouterException CrossChainRouterException) {
            return new AccountResponse(CrossChainRouterException.getCode(), CrossChainRouterException.getMessage(), null);
        }
        return accountResponse;
    }

    @PostMapping("/user")
    public AccountResponse processUserAccountRequest(@Valid @RequestBody AccountRequest accountRequest) {
        log.info("AccountManager: /api/account/user 接收到请求");
        log.info(accountRequest.toString());

        AccountResponse accountResponse = new AccountResponse(Code.ACCOUNT_MANAGER_SUCCESS.getCode(), Code.ACCOUNT_MANAGER_SUCCESS.getMessage(), null);

        try {
            String method = accountRequest.getMethod();
            String[] args = accountRequest.getArgs();
            String sender = accountRequest.getSender();

            // 校验 accountRequest 签名
            if (routerConfig.getAccountSignatureValidation()) {
                validationService.verifySignature(sender, accountRequest);
            }

            // 处理方法
            log.info("AccountManager: 处理方法 " + method);
            switch (method) {
                case AccountMethod.REGISTER_SECONDARY_ACCOUNT: {
                    if (args.length == 4) {
                        /**
                         * 公钥、私钥、链名、签名类型、默认账户
                         */
                        String encryptedPriKey = encryptService.encryptPriKey(args[1]);
                        accountManagerService.registerSecondaryAccount(sender, args[0], encryptedPriKey, args[2], args[3], OperationType.GENERAL);
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.GET_PRIMARY_ACCOUNT: {
                    if (args.length == 0) {
                        PrimaryAccount account = accountManagerService.getPrimaryAccount(sender);
                        if (account != null) {
                            accountResponse.setResult(new String[]{account.toString()});
                        }
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.DELETE_PRIMARY_ACCOUNT: {
                    if (args.length == 0) {
                        accountManagerService.deletePrimaryAccount(sender);
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.LIST_SECONDARY_ACCOUNT: {
                    if (args.length == 0) {
                        List<SecondaryAccount> accounts = accountManagerService.listSecondaryAccount(sender);
                        if (accounts != null) {
                            String[] res = new String[accounts.size()];
                            for (int i = 0; i < accounts.size(); i++) {
                                res[i] = accounts.get(i).toString();
                            }
                            accountResponse.setResult(res);
                        }
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.DELETE_SECONDARY_ACCOUNT: {
                    if (args.length == 2) {
                        accountManagerService.deleteSecondaryAccount(sender, args[0], args[1]);
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.SET_DEFAULT_SECONDARY_ACCOUNT: {
                    if (args.length == 2) {
                        accountManagerService.setDefaultSecondaryAccount(sender, args[0], args[1]);
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.LIST_CHAIN: {
                    if (args.length == 0) {
                        List<String> chains = accountManagerService.listChain(sender);
                        if (chains != null) {
                            String[] res = new String[chains.size()];
                            for (int i = 0; i < chains.size(); i++) {
                                res[i] = chains.get(i);
                            }
                            accountResponse.setResult(res);
                        }
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                default: {
                    throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_METHOD_ERROR.getCode(), Code.ACCOUNT_REQUEST_METHOD_ERROR.getMessage());
                }
            }
        } catch (CrossChainRouterException e) {
            log.error("AccountManager: /api/account/user 返回错误响应");
            log.error(e.getMessage());
            return new AccountResponse(e.getCode(), e.getMessage(), null);
        } catch (Exception e) {
            log.error("AccountManager: /api/account/user 返回错误响应");
            log.error(e.getMessage());
            return new AccountResponse(Code.UNEXPECTED_ERROR.getCode(), Code.UNEXPECTED_ERROR.getMessage(), null);
        }

        log.info("AccountManager: /api/account/user 返回响应");
        log.info(accountResponse.toString());
        return accountResponse;
    }

    /**
     * 处理普通用户账户请求
     *
     * @param accountRequest 请求体
     * @return 响应体
     */
    @PostMapping("/user/test")
    public AccountResponse processUserAccountRequestWithoutVerify(@Valid @RequestBody AccountRequest accountRequest) {
        log.info("AccountManager: /api/account/user/test 接收到请求");
        log.info(accountRequest.toString());

        AccountResponse accountResponse = new AccountResponse(Code.ACCOUNT_MANAGER_SUCCESS.getCode(), Code.ACCOUNT_MANAGER_SUCCESS.getMessage(), null);

        try {
            String method = accountRequest.getMethod();
            String[] args = accountRequest.getArgs();
            String sender = accountRequest.getSender();

            log.info("AccountManager: 处理方法 " + method);
            switch (method) {
                case AccountMethod.REGISTER_SECONDARY_ACCOUNT: {
                    if (args.length == 4) {
                        /**
                         * 公钥、私钥、链名、签名类型、默认账户
                         */
                        String encryptedPriKey = encryptService.encryptPriKey(args[1]);
                        accountManagerService.registerSecondaryAccount(sender, args[0], encryptedPriKey, args[2], args[3], OperationType.GENERAL);
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.GET_PRIMARY_ACCOUNT: {
                    if (args.length == 0) {
                        PrimaryAccount account = accountManagerService.getPrimaryAccount(sender);
                        if (account != null) {
                            accountResponse.setResult(new String[]{account.toString()});
                        }
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.DELETE_PRIMARY_ACCOUNT: {
                    if (args.length == 0) {
                        accountManagerService.deletePrimaryAccount(sender);
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.LIST_SECONDARY_ACCOUNT: {
                    if (args.length == 0) {
                        List<SecondaryAccount> accounts = accountManagerService.listSecondaryAccount(sender);
                        if (accounts != null) {
                            String[] res = new String[accounts.size()];
                            for (int i = 0; i < accounts.size(); i++) {
                                res[i] = accounts.get(i).toString();
                            }
                            accountResponse.setResult(res);
                        }
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.DELETE_SECONDARY_ACCOUNT: {
                    if (args.length == 2) {
                        accountManagerService.deleteSecondaryAccount(sender, args[0], args[1]);
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.SET_DEFAULT_SECONDARY_ACCOUNT: {
                    if (args.length == 2) {
                        accountManagerService.setDefaultSecondaryAccount(sender, args[0], args[1]);
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.LIST_CHAIN: {
                    if (args.length == 0) {
                        List<String> chains = accountManagerService.listChain(sender);
                        if (chains != null) {
                            String[] res = new String[chains.size()];
                            for (int i = 0; i < chains.size(); i++) {
                                res[i] = chains.get(i);
                            }
                            accountResponse.setResult(res);
                        }
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                default: {
                    throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_METHOD_ERROR.getCode(), Code.ACCOUNT_REQUEST_METHOD_ERROR.getMessage());
                }
            }
        } catch (CrossChainRouterException e) {
            log.error("AccountManager: /api/account/user/test 返回错误响应");
            log.error(e.getMessage());
            return new AccountResponse(e.getCode(), e.getMessage(), null);
        } catch (Exception e) {
            log.error("AccountManager: /api/account/user/test 返回错误响应");
            log.error(e.getMessage());
            e.printStackTrace();
            return new AccountResponse(Code.UNEXPECTED_ERROR.getCode(), Code.UNEXPECTED_ERROR.getMessage(), null);
        }

        log.info("AccountManager: /api/account/user/test 返回响应");
        log.info(accountResponse.toString());
        return accountResponse;
    }

    @PostMapping("/admin")
    public AccountResponse processAdminAccountRequest(@Valid @RequestBody AccountRequest accountRequest) {
        log.info("AccountManager: /api/account/admin 接收到请求");
        log.info(accountRequest.toString());

        AccountResponse accountResponse = new AccountResponse(Code.ACCOUNT_MANAGER_SUCCESS.getCode(), Code.ACCOUNT_MANAGER_SUCCESS.getMessage(), null);

        try {
            String method = accountRequest.getMethod();
            String[] args = accountRequest.getArgs();
            String sender = accountRequest.getSender();

            // 校验 管理员身份
            validationService.validatePrimaryAccountIdentity(sender);

            // 校验 accountRequest 签名
            if (routerConfig.getAccountSignatureValidation()) {
                validationService.verifySignature(sender, accountRequest);
            }
                // 根据 method 调用对应的方法
            switch (method) {
                case AccountMethod.LIST_ALL_PRIMARY_ACCOUNT: {
                    if (args.length == 0) {
                        List<PrimaryAccount> accounts = accountManagerService.listAllPrimaryAccount();
                        if (accounts != null) {
                            String[] res = new String[accounts.size()];
                            for (int i = 0; i < accounts.size(); i++) {
                                res[i] = accounts.get(i).toString();
                            }
                            accountResponse.setResult(res);
                        }
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.DELETE_USER_PRIMARY_ACCOUNT: {
                    if (args.length == 1) {
                        accountManagerService.deletePrimaryAccount(args[0]);
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.GET_USER_PRIMARY_ACCOUNT: {
                    if (args.length == 1) {
                        PrimaryAccount account = accountManagerService.getPrimaryAccount(args[0]);
                        if (account != null) {
                            accountResponse.setResult(new String[]{account.toString()});
                        }
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.LIST_ALL_SECONDARY_ACCOUNT: {
                    if (args.length == 0) {
                        List<SecondaryAccount> accounts = accountManagerService.listAllSecondaryAccount();
                        if (accounts != null) {
                            String[] res = new String[accounts.size()];
                            for (int i = 0; i < accounts.size(); i++) {
                                res[i] = accounts.get(i).toString();
                            }
                            accountResponse.setResult(res);
                        }
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }

                    break;
                }

                case AccountMethod.LIST_USER_SECONDARY_ACCOUNT: {
                    if (args.length == 1) {
                        List<SecondaryAccount> accounts = accountManagerService.listSecondaryAccount(args[0]);
                        if (accounts != null) {
                            String[] res = new String[accounts.size()];
                            for (int i = 0; i < accounts.size(); i++) {
                                res[i] = accounts.get(i).toString();
                            }
                            accountResponse.setResult(res);
                        }
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.LIST_SECONDARY_ACCOUNT: {
                    if (args.length == 1) {
                        List<SecondaryAccount> accounts = accountManagerService.listSecondaryAccount(args[0]);
                        if (accounts != null) {
                            String[] res = new String[accounts.size()];
                            for (int i = 0; i < accounts.size(); i++) {
                                res[i] = accounts.get(i).toString();
                            }
                            accountResponse.setResult(res);
                        }
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.DELETE_USER_SECONDARY_ACCOUNT: {
                    if (args.length == 3) {
                        accountManagerService.deleteSecondaryAccount(args[0], args[1], args[2]);
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.MODE_SECONDARY_ROLE: {
                    if (args.length == 4) {
                        accountManagerService.modifySecondaryRole(args[0], args[1], args[2], Integer.valueOf(args[3]));
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.LIST_USER_CHAIN: {
                    if (args.length == 1) {
                        List<String> chains = accountManagerService.listChain(args[0]);
                        if (chains != null) {
                            String[] res = new String[chains.size()];
                            for (int i = 0; i < chains.size(); i++) {
                                res[i] = chains.get(i);
                            }
                            accountResponse.setResult(res);
                        }
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.ADD_CHAIN: {
                    if (args.length == 2) {
                        accountManagerService.addChain(args[0], args[1]);
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.DELETE_CHAIN: {
                    if (args.length == 2) {
                        accountManagerService.deleteChain(args[0], args[1]);
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.PRIMARY_ACCOUNT_IDENTITY_VALIDATION: {
                    if (args.length == 1) {
                        validationService.validatePrimaryAccountIdentity(args[0]);
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.PRIMARY_ACCOUNT_ACCESS_VALIDATION: {
                    if (args.length == 2) {
                        validationService.validatePrimaryAccountAccess(args[0], args[1]);
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.SECONDARY_ACCOUNT_ROLE_VALIDATION: {
                    if (args.length == 3) {
                        validationService.validateSecondaryAccountRole(args[0], args[1], Integer.valueOf(args[2]));
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }


                default: {
                    throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_METHOD_ERROR.getCode(), Code.ACCOUNT_REQUEST_METHOD_ERROR.getMessage());
                }
            }

        } catch (CrossChainRouterException crossChainRouterException) {
            return new AccountResponse(crossChainRouterException.getCode(), crossChainRouterException.getMessage(), null);
        } catch (Exception exception) {
            return new AccountResponse(Code.UNEXPECTED_ERROR.getCode(), Code.UNEXPECTED_ERROR.getMessage(), null);
        }

        log.info("AccountManager: /api/account/admin/test 返回结果");
        log.info(accountResponse.toString());
        return accountResponse;
    }

    @PostMapping("/admin/test")
    public AccountResponse processAdminAccountRequestWithoutVerify(@Valid @RequestBody AccountRequest accountRequest) {
        log.info("AccountManager: /api/account/admin/test 接收到请求");
        log.info(accountRequest.toString());

        AccountResponse accountResponse = new AccountResponse(Code.ACCOUNT_MANAGER_SUCCESS.getCode(), Code.ACCOUNT_MANAGER_SUCCESS.getMessage(), null);

        try {
            String sender = accountRequest.getSender();
            String method = accountRequest.getMethod();
            String[] args = accountRequest.getArgs();

            validationService.validatePrimaryAccountIdentity(sender);

            // 根据 method 调用方法
            switch (method) {
                case AccountMethod.LIST_ALL_PRIMARY_ACCOUNT: {
                    if (args.length == 0) {
                        List<PrimaryAccount> accounts = accountManagerService.listAllPrimaryAccount();
                        if (accounts != null) {
                            String[] res = new String[accounts.size()];
                            for (int i = 0; i < accounts.size(); i++) {
                                res[i] = accounts.get(i).toString();
                            }
                            accountResponse.setResult(res);
                        }
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.DELETE_USER_PRIMARY_ACCOUNT: {
                    if (args.length == 1) {
                        accountManagerService.deletePrimaryAccount(args[0]);
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.GET_USER_PRIMARY_ACCOUNT: {
                    if (args.length == 1) {
                        PrimaryAccount account = accountManagerService.getPrimaryAccount(args[0]);
                        if (account != null) {
                            accountResponse.setResult(new String[]{account.toString()});
                        }
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.LIST_ALL_SECONDARY_ACCOUNT: {
                    if (args.length == 0) {
                        List<SecondaryAccount> accounts = accountManagerService.listAllSecondaryAccount();
                        if (accounts != null) {
                            String[] res = new String[accounts.size()];
                            for (int i = 0; i < accounts.size(); i++) {
                                res[i] = accounts.get(i).toString();
                            }
                            accountResponse.setResult(res);
                        }
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }

                    break;
                }

                case AccountMethod.LIST_USER_SECONDARY_ACCOUNT: {
                    if (args.length == 1) {
                        List<SecondaryAccount> accounts = accountManagerService.listSecondaryAccount(args[0]);
                        if (accounts != null) {
                            String[] res = new String[accounts.size()];
                            for (int i = 0; i < accounts.size(); i++) {
                                res[i] = accounts.get(i).toString();
                            }
                            accountResponse.setResult(res);
                        }
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.LIST_SECONDARY_ACCOUNT: {
                    if (args.length == 1) {
                        List<SecondaryAccount> accounts = accountManagerService.listSecondaryAccount(args[0]);
                        if (accounts != null) {
                            String[] res = new String[accounts.size()];
                            for (int i = 0; i < accounts.size(); i++) {
                                res[i] = accounts.get(i).toString();
                            }
                            accountResponse.setResult(res);
                        }
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.DELETE_USER_SECONDARY_ACCOUNT: {
                    if (args.length == 3) {
                        accountManagerService.deleteSecondaryAccount(args[0], args[1], args[2]);
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.MODE_SECONDARY_ROLE: {
                    if (args.length == 4) {
                        accountManagerService.modifySecondaryRole(args[0], args[1], args[2], Integer.valueOf(args[3]));
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.LIST_USER_CHAIN: {
                    if (args.length == 1) {
                        List<String> chains = accountManagerService.listChain(args[0]);
                        if (chains != null) {
                            String[] res = new String[chains.size()];
                            for (int i = 0; i < chains.size(); i++) {
                                res[i] = chains.get(i);
                            }
                            accountResponse.setResult(res);
                        }
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.ADD_CHAIN: {
                    if (args.length == 2) {
                        accountManagerService.addChain(args[0], args[1]);
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.DELETE_CHAIN: {
                    if (args.length == 2) {
                        accountManagerService.deleteChain(args[0], args[1]);
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.PRIMARY_ACCOUNT_IDENTITY_VALIDATION: {
                    if (args.length == 1) {
                        validationService.validatePrimaryAccountIdentity(args[0]);
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.PRIMARY_ACCOUNT_ACCESS_VALIDATION: {
                    if (args.length == 2) {
                        validationService.validatePrimaryAccountAccess(args[0], args[1]);
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }

                case AccountMethod.SECONDARY_ACCOUNT_ROLE_VALIDATION: {
                    if (args.length == 3) {
                        validationService.validateSecondaryAccountRole(args[0], args[1], Integer.valueOf(args[2]));
                    } else {
                        throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_ARGS_ERROR.getCode(), Code.ACCOUNT_REQUEST_ARGS_ERROR.getMessage());
                    }
                    break;
                }


                default: {
                    throw new CrossChainRouterException(Code.ACCOUNT_REQUEST_METHOD_ERROR.getCode(), Code.ACCOUNT_REQUEST_METHOD_ERROR.getMessage());
                }
            }


        } catch (CrossChainRouterException crossChainRouterException) {
            crossChainRouterException.printStackTrace();
            log.error("AccountManager: /api/account/admin/test 返回错误响应");
            log.error(crossChainRouterException.getMessage());
            return new AccountResponse(crossChainRouterException.getCode(), crossChainRouterException.getMessage(), null);
        } catch (Exception exception) {
            log.error("AccountManager: /api/account/admin/test 返回错误响应");
            log.error(exception.getMessage());
            // 1. 类型转换错误
            return new AccountResponse(Code.UNEXPECTED_ERROR.getCode(), Code.UNEXPECTED_ERROR.getMessage(), null);
        }

        log.info("AccountManager: /api/account/admin/test 返回响应");
        log.info(accountResponse.toString());
        return accountResponse;
    }
}
