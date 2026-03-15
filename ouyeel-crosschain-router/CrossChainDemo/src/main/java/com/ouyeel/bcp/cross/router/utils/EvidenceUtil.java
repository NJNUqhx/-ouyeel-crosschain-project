package com.ouyeel.bcp.cross.router.utils;

import com.ouyeel.bcp.cross.router.model.Evidence;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;
import java.util.UUID;

public class EvidenceUtil {
    private static final Random random = new Random();
    public static Evidence generateRandomEvidence() {
        Evidence evidence = new Evidence();


        // Generate random systemId (e.g., "SYS_1234")
        evidence.setSystemId("SYS_" + (1000 + random.nextInt(9000)));

        // Generate random requestSn (UUID-based)
        evidence.setRequestSn("REQ_" + UUID.randomUUID().toString().substring(0, 8));

        // Random business type from a predefined list
        String[] businessTypes = {"PAYMENT", "INVOICE", "ORDER", "REFUND", "AUDIT"};
        evidence.setBusinessType(businessTypes[random.nextInt(businessTypes.length)]);

        // Random business ID
        evidence.setBusinessId("BIZ_" + System.currentTimeMillis() + random.nextInt(100));

        evidence.setBusinessFlowId("FLOW_" + System.currentTimeMillis() + random.nextInt(100));

        // Current timestamp as business time
        evidence.setRequestTime(LocalDateTime.now()
                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));

        // Random JSON-like business data
        evidence.setBusinessData(UUID.randomUUID().toString().substring(0, 16));

        return evidence;
    }
}
