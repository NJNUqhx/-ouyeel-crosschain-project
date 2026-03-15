package com.ouyeel.bcp.cross.evidence.application;

import com.alibaba.fastjson.JSONObject;
import com.ouyeel.bcp.cross.evidence.application.entity.dto.*;
import com.ouyeel.bcp.cross.evidence.application.entity.request.CreateEvidenceRequest;
import com.ouyeel.bcp.cross.evidence.application.entity.request.QueryEvidenceRequest;
import com.ouyeel.bcp.cross.evidence.application.entity.request.SubscribeNotificationRequest;
import com.ouyeel.bcp.cross.evidence.application.entity.request.UnsubscribeNotificationRequest;
import com.ouyeel.bcp.cross.evidence.application.sdk.CrossChainSDK;
import com.ouyeel.bcp.cross.evidence.protocol.CallResponse;
import com.ouyeel.bcp.cross.evidence.protocol.Receipt;
import com.ouyeel.bcp.cross.evidence.utils.AccountUtil;
import com.ouyeel.bcp.cross.evidence.utils.DatetimeUtil;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 测试跨链应用的基本功能
 */
public class TestCrossChainApplication {
    private static final String localBaseUrl = "http://localhost:8099";
    private static final CrossChainSDK crossChainSDK = new CrossChainSDK(localBaseUrl);
    private static final Random random = new Random();

    private static final String priKey = "MIGTAgEAMBMGByqGSM49AgEGCCqBHM9VAYItBHkwdwIBAQQggc/FO0OpuFFZYY1T9u6Fxe7mw9J4EhvnZQbxCiJY4xygCgYIKoEcz1UBgi2hRANCAASicsp2qlTMDInw8bKdR8xUwQbwjXdAegK5r2/r5foRjsTltun1Fr7wAbkfclTQeKr4l2TtO7+Aa4Wr6B2mcnd2";

    private static final String STEEL_CARBON = "{\"PRODUCTION_BATCH\":\"SB20240903001\",\"STEEL_TYPE\":\"HRB400E螺纹钢\"}";

    private static final String CALLBACK_URL = "http://127.0.0.1:8097/callback/response";

    /**
     * 测试多链路由上链
     */
    @Test
    public void testCreateEvidence() {
        CreateEvidenceRequest createEvidenceRequest = new CreateEvidenceRequest();
        createEvidenceRequest.setSystemId("system" + System.currentTimeMillis());
        createEvidenceRequest.setRequestSn("request" + System.currentTimeMillis());
        createEvidenceRequest.setBusinessType("steel_carbon");
        createEvidenceRequest.setBusinessId("CISA-EPD-AYGT-202400570");
        createEvidenceRequest.setBusinessFlowId("CISA-EPD-AYGT-202400570");
        createEvidenceRequest.setBusinessData(STEEL_CARBON);
        createEvidenceRequest.setRequestTime("2025-04-17 20:38:50");
        createEvidenceRequest.setSender("greenscs");
        createEvidenceRequest.setSign("sign");

        System.out.println(createEvidenceRequest);


        String path = "crosschain.cita.BaoWuEvidence";
        String method = "sqlcita_create_evidence";

//        String path = "crosschain.auditserver.BaoWuEvidence";
//        String method = "sqlcita_create_evidence";

        String callbackUrl = CALLBACK_URL;
        CreateEvidenceDTO dto = new CreateEvidenceDTO(path, method, callbackUrl, createEvidenceRequest);
//
        Receipt receipt = crossChainSDK.createEvidenceAsync(dto);

        System.out.println(createEvidenceRequest.getSystemId());
        System.out.println(createEvidenceRequest.getRequestSn());
        System.out.println("[CrossChainSDK] createEvidence 回执: " + receipt);

    }

    /**
     * 测试多链路由查询
     */
    @Test
    public void testQueryEvidence() {
        QueryEvidenceRequest queryEvidenceRequest = new QueryEvidenceRequest();
        queryEvidenceRequest.setSystemId("system1760022519385");
        queryEvidenceRequest.setRequestSn("request1760022519385");
        queryEvidenceRequest.setSender("greenscs");
        queryEvidenceRequest.setBusinessType("steel_carbon");
        queryEvidenceRequest.setSign(AccountUtil.encodeByteArray(AccountUtil.signData(priKey, queryEvidenceRequest)));
        // System.out.println(Arrays.toString(queryEvidenceRequest.getSign()));
        QueryEvidenceDTO queryEvidenceDTO = new QueryEvidenceDTO();
//        queryEvidenceDTO.setPath("test.ZW_C845899_001.BaoWuEvidence");
//        queryEvidenceDTO.setMethod("GetEvidence");
        queryEvidenceDTO.setPath("test.cita.BaoWu_Evidence");
        queryEvidenceDTO.setMethod("sqlcita_query_evidence");
        queryEvidenceDTO.setRequest(queryEvidenceRequest);
        CallResponse callResponse = crossChainSDK.queryEvidence(queryEvidenceDTO);
        System.out.println("[CrossChainSDK] queryEvidence 回执: " + callResponse);

    }

