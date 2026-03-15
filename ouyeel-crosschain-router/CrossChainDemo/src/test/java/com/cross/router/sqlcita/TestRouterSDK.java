package com.cross.router.sqlcita;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.ouyeel.bcp.cross.router.model.Evidence;
import com.ouyeel.bcp.cross.router.protocol.CallRequest;
import com.ouyeel.bcp.cross.router.protocol.CallResponse;
import com.ouyeel.bcp.cross.router.protocol.Receipt;
import com.ouyeel.bcp.cross.router.protocol.Transaction;
import com.ouyeel.bcp.cross.router.sdk.RouterSDK;
import com.ouyeel.bcp.cross.router.utils.AccountUtil;
import com.ouyeel.bcp.cross.router.utils.EvidenceUtil;
import org.junit.jupiter.api.Test;

public class TestRouterSDK {
    private static String localBaseUrl = "http://localhost:8098";
    private static String remoteBaseUrl = "http://172.23.166.117:8200";

    private static final RouterSDK routerSDK = new RouterSDK(localBaseUrl);
    private static final String PUBLIC_KEY = "MFkwEwYHKoZIzj0CAQYIKoEcz1UBgi0DQgAE1/bepvj2+mW56bYYLcR3Pk+3Zld8Yk4NMXLXsm3eSt7ebAIOxixo/JY5jPepr3gwsBVKK7ujcPtTrfWvJ2d+yA==";

    private static final String GREENSCS = "MIGTAgEAMBMGByqGSM49AgEGCCqBHM9VAYItBHkwdwIBAQQg61Yb2t/Rs3nP1Ih3aC5UAzzbXX+fxGdDiyUl2bo9uj6gCgYIKoEcz1UBgi2hRANCAATX9t6m+Pb6ZbnpthgtxHc+T7dmV3xiTg0xcteybd5K3t5sAg7GLGj8ljmM96mveDCwFUoru6Nw+1Ot9a8nZ37I";

    // 最新的碳标志单据
    private static final String CARBONTAG = "{\"ACCOUNTING_DATE_START\":\"2024-10-10\",\"DECLARATION_UNITY\":\"1000kg冷轧钢板和钢带（连退）\",\"REPORT_STUBS_BLOCKTIME\":\"2024-10-10T08:59:33\",\"ATTACHMENT_UID\":\"1952\",\"CERTIFICATION_AUTHORITY\":\"北京国金衡信认证有限公司\",\"DATA_STUBS_TXHASH_PJ\":\"\",\"DATA_REVIEWER\":\"技术委员会\",\"COMPANY_NAME\":\"安阳钢铁股份有限公司\",\"TAG_HOLDER\":\"安阳钢铁股份有限公司\",\"CREATE_USER_UID\":\"1817803615368495104\",\"PRODUCTION_TYPE\":\"冷轧钢板和钢带（连退）\",\"DATA_STUBS_TXHASH\":\"\",\"CERTIFICATION_LOGO_UID\":\"1953\",\"REMARK\":\"\",\"DELETE_TOKEN\":\"\",\"REPORT_STUBS_TXHASH\":\"0x43b93d5a08220bde4928e74537b1e5078362b66fc43efc21425a33ea261dacf9\",\"TYPE\":\"EPD\",\"PRODUCT_NAME\":\"冷轧钢板和钢带（连退）\",\"COVER_UID\":\"1951\",\"UID\":\"e4ecad6e99884529a35da9d2d7883d3b\",\"QR_CODE_ATTACHMENT_ID\":\"1954\",\"IS_DELETED\":\"0\",\"TENANT_UID\":\"10ce068925f646bd924bd96c9bd47619\",\"VERSION_NO\":\"0\",\"SYSTEM_BOUNDARY\":\"从摇篮到大门\",\"EXT_ID\":\"\",\"DELETE_USER_UID\":\"\",\"PRODUCTION_PROCESS\":\"001\",\"RELEASE_DATE\":\"2024-10-10\",\"CERTIFICATION_NUMBER\":\"LCGZ240808000004\",\"DATA_OPERATOR\":\"安阳钢铁股份有限公司\",\"UPDATE_TIME\":\"2024-11-06T13:19:31\",\"TAG_NO\":\"CISA-EPD-AYGT-20240057\",\"UPDATE_USER_UID\":\"\",\"PRODUCTION_PLACE\":\"安阳市高新区\",\"GWP100\":\"2.77t\",\"GWP100_UNIT\":\"CO₂-eq/t\",\"CONSULT_UNIT\":\"欧冶云商股份有限公司\",\"ACCOUNTING_DATE_END\":\"2027-09-22\",\"DATA_SOURCE\":\"\",\"EFFECTIVE_DATE\":\"2027-09-22\",\"ID\":\"403\",\"CREATE_TIME\":\"2024-11-06T13:19:31\",\"TAG_STATUS\":\"0\"}";
    ;

    private static final String STEEL_CARBON = "{\"PRODUCTION_BATCH\":\"SB20240903001\",\"STEEL_TYPE\":\"HRB400E螺纹钢\"}";

