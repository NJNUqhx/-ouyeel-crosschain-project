package com.ouyeel.bcp.cross.evidence.application;

import com.ouyeel.bcp.cross.evidence.protocol.AccountRequest;
import com.ouyeel.bcp.cross.evidence.protocol.AccountResponse;
import com.ouyeel.bcp.cross.evidence.sdk.AccountSDK;
import com.ouyeel.bcp.cross.evidence.utils.AccountUtil;
import org.junit.jupiter.api.Test;

public class AccountSDKDemo {
    // 指定应用层 url
    private static final String remoteBaseUrl = "http://172.23.166.117:8099";
    // 初始化 SDK 实例
    private static final AccountSDK accountSDK = new AccountSDK(remoteBaseUrl);

    // 用户一级账户的私钥 注意数据库中存储的加密后的，这里需要的是未加密的私钥
    private static final String priKey = "MIGTAgEAMBMGByqGSM49AgEGCCqBHM9VAYItBHkwdwIBAQQggc/FO0OpuFFZYY1T9u6Fxe7mw9J4EhvnZQbxCiJY4xygCgYIKoEcz1UBgi2hRANCAASicsp2qlTMDInw8bKdR8xUwQbwjXdAegK5r2/r5foRjsTltun1Fr7wAbkfclTQeKr4l2TtO7+Aa4Wr6B2mcnd2";

    // @Test
    public void sendRegisterAccountRequest() {
        AccountRequest accountRequest = new AccountRequest();
        // 填写欧冶操作手册账户管理中的方法名
        accountRequest.setMethod("initAccount");
        // 填写参数
        accountRequest.setArgs(new String[]{"user-Test"});
        // 填写发送方
        accountRequest.setSender("user-Test");
        // 注册方法不需要签名

        try {
            AccountResponse accountResponse = accountSDK.sendRegisterAccountRequest(accountRequest);
            System.out.println("[AccountSDK] 回执: " + accountResponse);
        } catch (Exception e) {
            //e.printStackTrace();
        }
    }

    // @Test
    public void sendUserAccountRequest() {
        AccountRequest accountRequest = new AccountRequest();
        // 填写欧冶操作手册账户管理中的方法名
        accountRequest.setMethod("getPrimaryAccount");
        // 填写参数
        accountRequest.setArgs(null);
        // 填写发送方
        accountRequest.setSender("user-CarbonTag");
        // 签名
        accountRequest.setSign(AccountUtil.encodeByteArray(AccountUtil.signData(priKey, accountRequest)));

        try {
            AccountResponse accountResponse = accountSDK.sendUserAccountRequest(accountRequest);
            System.out.println("[AccountSDK] 回执: " + accountResponse);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // @Test
    public void sendAdminAccountRequest() {
        AccountRequest accountRequest = new AccountRequest();
        // 填写欧冶操作手册账户管理中的方法名
        accountRequest.setMethod("getUserPrimaryAccount");
        // 填写参数
        accountRequest.setArgs(null);
        // 填写发送方，确保 sender 是管理员身份
        accountRequest.setSender("admin");
        // 签名
        accountRequest.setSign(AccountUtil.encodeByteArray(AccountUtil.signData(priKey, accountRequest)));

        try {
            AccountResponse accountResponse = accountSDK.sendAdminAccountRequest(accountRequest);
            System.out.println("[AccountSDK] 回执: " + accountResponse);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
