//package com.ouyeel.bcp.cross.evidence.application;
//
//import com.ouyeel.bcp.cross.evidence.application.entity.dto.*;
//import com.ouyeel.bcp.cross.evidence.application.entity.request.CreateEvidenceRequest;
//import com.ouyeel.bcp.cross.evidence.application.entity.request.QueryEvidenceRequest;
//import com.ouyeel.bcp.cross.evidence.application.entity.request.SubscribeNotificationRequest;
//import com.ouyeel.bcp.cross.evidence.application.entity.request.UnsubscribeNotificationRequest;
//import com.ouyeel.bcp.cross.evidence.application.sdk.CrossChainSDK;
//import com.ouyeel.bcp.cross.evidence.protocol.CallResponse;
//import com.ouyeel.bcp.cross.evidence.protocol.Receipt;
//import com.ouyeel.bcp.cross.evidence.utils.AccountUtil;
//import com.ouyeel.bcp.cross.evidence.utils.DatetimeUtil;
//import org.junit.jupiter.api.Test;
//
//import java.util.ArrayList;
//import java.util.List;
//
//public class CrossChainSDKDemo {
//
//    // 指定应用层 url
//    private static final String remoteBaseUrl = "http://172.23.166.117:8099";
//    // 初始化 SDK 实例
//    private static final CrossChainSDK crossChainSDK = new CrossChainSDK(remoteBaseUrl);
//
//    // 用户一级账户的私钥 注意数据库中存储的加密后的，这里需要的是未加密的私钥
//    private static final String priKey = "MIGTAgEAMBMGByqGSM49AgEGCCqBHM9VAYItBHkwdwIBAQQggc/FO0OpuFFZYY1T9u6Fxe7mw9J4EhvnZQbxCiJY4xygCgYIKoEcz1UBgi2hRANCAASicsp2qlTMDInw8bKdR8xUwQbwjXdAegK5r2/r5foRjsTltun1Fr7wAbkfclTQeKr4l2TtO7+Aa4Wr6B2mcnd2";
//
////    // @Test
//    public void createEvidence() {
//        CreateEvidenceRequest createEvidenceRequest = new CreateEvidenceRequest();
//        // systemId 和 requestSn 是不能重复
//        createEvidenceRequest.setSystemId("systemId" + System.currentTimeMillis());
//        createEvidenceRequest.setRequestSn("requestSn" + System.currentTimeMillis());
//        // 业务类型 cita链的配置文件中应该包含对应类型的业务信息
//        createEvidenceRequest.setBusinessType("CarbonTag");
//        createEvidenceRequest.setBusinessTime(DatetimeUtil.getCurrentDatetime());
//        // 与数据库表格中的字段一一对应
//        createEvidenceRequest.setBusinessData("{\"ACCOUNTING_DATE_END\":\"2027-09-22\",\"CERTIFICATION_AUTHORITY\":\"北京国金衡信认证有限公司\",\"CERTIFICATION_LOGO_UID\":\"1953\",\"CERTIFICATION_NUMBER\":\"COMPANY_NAME\",\"COMPANY_NAME\":\"安阳钢铁股份有限公司\",\"CONSULT_UNIT\":\"欧冶云商股份有限公司\"}");
//        createEvidenceRequest.setBusinessId("businessId" + System.currentTimeMillis());
//        // 确保数据库存在该一级账户，并且相应的二级账户具有对应的执行权限
//        createEvidenceRequest.setSender("user-CarbonTag");
//        // 设置请求触发时间
//        createEvidenceRequest.setInvokeTime(DatetimeUtil.getCurrentDatetime());
//        // 签名
//        createEvidenceRequest.setSign(AccountUtil.encodeByteArray(AccountUtil.signData(priKey, createEvidenceRequest)));
//
//        String path = "test.ZW_C845899_001.BaoWuEvidence";
//        String method = "CreateEvidence";
//
//        CreateEvidenceDTO dto = new CreateEvidenceDTO(path, method, createEvidenceRequest);
//
//        try {
//            // 同步调用
//            Receipt receipt = crossChainSDK.createEvidence(dto);
//            System.out.println("[CrossChainSDK] createEvidence 回执: " + receipt);
//
//            // 异步调用
////            receipt = crossChainSDK.createEvidenceAsync(dto);
////            System.out.println("[CrossChainSDK] createEvidence 回执: " + receipt);
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//    // // @Test
//    public void syncEvidence() {
//        SyncEvidenceDTO syncEvidenceDTO = new SyncEvidenceDTO();
//        List<CreateEvidenceRequest> list = new ArrayList<>();
//        List<String> pathList = new ArrayList<>();
//        List<String> methodList = new ArrayList<>();
//
//        int cnt = 3;
//        // 这里同步存证了 3 个单据
//        for (int i = 0; i < cnt; i++) {
//            CreateEvidenceRequest createEvidenceRequest = new CreateEvidenceRequest();
//            createEvidenceRequest.setSystemId("systemId" + System.currentTimeMillis());
//            createEvidenceRequest.setRequestSn("requestSn" + System.currentTimeMillis());
//            // 业务类型 cita链的配置文件中应该包含对应类型的业务信息
//            createEvidenceRequest.setBusinessType("CarbonTag");
//            createEvidenceRequest.setBusinessTime(DatetimeUtil.getCurrentDatetime());
//            // 与数据库表格中的字段一一对应
//            createEvidenceRequest.setBusinessData("{\"ACCOUNTING_DATE_END\":\"2027-09-22\",\"CERTIFICATION_AUTHORITY\":\"北京国金衡信认证有限公司\",\"CERTIFICATION_LOGO_UID\":\"1953\",\"CERTIFICATION_NUMBER\":\"COMPANY_NAME\",\"COMPANY_NAME\":\"安阳钢铁股份有限公司\",\"CONSULT_UNIT\":\"欧冶云商股份有限公司\"}");
//            createEvidenceRequest.setBusinessId("businessId" + System.currentTimeMillis());
//            // 确保数据库存在该一级账户，并且相应的二级账户具有对应的执行权限
//            createEvidenceRequest.setSender("user-CarbonTag");
//            // 设置请求触发时间
//            createEvidenceRequest.setInvokeTime(DatetimeUtil.getCurrentDatetime());
//            // 签名
//            createEvidenceRequest.setSign(AccountUtil.encodeByteArray(AccountUtil.signData(priKey, createEvidenceRequest)));
//        }
//
//        // 这里同步存证的链数为 3 条
//        pathList.add("crosschain.cita.BaoWuEvidence");
//        methodList.add("sqlcita_sync_evidence");
//        pathList.add("test.ZW_C845899_001.BaoWuEvidence");
//        methodList.add("CreateEvidence");
//        pathList.add("test.ZW_C845899_001.BaoWuEvidence");
//        methodList.add("CreateEvidence");
//
//        syncEvidenceDTO.setRequest(list);
//        syncEvidenceDTO.setPath(pathList);
//        syncEvidenceDTO.setMethod(methodList);
//
//        try {
//            // 同步调用
//            Receipt receipt = crossChainSDK.syncEvidence(syncEvidenceDTO);
//            System.out.println("[CrossChainSDK] syncEvidence 回执: " + receipt);
//
//            // 异步调用
//            receipt = crossChainSDK.syncEvidenceAsync(syncEvidenceDTO);
//            System.out.println("[CrossChainSDK] syncEvidence 回执: " + receipt);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//    }
//
//    // // @Test
//    public void queryEvidence() {
//        QueryEvidenceRequest queryEvidenceRequest = new QueryEvidenceRequest();
//        queryEvidenceRequest.setSystemId("systemId123");
//        queryEvidenceRequest.setRequestSn("requestSn123");
//        queryEvidenceRequest.setBusinessType("CarbonTag");
//        queryEvidenceRequest.setSender("user-CarbonTag");
//        queryEvidenceRequest.setInvokeTime(DatetimeUtil.getCurrentDatetime());
//        queryEvidenceRequest.setSign(AccountUtil.encodeByteArray(AccountUtil.signData(priKey, queryEvidenceRequest)));
//
//        String path = "test.ZW_C845899_001.BaoWuEvidence";
//        String method = "GetEvidence";
//
//        QueryEvidenceDTO queryEvidenceDTO = new QueryEvidenceDTO(path, method, queryEvidenceRequest);
//
//        try {
//            CallResponse callResponse = crossChainSDK.queryEvidence(queryEvidenceDTO);
//            System.out.println("[CrossChainSDK] queryEvidence 回执: " + callResponse);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//    // // @Test
//    public void subscribeNotification() {
//        SubscribeNotificationRequest subscribeNotificationRequest = new SubscribeNotificationRequest();
//        // 时间不能设置的过大 或者 省略不写由系统生成
//        subscribeNotificationRequest.setEndTime("2027-09-22 00:00:00");
//        // 间隔时间 5 秒
//        subscribeNotificationRequest.setIntervalTime(5);
//        // 监听单据类型
//        subscribeNotificationRequest.setBusinessType("CarbonTag");
//
//        subscribeNotificationRequest.setSender("user-CarbonTag");
//        subscribeNotificationRequest.setInvokeTime(DatetimeUtil.getCurrentDatetime());
//        System.out.println(subscribeNotificationRequest.getInvokeTime());
//        subscribeNotificationRequest.setSign(AccountUtil.encodeByteArray(AccountUtil.signData(priKey, subscribeNotificationRequest)));
//
//        String path = "crosschain.cita.BaoWu_Evidence";
//        String method = "subscribe";
//
//        SubscribeNotificationDTO subscribeNotificationDTO = new SubscribeNotificationDTO(path, method, subscribeNotificationRequest);
//        try {
//            CallResponse callResponse = crossChainSDK.subscribeNotification(subscribeNotificationDTO);
//            System.out.println("[CrossChainSDK] subscribeNotification 回执: " + callResponse);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
////    // @Test
//    public void unsubscribeNotification() {
//        UnsubscribeNotificationRequest unsubscribeNotificationRequest = new UnsubscribeNotificationRequest();
//        unsubscribeNotificationRequest.setBusinessType("CarbonTag");
//        unsubscribeNotificationRequest.setSender("user-CarbonTag");
//        unsubscribeNotificationRequest.setInvokeTime(DatetimeUtil.getCurrentDatetime());
//        unsubscribeNotificationRequest.setSign(AccountUtil.encodeByteArray(AccountUtil.signData(priKey, unsubscribeNotificationRequest)));
//
//        String path = "crosschain.cita.BaoWu_Evidence";
//        String method = "unsubscribe";
//
//        UnsubscribeNotificationDTO unsubscribeNotificationDTO = new UnsubscribeNotificationDTO(path, method, unsubscribeNotificationRequest);
//
//        try {
//            CallResponse callResponse = crossChainSDK.unsubscribeNotification(unsubscribeNotificationDTO);
//            System.out.println("[CrossChainSDK] unsubscribeNotification 回执: " + callResponse);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//}