    // // @Test
    public void JSONTest() {
        JSONObject jsonObject = JSON.parseObject(CARBONTAG);
        JSONObject newJsonObject = new JSONObject();
        for (String key : jsonObject.keySet()) {
            newJsonObject.put(key.toUpperCase(), jsonObject.get(key));
            System.out.println("- \"" + key + "\"");

        }
        System.out.println(newJsonObject);
    }

    /**
     * 测试多链路由上链
     */
    @Test
    public void testCreateEvidence() {
        Transaction transaction = new Transaction();
        transaction.setPath("crosschain.auditserver.SteelCarbonDataContract");
        transaction.setMethod("addFactEvidence");



        Evidence evidence = EvidenceUtil.generateRandomEvidence();
        transaction.setArgs(new String[]{evidence.getSystemId(), evidence.getRequestSn(), "steel_carbon", "businessId", "businessFlowId", STEEL_CARBON, "requestTime"});
        transaction.setSender("greenscs");
        transaction.setNonce(1L);

        String sign = AccountUtil.encodeByteArray(AccountUtil.signData(GREENSCS, transaction));
        transaction.setSign(sign);
        System.out.println(AccountUtil.verifySignature(PUBLIC_KEY, transaction));
        System.out.println(sign);

        try {
            Receipt receipt = routerSDK.sendTransaction(transaction);
            System.out.println(receipt);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 测试多链路由查询
     */
    @Test
    public void testQueryEvidence() {
        CallRequest callRequest = new CallRequest();
        callRequest.setPath("crosschain.auditserver.BaoWuEvidence");
        callRequest.setMethod("sqlcita_query_evidence");
        callRequest.setArgs(new String[]{"SYS_5223", "REQ_14a3af8b", "steel_carbon"});
        callRequest.setSender("greenscs");
        callRequest.setNonce(1L);

        callRequest.setSign(AccountUtil.encodeByteArray(AccountUtil.signData(GREENSCS, callRequest)));

        try {
            CallResponse callResponse = routerSDK.call(callRequest);
            System.out.println(callResponse);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testSyncEvidence() {
        Transaction transaction = new Transaction();
        transaction.setPath("test.cita.BaoWuEvidence");
        transaction.setMethod("sqlcita_sync_evidence");
        int cnt = 3;
        String[] args = new String[cnt * 7];
        Evidence evidence = EvidenceUtil.generateRandomEvidence();
        for (int i = 0; i < cnt; i++) {
            args[i * 7] = evidence.getSystemId() + i;
            args[i * 7 + 1] = evidence.getRequestSn() + i;
            args[i * 7 + 2] = "steel_carbon";
            args[i * 7 + 3] = "sync_businessId";
            args[i * 7 + 4] = "sync_businessFlowId";
            args[i * 7 + 5] = STEEL_CARBON;
            args[i * 7 + 6] = "requestTime";
        }
        transaction.setArgs(args);
        transaction.setSender("greenscs");
        transaction.setNonce(1L);
        transaction.setSign(AccountUtil.encodeByteArray(AccountUtil.signData(GREENSCS, transaction)));
        try {
            Receipt receipt = routerSDK.sendTransaction(transaction);
            System.out.println(receipt);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testSubscribeNotification() {
        CallRequest callRequest = new CallRequest();
        callRequest.setPath("test.cita.BaoWuEvidence");
        callRequest.setMethod("sqlcita_subscribe");
        callRequest.setArgs(new String[]{"2025-10-01 00:00:00", "2025-10-31 23:59:59", "steel_carbon"});
        callRequest.setSender("greenscs");
        callRequest.setNonce(1L);
        callRequest.setSign(AccountUtil.encodeByteArray(AccountUtil.signData(GREENSCS, callRequest)));
        try {
            CallResponse callResponse = routerSDK.call(callRequest);
            System.out.println(callResponse);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testSendTransaction() {
        Transaction transaction = new Transaction();
        transaction.setPath("test.cita.BaoWuEvidence");
//        transaction.setMethod("sqlcita_create_evidence");
        transaction.setMethod("sqlcita_sync_evidence");
//        transaction.setPath("test.ZW_C845899_001.BaoWuEvidence");
//        transaction.setMethod("CreateEvidence");

        int cnt = 5;
        String[] args = new String[cnt * 6];
        for (int i = 0; i < cnt; i++) {
            Evidence evidence = EvidenceUtil.generateRandomEvidence();
            args[i * 6] = evidence.getSystemId();
            args[i * 6 + 1] = evidence.getRequestSn();
            args[i * 6 + 2] = "carbon_tag";
            args[i * 6 + 3] = "businessId";
            args[i * 6 + 4] = "businessTime";
            args[i * 6 + 5] = CARBONTAG;
        }
        transaction.setArgs(args);
        transaction.setSender("greenscs");
        transaction.setNonce(1L);

        String sign = AccountUtil.encodeByteArray(AccountUtil.signData(GREENSCS, transaction));
        transaction.setSign(sign);
        System.out.println(AccountUtil.verifySignature(PUBLIC_KEY, transaction));
        System.out.println(sign);

        try {
            Receipt receipt = routerSDK.sendTransaction(transaction);
            System.out.println(receipt);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
