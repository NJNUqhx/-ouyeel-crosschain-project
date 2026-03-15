package com.org.crosschaindemo.sqlcita;

import com.ouyeel.bcp.cross.evidence.application.entity.dto.CreateEvidenceDTO;
import com.ouyeel.bcp.cross.evidence.application.entity.dto.SyncEvidenceDTO;
import com.ouyeel.bcp.cross.evidence.application.entity.request.CreateEvidenceRequest;
import com.ouyeel.bcp.cross.evidence.application.sdk.CrossChainSDK;
import com.ouyeel.bcp.cross.evidence.protocol.Receipt;
import com.ouyeel.bcp.cross.evidence.utils.AccountUtil;
import com.ouyeel.bcp.cross.evidence.utils.DatetimeUtil;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TestCrossChainSDK {
    private static final String baseUrl = "http://localhost:8099";
    private static final CrossChainSDK crossChainSDK = new CrossChainSDK(baseUrl);
    private static final Random random = new Random();

    public static String generateRandomSystemId() {
        return "systemId" + random.nextInt();
    }

    public static String generateRandomRequestSn() {
        return "requestSn" + random.nextInt();
    }

    public static String generateRandomBusinessType() {
        return "businessType" + random.nextInt(10);
    }

    public static String generateRandomBusinessId() {
        return "businessId" + random.nextInt(10);
    }

    public static String generateRandomBusinessData() {
        return "businessData" + random.nextInt();
    }

    private static final String priKey = "MIGTAgEAMBMGByqGSM49AgEGCCqBHM9VAYItBHkwdwIBAQQggc/FO0OpuFFZYY1T9u6Fxe7mw9J4EhvnZQbxCiJY4xygCgYIKoEcz1UBgi2hRANCAASicsp2qlTMDInw8bKdR8xUwQbwjXdAegK5r2/r5foRjsTltun1Fr7wAbkfclTQeKr4l2TtO7+Aa4Wr6B2mcnd2";

    private static final String pubKey = "MFkwEwYHKoZIzj0CAQYIKoEcz1UBgi0DQgAEonLKdqpUzAyJ8PGynUfMVMEG8I13QHoCua9v6+X6EY7E5bbp9Ra+8AG5H3JU0Hiq+Jdk7Tu/gGuFq+gdpnJ3dg==";

//    // // // @Test
//    public void testCreateEvidence() {
//        CreateEvidenceRequest createEvidenceRequest = new CreateEvidenceRequest();
//        createEvidenceRequest.setSystemId(generateRandomSystemId());
//        createEvidenceRequest.setRequestSn(generateRandomRequestSn());
//        createEvidenceRequest.setBusinessType(generateRandomBusinessType());
//        createEvidenceRequest.setBusinessTime(DatetimeUtil.getCurrentDatetime());
//        createEvidenceRequest.setBusinessData(generateRandomBusinessData());
//        createEvidenceRequest.setBusinessId(generateRandomBusinessId());
//        createEvidenceRequest.setSender("user-CarbonTag");
//        createEvidenceRequest.setInvokeTime(DatetimeUtil.getCurrentDatetime());
//        createEvidenceRequest.setSign(AccountUtil.encodeByteArray(AccountUtil.signData(priKey, createEvidenceRequest)));
//        String path = "test.cita.BaoWuEvidence";
//        String method = "sqlcita_create_evidence";
//        CreateEvidenceDTO dto = new CreateEvidenceDTO(path, method, createEvidenceRequest);
//
////        System.out.println(AccountUtil.verifySignature(pubKey, createEvidenceRequest));
//
//
//         Receipt receipt = crossChainSDK.createEvidenceAsync(dto);
//
//         System.out.println("[CrossChainSDK] createEvidence 回执: " + receipt);
//    }

    // // // @Test
    public void testSyncEvidence() {
        int cnt = 3;
        SyncEvidenceDTO syncEvidenceDTO = new SyncEvidenceDTO();
        List<String> path = new ArrayList<>();
        path.add("test.cita.BaoWuEvidence");
        path.add("test.cita-2.BaoWuEvidence");
        path.add("test.cita-3.BaoWuEvidence");
        syncEvidenceDTO.setPath(path);

        List<String> method = new ArrayList<>();
        method.add("sqlcita_sync_evidence");
        method.add("sqlcita_sync_evidence");
        method.add("sqlcita_sync_evidence");
        syncEvidenceDTO.setMethod(method);

        List<CreateEvidenceRequest> requests = new ArrayList<>();
        for (int i = 0; i < cnt; i++){
            CreateEvidenceRequest createEvidenceRequest = new CreateEvidenceRequest();
            createEvidenceRequest.setSystemId(generateRandomSystemId());
            createEvidenceRequest.setRequestSn(generateRandomRequestSn());
            createEvidenceRequest.setBusinessType(generateRandomBusinessType());
            createEvidenceRequest.setBusinessData(generateRandomBusinessData());
            createEvidenceRequest.setBusinessId(generateRandomBusinessId());
            createEvidenceRequest.setSender("user-CarbonTag");
            createEvidenceRequest.setSign(AccountUtil.encodeByteArray(AccountUtil.signData(priKey, createEvidenceRequest)));
            requests.add(createEvidenceRequest);
        }

        Receipt receipt = crossChainSDK.syncEvidence(syncEvidenceDTO);
        System.out.println("[CrossChainSDK] syncEvidence 回执: " + receipt);
    }
}
