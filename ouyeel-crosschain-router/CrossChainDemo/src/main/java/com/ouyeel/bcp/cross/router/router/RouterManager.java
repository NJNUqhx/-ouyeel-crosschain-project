package com.ouyeel.bcp.cross.router.router;


import com.ouyeel.bcp.cross.router.protocol.Account;
import com.ouyeel.bcp.cross.router.account_manager.service.AccountManagerService;
import com.ouyeel.bcp.cross.router.account_manager.service.ValidationService;
import com.ouyeel.bcp.cross.router.adapter.base.Driver;
import com.ouyeel.bcp.cross.router.adapter.base.PluginBuilder;
import com.ouyeel.bcp.cross.router.common.constants.Code;
import com.ouyeel.bcp.cross.router.common.exception.CrossChainRouterException;
import com.ouyeel.bcp.cross.router.config.RouterConfig;
import com.ouyeel.bcp.cross.router.protocol.CallRequest;
import com.ouyeel.bcp.cross.router.protocol.Transaction;
import com.ouyeel.bcp.cross.router.utils.TransactionUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

import static com.ouyeel.bcp.cross.router.common.constants.OperationType.CALL;
import static com.ouyeel.bcp.cross.router.common.constants.OperationType.SEND_TRANSACTION;

/**
 * 路由管理器
 */
@Data
@Slf4j
@Component
public class RouterManager {
    private ChainManager chainManager;
    private PluginManager pluginManager;
    private DriverManager driverManager;
    // 校验服务
    @Resource
    private ValidationService validationService;

    @Resource
    private AccountManagerService accountManagerService;

    @Autowired
    private RouterConfig routerConfig;

    public RouterManager() {
        this.loadRouterManager();
    }

    /**
     * 自动读取并保存所有链的配置文件和不同链种类的插件
     */
    private void loadRouterManager() {
        log.info("[RouterManager] 初始化开始");
        // 初始化成员变量
        this.chainManager = new ChainManager();
        this.pluginManager = new PluginManager();
        this.driverManager = new DriverManager();
        log.info("[RouterManager] 初始化完成");
    }


    /**
     * 根据资源路径名获取 Driver
     *
     * @param path 资源路径
     * @return 链的 Driver
     */
    public Driver getChainDriver(String path) {
        // 1. 解析路径(如果参数不合法，应当抛出异常)
        String chainName = TransactionUtil.getChain(path);

        // 2. 查找是否存在该链的 driver
        if (driverManager.hasDriver(chainName)) {
            return driverManager.getDriver(chainName);
        }

        // 3. 根据链名，查找该链的配置参数
        if (!chainManager.hasChain(chainName)) {
            // 抛出异常
            throw new CrossChainRouterException(Code.CHAIN_NOT_FOUND);
        }
        Chain chain = chainManager.getChain(chainName);

        // 4. 根据链的种类，查找该链的插件
        if (!pluginManager.hasBuilder(chain.getType())) {
            // 抛出异常
            throw new CrossChainRouterException(Code.PLUGIN_NOT_FOUND.getCode(), Code.PLUGIN_NOT_FOUND.getMessage());
        }
        PluginBuilder pluginBuilder = pluginManager.getPluginBuilder(chain.getType());

        // 5. 构造链的 driver
        Driver driver = pluginBuilder.newDriver(chain.properties);
        if (driver == null){
            throw new CrossChainRouterException(Code.ADAPTER_DRIVER_INIT_ERROR.getCode(), Code.ADAPTER_DRIVER_INIT_ERROR.getMessage());
        }

        driverManager.addDriver(chainName, driver);

        return driver;
    }

    /**
     * 处理应用层转发的 sendTransaction 请求
     *
     * @param tx       交易体
     * @param callback 回执
     */
    public void sendTransaction(Transaction tx, Driver.ReceiptCallback callback) {
        try {
            Driver driver = getChainDriver(tx.getPath());
            String chainName = TransactionUtil.getChain(tx.getPath());

            // 校验签名
            if (routerConfig.getSignatureValidation()) {
                log.debug("[RouterManager] 执行签名校验");
                validationService.verifySignature(tx.getSender(), tx);
            }

            // 校验一级账户访问权限
            if (routerConfig.getPrimaryAccountAccessValidation()) {
                log.debug("[RouterManager] 执行一级账户访问权限校验");
                validationService.validatePrimaryAccountAccess(tx.getSender(), chainName);
            }

            // 校验二级账户执行权限
            if (routerConfig.getSecondaryAccountRoleValidation()) {
                log.debug("[RouterManager] 执行二级账户执行权限校验");
                validationService.validateSecondaryAccountRole(tx.getSender(), chainName, SEND_TRANSACTION);
            }

            // 获取二级账户
            Account account = accountManagerService.getDefaultSecondaryAccount(tx.getSender(), chainName);

            // 调用 Driver 执行 sendTransaction
            log.info("[RouterManager] 转发 sendTransaction 请求到链 {}", chainName);
            driver.sendTransaction(account, tx, callback);

        } catch (CrossChainRouterException e) {
            log.error("[RouterManager] 处理异常 - 错误码: {}, 错误信息: {}", e.getCode(), e.getMessage());
            callback.onResponse(e.getCode(), e.getMessage(), null);
        }  catch (Exception e) {
            log.error("[RouterManager] 处理未预期异常: {}", e.getMessage());
            callback.onResponse(Code.UNEXPECTED_ERROR.getCode(), e.getMessage(), null);
        }

    }



    /**
     * 处理应用层转发的 call 请求
     *
     * @param callRequest 请求体
     * @param callback    回执
     */
    public void call(CallRequest callRequest, Driver.CallResponseCallback callback) {
        try {
            Driver driver = getChainDriver(callRequest.getPath());
            String chainName = TransactionUtil.getChain(callRequest.getPath());

            // 校验签名
            if (routerConfig.getSignatureValidation()) {
                log.debug("[RouterManager] 执行签名校验");
                validationService.verifySignature(callRequest.getSender(), callRequest);
            }

            // 校验一级账户访问权限
            if (routerConfig.getPrimaryAccountAccessValidation()) {
                log.debug("[RouterManager] 执行一级账户访问权限校验");
                validationService.validatePrimaryAccountAccess(callRequest.getSender(), chainName);
            }

            // 校验二级账户执行权限
            if (routerConfig.getSecondaryAccountRoleValidation()) {
                log.debug("[RouterManager] 执行二级账户执行权限校验");
                validationService.validateSecondaryAccountRole(callRequest.getSender(), chainName, CALL);
            }

            // 获取二级账户
            Account account = accountManagerService.getDefaultSecondaryAccount(callRequest.getSender(), chainName);

            // 调用 Driver 执行 call
            log.info("[RouterManager] 转发 call 请求到链 {}", chainName);
            driver.call(account, callRequest, callback);

        } catch (CrossChainRouterException e) {
            log.error("[RouterManager] 处理异常 - 错误码: {}, 错误信息: {}", e.getCode(), e.getMessage());
            callback.onResponse(e.getCode(), e.getMessage(), null);
        }  catch (Exception e) {
            log.error("[RouterManager] 处理未预期异常: {}", e.getMessage());
            callback.onResponse(Code.UNEXPECTED_ERROR.getCode(), e.getMessage(), null);
        }
    }

}