    /**
     * 测试多链存证同步
     */
    @Test
    public void testSyncEvidence() {
        SyncEvidenceDTO syncEvidenceDTO = new SyncEvidenceDTO();
        List<CreateEvidenceRequest> list = new ArrayList<>();
        List<String> pathList = new ArrayList<>();
        List<String> methodList = new ArrayList<>();

        String systemId = "systemId" + System.currentTimeMillis();
        CreateEvidenceRequest createEvidenceRequest = new CreateEvidenceRequest();
        createEvidenceRequest.setSystemId(systemId);
        createEvidenceRequest.setBusinessType("steel_carbon");
        createEvidenceRequest.setRequestSn("sync_request");
        createEvidenceRequest.setBusinessId("CISA-EPD-AYGT-202400570");
        createEvidenceRequest.setBusinessFlowId("CISA-EPD-AYGT-202400570");
        createEvidenceRequest.setBusinessData(STEEL_CARBON);
        createEvidenceRequest.setRequestTime(DatetimeUtil.getCurrentDatetime());
        createEvidenceRequest.setSender("greenscs");
        createEvidenceRequest.setSign(AccountUtil.encodeByteArray(AccountUtil.signData(priKey, createEvidenceRequest)));

        list.add(createEvidenceRequest);

        pathList.add("crosschain.cita.BaoWuEvidence");
        methodList.add("sqlcita_sync_evidence");

        syncEvidenceDTO.setCallbackUrl(CALLBACK_URL);
        syncEvidenceDTO.setRequest(createEvidenceRequest);
        syncEvidenceDTO.setPath(pathList);
        syncEvidenceDTO.setMethod(methodList);

        Receipt receipt = crossChainSDK.syncEvidenceAsync(syncEvidenceDTO);
        System.out.println("receipt: " + receipt);
    }

    /**
     * 测试订阅通知
     */
    @Test
    public void testSubscribeNotification() {
        SubscribeNotificationRequest subscribeNotificationRequest = new SubscribeNotificationRequest();
        subscribeNotificationRequest.setInvokeTime(DatetimeUtil.getCurrentDatetime());
        subscribeNotificationRequest.setEndTime("2026-10-10 18:05:39");
        subscribeNotificationRequest.setBusinessType("steel_carbon");
        subscribeNotificationRequest.setIntervalTime(5);
        subscribeNotificationRequest.setSender("greenscs");
        subscribeNotificationRequest.setSign(AccountUtil.encodeByteArray(AccountUtil.signData(priKey, subscribeNotificationRequest)));
        SubscribeNotificationDTO subscribeNotificationDTO = new SubscribeNotificationDTO();
        subscribeNotificationDTO.setPath("crosschain.cita.BaoWu_Evidence");
        subscribeNotificationDTO.setMethod("subscribe");
        subscribeNotificationDTO.setCallbackUrl("http://127.0.0.1:8097/callback/response");
        subscribeNotificationDTO.setRequest(subscribeNotificationRequest);

        CallResponse callResponse = crossChainSDK.subscribeNotification(subscribeNotificationDTO);
        System.out.println("[CrossChainSDK] subscribeNotification 回执: " + callResponse);
    }

    /**
     * 测试注销订阅
     */
    @Test
    public void testUnsubscribeNotification() {
        UnsubscribeNotificationRequest unsubscribeNotificationRequest = new UnsubscribeNotificationRequest();
        unsubscribeNotificationRequest.setSender("greenscs");
        unsubscribeNotificationRequest.setBusinessType("steel_carbon");
        unsubscribeNotificationRequest.setInvokeTime(DatetimeUtil.getCurrentDatetime());
        unsubscribeNotificationRequest.setSign("sadasd");
        UnsubscribeNotificationDTO unsubscribeNotificationDTO = new UnsubscribeNotificationDTO();
        unsubscribeNotificationDTO.setPath("crosschain.cita.BaoWu_Evidence");
        unsubscribeNotificationDTO.setMethod("unsubscribe");
        unsubscribeNotificationDTO.setRequest(unsubscribeNotificationRequest);
        unsubscribeNotificationDTO.setCallbackUrl("http://127.0.0.1:8097/callback/response");


        CallResponse callResponse = crossChainSDK.unsubscribeNotification(unsubscribeNotificationDTO);
        System.out.println("[CrossChainSDK] unsubscribeNotification 回执: " + callResponse);
    }
}
