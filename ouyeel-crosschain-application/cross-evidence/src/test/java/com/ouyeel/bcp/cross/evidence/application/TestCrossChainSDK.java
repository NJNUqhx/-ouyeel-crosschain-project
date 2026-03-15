package com.ouyeel.bcp.cross.evidence.application;

import com.alibaba.fastjson.JSONObject;
import com.google.common.util.concurrent.RateLimiter;
import com.ouyeel.bcp.cross.evidence.application.entity.dto.*;
import com.ouyeel.bcp.cross.evidence.application.entity.request.CreateEvidenceRequest;
import com.ouyeel.bcp.cross.evidence.application.entity.request.QueryEvidenceRequest;
import com.ouyeel.bcp.cross.evidence.application.entity.request.SubscribeNotificationRequest;
import com.ouyeel.bcp.cross.evidence.application.entity.request.UnsubscribeNotificationRequest;
import com.ouyeel.bcp.cross.evidence.application.sdk.CrossChainSDK;
import com.ouyeel.bcp.cross.evidence.application.task.service.TaskManager;
import com.ouyeel.bcp.cross.evidence.common.constants.Code;
import com.ouyeel.bcp.cross.evidence.protocol.CallResponse;
import com.ouyeel.bcp.cross.evidence.protocol.Receipt;
import com.ouyeel.bcp.cross.evidence.utils.AccountUtil;
import com.ouyeel.bcp.cross.evidence.utils.DatetimeUtil;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class TestCrossChainSDK {

    private static final String localBaseUrl = "http://localhost:8099";
    private static final String remoteBaseUrl = "http://172.23.166.117:8099";
    private static final String remoteBaseUrl2 = "http://172.23.166.117:8199";
    private static final String remoteBaseUrl3 = "http://172.23.166.117:8100";
    private static final String remoteBaseUrl4 = "http://172.23.166.117:8888";
    private static final CrossChainSDK crossChainSDK = new CrossChainSDK(localBaseUrl);
    private static final CrossChainSDK remoteCrossChainSDK1 = new CrossChainSDK(remoteBaseUrl);
    private static final CrossChainSDK remoteCrossChainSDK2 = new CrossChainSDK(remoteBaseUrl2);
    private static final CrossChainSDK remoteCrossChainSDK3 = new CrossChainSDK(remoteBaseUrl3);
    private static final CrossChainSDK wrongCrossChainSDK4 = new CrossChainSDK(remoteBaseUrl4);
    private static final Random random = new Random();
    private static final String priKey = "MIGTAgEAMBMGByqGSM49AgEGCCqBHM9VAYItBHkwdwIBAQQggc/FO0OpuFFZYY1T9u6Fxe7mw9J4EhvnZQbxCiJY4xygCgYIKoEcz1UBgi2hRANCAASicsp2qlTMDInw8bKdR8xUwQbwjXdAegK5r2/r5foRjsTltun1Fr7wAbkfclTQeKr4l2TtO7+Aa4Wr6B2mcnd2";
    private static String CARBONTAG = "{\"ACCOUNTING_DATE_START\":\"2024-10-10\",\"DECLARATION_UNITY\":\"1000kg冷轧钢板和钢带（连退）\",\"REPORT_STUBS_BLOCKTIME\":\"2024-10-10T08:59:33\",\"ATTACHMENT_UID\":\"1952\",\"CERTIFICATION_AUTHORITY\":\"北京国金衡信认证有限公司\",\"DATA_STUBS_TXHASH_PJ\":\"\",\"DATA_REVIEWER\":\"技术委员会\",\"COMPANY_NAME\":\"安阳钢铁股份有限公司\",\"TAG_HOLDER\":\"安阳钢铁股份有限公司\",\"CREATE_USER_UID\":\"1817803615368495104\",\"PRODUCTION_TYPE\":\"冷轧钢板和钢带（连退）\",\"DATA_STUBS_TXHASH\":\"\",\"CERTIFICATION_LOGO_UID\":\"1953\",\"REMARK\":\"\",\"DELETE_TOKEN\":\"\",\"REPORT_STUBS_TXHASH\":\"0x43b93d5a08220bde4928e74537b1e5078362b66fc43efc21425a33ea261dacf9\",\"TYPE\":\"EPD\",\"PRODUCT_NAME\":\"冷轧钢板和钢带（连退）\",\"COVER_UID\":\"1951\",\"UID\":\"e4ecad6e99884529a35da9d2d7883d3b\",\"QR_CODE_ATTACHMENT_ID\":\"1954\",\"IS_DELETED\":\"0\",\"TENANT_UID\":\"10ce068925f646bd924bd96c9bd47619\",\"VERSION_NO\":\"0\",\"SYSTEM_BOUNDARY\":\"从摇篮到大门\",\"EXT_ID\":\"\",\"DELETE_USER_UID\":\"\",\"PRODUCTION_PROCESS\":\"001\",\"RELEASE_DATE\":\"2024-10-10\",\"CERTIFICATION_NUMBER\":\"LCGZ240808000004\",\"DATA_OPERATOR\":\"安阳钢铁股份有限公司\",\"UPDATE_TIME\":\"2024-11-06T13:19:31\",\"TAG_NO\":\"CISA-EPD-AYGT-20240057\",\"UPDATE_USER_UID\":\"\",\"PRODUCTION_PLACE\":\"安阳市高新区\",\"GWP100\":\"2.77t\",\"GWP100_UNIT\":\"CO₂-eq/t\",\"CONSULT_UNIT\":\"欧冶云商股份有限公司\",\"ACCOUNTING_DATE_END\":\"2027-09-22\",\"DATA_SOURCE\":\"\",\"EFFECTIVE_DATE\":\"2027-09-22\",\"ID\":\"403\",\"CREATE_TIME\":\"2024-11-06T13:19:31\",\"TAG_STATUS\":\"0\"}";
    ;
    private static final String STEEL = "{\n" +
            "  \"BUSINESS_DATA\": {\n" +
            "    \"steel\": \"STEEL\",\n" +
            "    \"accountingDateStart\": \"2024-10-10\",\n" +
            "  }\n" +
            "}";

    private static final String STEEL_CARBON = "{\"PRODUCTION_BATCH\":\"SB20240903001\",\"STEEL_TYPE\":\"HRB400E螺纹钢\"}";

    private static final String RECEIPT_CALLBACK_URL = "http://127.0.0.1:8097/callback/response";
    private static String bussData = "{\"ACCOUNTING_DATE_END\":\"2027-09-22\",\"CERTIFICATION_AUTHORITY\":\"北京国金衡信认证有限公司\",\"CERTIFICATION_LOGO_UID\":\"1953\",\"CERTIFICATION_NUMBER\":\"COMPANY_NAME\",\"COMPANY_NAME\":\"安阳钢铁股份有限公司\",\"CONSULT_UNIT\":\"欧冶云商股份有限公司\"}";
    private static String CALLRESPONSE_CALLBACK_URL = "http://127.0.0.1:8097/callback/response";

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

    public static String getCallresponseCallbackUrl() {
        return CALLRESPONSE_CALLBACK_URL;
    }


    @Test
    public void testSyncEvidence() {
        SyncEvidenceDTO syncEvidenceDTO = new SyncEvidenceDTO();
        List<CreateEvidenceRequest> list = new ArrayList<>();
        List<String> pathList = new ArrayList<>();
        List<String> methodList = new ArrayList<>();
        String systemId = "systemId" + System.currentTimeMillis();
        CreateEvidenceRequest createEvidenceRequest = new CreateEvidenceRequest();
        createEvidenceRequest.setSystemId(systemId);
        createEvidenceRequest.setBusinessType("carbon_tag_wrapped");
        createEvidenceRequest.setRequestSn("sync_request");
        createEvidenceRequest.setRequestTime(DatetimeUtil.getCurrentDatetime());
        createEvidenceRequest.setBusinessData(CARBONTAG);
        createEvidenceRequest.setBusinessId("CISA-EPD-AYGT-202400570");
        createEvidenceRequest.setSender("greenscs");
        createEvidenceRequest.setSign(AccountUtil.encodeByteArray(AccountUtil.signData(priKey, createEvidenceRequest)));
        list.add(createEvidenceRequest);

        pathList.add("crosschain.cita.BaoWuEvidence");
        methodList.add("sqlcita_sync_evidence");
        pathList.add("crosschain.cita.BaoWuEvidence");
        methodList.add("sqlcita_sync_evidence");
        pathList.add("crosschain.cita.BaoWuEvidence");
        methodList.add("sqlcita_sync_evidence");
//        pathList.add("test.ZW_C845899_001.BaoWuEvidence");
//        methodList.add("CreateEvidence");
//        pathList.add("test.ZW_C845899_001.BaoWuEvidence");
//        methodList.add("CreateEvidence");
        syncEvidenceDTO.setCallbackUrl(RECEIPT_CALLBACK_URL);
        syncEvidenceDTO.setRequest(createEvidenceRequest);
        syncEvidenceDTO.setPath(pathList);
        syncEvidenceDTO.setMethod(methodList);
        Receipt receipt = crossChainSDK.syncEvidenceAsync(syncEvidenceDTO);
        System.out.println("receipt: " + receipt);

    }

    @Test
    public void testGenerateTaskId() {
        String task1 = "task1";
        String task2 = "task2";
        /*
            lDvoHiAzbFPeLIq0CZGDnKO4i8tPhU8Dzb1pgl6zabY
            jwu5B0QkyGTXB03BZtcIkUewYeT6J1vS38zddCSlTDo
         */
        System.out.println(TaskManager.generateTaskId(task1));
        System.out.println(TaskManager.generateTaskId(task1));
        System.out.println(TaskManager.generateTaskId(task2));
        System.out.println(TaskManager.generateTaskId(task2));
    }

    @Test
    public void testCarbonTag() {
        String data = CARBONTAG;
        System.out.println(CARBONTAG);

    }

    @Test
    public void testSyncEvidenceConcurrency() throws InterruptedException {
        SyncEvidenceDTO syncEvidenceDTO = new SyncEvidenceDTO();
        List<CreateEvidenceRequest> list = new ArrayList<>();
        List<String> pathList = new ArrayList<>();
        List<String> methodList = new ArrayList<>();
        String systemId = "systemId" + System.currentTimeMillis();
        for (int i = 1; i <= 5; i++) {
            CreateEvidenceRequest createEvidenceRequest = new CreateEvidenceRequest();
            createEvidenceRequest.setSystemId(systemId);
            createEvidenceRequest.setBusinessType("carbon_tag_wrapped");
            createEvidenceRequest.setRequestSn("req_wrapped" + i);
            createEvidenceRequest.setRequestTime(DatetimeUtil.getCurrentDatetime());
            createEvidenceRequest.setBusinessData(CARBONTAG);
            createEvidenceRequest.setBusinessId("CISA-EPD-AYGT-202400570");
            createEvidenceRequest.setSender("greenscs");
//            createEvidenceRequest.setSign(AccountUtil.encodeByteArray(AccountUtil.signData(priKey, createEvidenceRequest)));
            createEvidenceRequest.setSign("aaaa");
            list.add(createEvidenceRequest);
        }
        pathList.add("crosschain.cita.BaoWuEvidence");
        methodList.add("sqlcita_sync_evidence");
        pathList.add("crosschain.cita.BaoWuEvidence");
        methodList.add("sqlcita_sync_evidence");
        pathList.add("crosschain.cita.BaoWuEvidence");
        methodList.add("sqlcita_sync_evidence");
        syncEvidenceDTO.setCallbackUrl(RECEIPT_CALLBACK_URL);
        //syncEvidenceDTO.setRequest(list);
        syncEvidenceDTO.setPath(pathList);
        syncEvidenceDTO.setMethod(methodList);

        CountDownLatch latch = new CountDownLatch(2); // 等待两个线程完成

        Runnable task1 = () -> {
            try {
                Receipt receipt = remoteCrossChainSDK1.syncEvidenceAsync(syncEvidenceDTO);
                System.out.println(Thread.currentThread().getName() + " - Receipt: " + receipt);
            } finally {
                latch.countDown();
            }
        };

        Runnable task2 = () -> {
            try {
                Receipt receipt = remoteCrossChainSDK2.syncEvidenceAsync(syncEvidenceDTO);
                System.out.println(Thread.currentThread().getName() + " - Receipt: " + receipt);
            } finally {
                latch.countDown();
            }
        };

        // 启动两个线程
        new Thread(task1, "Thread-1").start();
        new Thread(task2, "Thread-2").start();

        // 等待两个线程执行完成
        latch.await(10, TimeUnit.SECONDS); // 设置超时防止死锁
    }

    @Test
    public void testCreateEvidenceInBatch() {
        for (int i = 0; i < 10; i++) {
            testCreateEvidence();
        }
    }

    @Test
    public void testCreateEvidenceConcurrency() throws InterruptedException {
        CreateEvidenceRequest createEvidenceRequest = new CreateEvidenceRequest();
        createEvidenceRequest.setSystemId("system11asdas");
        createEvidenceRequest.setRequestSn("request" + System.currentTimeMillis());
        createEvidenceRequest.setBusinessType("carbon_tag_wrapped");
        createEvidenceRequest.setRequestTime("2025-04-17 20:38:50");
        createEvidenceRequest.setBusinessData(CARBONTAG);
        createEvidenceRequest.setBusinessId("CISA-EPD-AYGT-202400570");
        createEvidenceRequest.setSender("greenscs");
        createEvidenceRequest.setSign("sign");

        String path = "crosschain.cita.BaoWuEvidence";
        String method = "sqlcita_create_evidence";

        CountDownLatch latch = new CountDownLatch(2); // 等待两个线程完成

        Runnable task1 = () -> {
            try {
                Receipt receipt = remoteCrossChainSDK1.createEvidenceAsync(new CreateEvidenceDTO(path, method, RECEIPT_CALLBACK_URL, createEvidenceRequest));
                System.out.println(Thread.currentThread().getName() + " - Receipt: " + receipt);
            } finally {
                latch.countDown();
            }
        };

        Runnable task2 = () -> {
            try {
                Receipt receipt = remoteCrossChainSDK2.createEvidenceAsync(new CreateEvidenceDTO(path, method, RECEIPT_CALLBACK_URL, createEvidenceRequest));
                System.out.println(Thread.currentThread().getName() + " - Receipt: " + receipt);
            } finally {
                latch.countDown();
            }
        };

        // 启动两个线程
        new Thread(task1, "Thread-1").start();
        new Thread(task2, "Thread-2").start();

        // 等待两个线程执行完成
        latch.await(10, TimeUnit.SECONDS); // 设置超时防止死锁
    }

    public String readJsonFile(String filePath) {
        try {
            return new String(Files.readAllBytes(Paths.get(filePath)), StandardCharsets.UTF_8);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 测试重试服务
     */
    @Test
    public void testRetryService() throws InterruptedException {
        int threadCount = 10;
        CountDownLatch latch = new CountDownLatch(threadCount);

        for (int i = 0; i < threadCount; i++) {
            int finalI = i;
            new Thread(() -> {
                try {
                    createEvidence(finalI);
                } finally {
                    latch.countDown(); // 确保无论是否抛异常都会计数减一
                }
            }).start();
        }

        // 主线程等待所有线程完成
        latch.await();
        System.out.println("所有线程执行完成");
    }

    public void createEvidence(long seed) {
        CreateEvidenceRequest createEvidenceRequest = new CreateEvidenceRequest();
        createEvidenceRequest.setSystemId("system" + seed);
        createEvidenceRequest.setRequestSn("request" + System.currentTimeMillis());
        createEvidenceRequest.setBusinessType("carbon_tag");
        createEvidenceRequest.setRequestTime("2025-04-17 20:38:50");
        createEvidenceRequest.setBusinessData(CARBONTAG);
        createEvidenceRequest.setBusinessId("CISA-EPD-AYGT-202400570");
        createEvidenceRequest.setSender("greenscs");
        createEvidenceRequest.setSign("sign");

        String path = "crosschain.cita.BaoWuEvidence";
        String method = "sqlcita_create_evidence";

        String callbackUrl = "http://127.0.0.1:8097/callback/response";
        CreateEvidenceDTO dto = new CreateEvidenceDTO(path, method, callbackUrl, createEvidenceRequest);
        Receipt receipt = remoteCrossChainSDK3.createEvidenceAsync(dto);

        System.out.println("[CrossChainSDK] createEvidence 回执: " + receipt);

    }

    /**
     * 测试多链路由上链
     */
    @Test
    public void testCreateEvidence() {
        StringBuilder longStr = new StringBuilder();
        for (int i = 0; i < 1024 * 1024 * 10; i++) {
            longStr.append("a");
        }
        String json = readJsonFile("src/test/java/com/ouyeel/bcp/cross/evidence/application/CarbonTag.json");
        JSONObject jsonObject = JSONObject.parseObject(json);
        jsonObject.put("TAG_NO", longStr);
        //CARBONTAG = jsonObject.toJSONString();

        CreateEvidenceRequest createEvidenceRequest = new CreateEvidenceRequest();
        createEvidenceRequest.setSystemId("system" + System.currentTimeMillis());
        createEvidenceRequest.setRequestSn("request" + System.currentTimeMillis());
        createEvidenceRequest.setBusinessType("steel_carbon");
        createEvidenceRequest.setRequestTime("2025-04-17 20:38:50");
        createEvidenceRequest.setBusinessData(STEEL_CARBON);
        createEvidenceRequest.setBusinessId("CISA-EPD-AYGT-202400570");
        createEvidenceRequest.setSender("greenscs");
        createEvidenceRequest.setSign("sign");

        String path = "crosschain.cita.BaoWuEvidence";
        String method = "sqlcita_create_evidence";

//        String path = "crosschain.auditserver.BaoWuEvidence";
//        String method = "sqlcita_create_evidence";

        String callbackUrl = "http://127.0.0.1:8097/callback/response";
        //String callbackUrl = "http://172.23.166.117:8097/callback/response";
        CreateEvidenceDTO dto = new CreateEvidenceDTO(path, method, callbackUrl, createEvidenceRequest);
//
        Receipt receipt = remoteCrossChainSDK3.createEvidenceAsync(dto);
        System.out.println(System.currentTimeMillis());
        // 1752758252
        // 1752758248175

        System.out.println(createEvidenceRequest.getSystemId());
        System.out.println(createEvidenceRequest.getRequestSn());
        System.out.println("[CrossChainSDK] createEvidence 回执: " + receipt);

    }

    @Test
    public void testQueryEvidence() {
        QueryEvidenceRequest queryEvidenceRequest = new QueryEvidenceRequest();
        queryEvidenceRequest.setSystemId("system11asdas");
        queryEvidenceRequest.setRequestSn("request1753705916589");
        queryEvidenceRequest.setSender("greenscs");
        queryEvidenceRequest.setBusinessType("carbon_tag");
        queryEvidenceRequest.setSign(AccountUtil.encodeByteArray(AccountUtil.signData(priKey, queryEvidenceRequest)));
        // System.out.println(Arrays.toString(queryEvidenceRequest.getSign()));
        QueryEvidenceDTO queryEvidenceDTO = new QueryEvidenceDTO();
//        queryEvidenceDTO.setPath("test.ZW_C845899_001.BaoWuEvidence");
//        queryEvidenceDTO.setMethod("GetEvidence");
        queryEvidenceDTO.setPath("test.cita.BaoWu_Evidence");
        queryEvidenceDTO.setMethod("sqlcita_query_evidence");
        queryEvidenceDTO.setRequest(queryEvidenceRequest);
        CallResponse callResponse = remoteCrossChainSDK3.queryEvidence(queryEvidenceDTO);
        System.out.println("[CrossChainSDK] queryEvidence 回执: " + callResponse);

    }

    @Test
    public void testSubscribeNotification() {
        SubscribeNotificationRequest subscribeNotificationRequest = new SubscribeNotificationRequest();
        subscribeNotificationRequest.setInvokeTime(DatetimeUtil.getCurrentDatetime());
        subscribeNotificationRequest.setEndTime("2025-08-18 18:05:39");
        subscribeNotificationRequest.setBusinessType("*");
        subscribeNotificationRequest.setIntervalTime(20);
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

    @Test
    public void testUnsubscribeNotification() {
        UnsubscribeNotificationRequest unsubscribeNotificationRequest = new UnsubscribeNotificationRequest();
        unsubscribeNotificationRequest.setSender("greenscs");
        unsubscribeNotificationRequest.setBusinessType("*");
        unsubscribeNotificationRequest.setInvokeTime(DatetimeUtil.getCurrentDatetime());
        unsubscribeNotificationRequest.setSign("sadasd");
        UnsubscribeNotificationDTO unsubscribeNotificationDTO = new UnsubscribeNotificationDTO();
        unsubscribeNotificationDTO.setPath("crosschain.cita.BaoWu_Evidence");
        unsubscribeNotificationDTO.setMethod("unsubscribe");
        unsubscribeNotificationDTO.setRequest(unsubscribeNotificationRequest);
        unsubscribeNotificationDTO.setCallbackUrl("http://127.0.0.1:8097/callback/response");
        // System.out.println(Arrays.toString(unsubscribeNotificationRequest.getSign()));

        CallResponse callResponse = crossChainSDK.unsubscribeNotification(unsubscribeNotificationDTO);
        System.out.println("[CrossChainSDK] unsubscribeNotification 回执: " + callResponse);
    }


//    // // @Test
//    public void testTPSInBatch() throws InterruptedException {
//        int cnt = 3;
//        for (int i = 0; i < cnt; i++){
//            testTPS();
//            System.out.println("==========完成第 " + i + " 次 tps 测试==========");
//        }
//    }

//    // @Test
//    public void testTPS() throws InterruptedException {
//        // 测试参数
//        int totalRequests = 10000; // 总请求数
//        int concurrentThreads = 20; // 并发线程数，与 corePoolSize 匹配
//        AtomicInteger successCount = new AtomicInteger(0);
//        AtomicInteger failureCount = new AtomicInteger(0);
//
//        // 用于统计响应时间
//        AtomicLong totalResponseTime = new AtomicLong(0);
//        List<Long> responseTimes = new ArrayList<>(totalRequests);
//
//        // 准备测试数据
//        List<CreateEvidenceRequest> requests = new ArrayList<>();
//        for (int i = 0; i < totalRequests; i++) {
//            CreateEvidenceRequest req = new CreateEvidenceRequest();
//            req.setSystemId("systemId0fa5fd483275" + i);
//            req.setRequestSn("requestSnA3ddsayafnc" + i);
//            req.setBusinessType("CarbonTag");
//            req.setRequestTime(DatetimeUtil.getCurrentDatetime());
//            req.setBusinessData("{\"ACCOUNTING_DATE_END\":\"2027-09-22\",\"CERTIFICATION_AUTHORITY\":\"北京国金衡信认证有限公司\",\"CERTIFICATION_LOGO_UID\":\"1953\",\"CERTIFICATION_NUMBER\":\"COMPANY_NAME\",\"COMPANY_NAME\":\"安阳钢铁股份有限公司\",\"CONSULT_UNIT\":\"欧冶云商股份有限公司\"}");
//            req.setBusinessId("CISA-EPD-AYGT-2024" + String.format("%06d", i));
//            req.setSender("user-CarbonTag");
//            req.setInvokeTime(DatetimeUtil.getCurrentDatetime());
//            req.setSign(AccountUtil.encodeByteArray(AccountUtil.signData(priKey, req)));
//            requests.add(req);
//        }
//
//        // 创建线程池
//        ExecutorService executor = Executors.newFixedThreadPool(concurrentThreads);
//        CountDownLatch latch = new CountDownLatch(totalRequests);
//
//        // 引入 RateLimiter，限制每秒 500 个任务
//        RateLimiter rateLimiter = RateLimiter.create(600.0); // 每秒 500 个许可
//
//        // 记录开始时间
//        long startTime = System.currentTimeMillis();
//
//        // 提交任务
//        for (int i = 0; i < totalRequests; i++) {
//            rateLimiter.acquire(); // 获取许可，可能阻塞以控制速率
//            final int index = i;
//            executor.submit(() -> {
//                long requestStartTime = System.currentTimeMillis();
//                try {
//                    CreateEvidenceDTO dto = new CreateEvidenceDTO(
//                            "test.ZW_C845899_001.BaoWuEvidence", "CreateEvidence", requests.get(index));
//                    Receipt receipt = crossChainSDK.createEvidenceAsync(dto);
//                    long requestEndTime = System.currentTimeMillis();
//                    long responseTime = requestEndTime - requestStartTime;
//
//                    // 记录响应时间
//                    synchronized (responseTimes) {
//                        responseTimes.add(responseTime);
//                        totalResponseTime.addAndGet(responseTime);
//                    }
//
//                    if (receipt.getCode() == Code.ROUTER_SUCCESS.getCode()) {
//                        successCount.incrementAndGet();
//                    } else {
//                        failureCount.incrementAndGet();
//                        System.err.println("Failed for request " + index + ": " + receipt);
//                    }
//                } catch (Exception e) {
//                    long requestEndTime = System.currentTimeMillis();
//                    long responseTime = requestEndTime - requestStartTime;
//
//                    // 记录响应时间
//                    synchronized (responseTimes) {
//                        responseTimes.add(responseTime);
//                        totalResponseTime.addAndGet(responseTime);
//                    }
//
//                    failureCount.incrementAndGet();
//                    System.err.println("Error for request " + index + ": " + e.getMessage());
//                } finally {
//                    latch.countDown();
//                }
//            });
//        }
//
//        // 等待所有任务完成
//        latch.await();
//
//        // 记录结束时间
//        long endTime = System.currentTimeMillis();
//        double durationSeconds = (endTime - startTime) / 1000.0;
//
//        // 计算 TPS
//        double tps = successCount.get() / durationSeconds;
//
//        // 计算平均响应时间
//        double avgResponseTime = (double) totalResponseTime.get() / responseTimes.size();
//
//        // 计算百分位数
//        Collections.sort(responseTimes);
//        double p90 = calculatePercentile(responseTimes, 90);
//        double p95 = calculatePercentile(responseTimes, 95);
//        double p99 = calculatePercentile(responseTimes, 99);
//
//        // 输出结果
//        System.out.println("Total Requests: " + totalRequests);
//        System.out.println("Successful Requests: " + successCount.get());
//        System.out.println("Failed Requests: " + failureCount.get());
//        System.out.println("Duration: " + durationSeconds + " seconds");
//        System.out.println("TPS: " + tps + " transactions/second");
//        System.out.println("Average Response Time: " + avgResponseTime + " ms");
//        System.out.println("90th Percentile Response Time: " + p90 + " ms");
//        System.out.println("95th Percentile Response Time: " + p95 + " ms");
//        System.out.println("99th Percentile Response Time: " + p99 + " ms");
//
//        // 关闭线程池
//        executor.shutdown();
//    }

    // 计算百分位数的方法
    private double calculatePercentile(List<Long> data, double percentile) {
        if (data.isEmpty()) {
            return 0.0;
        }
        int index = (int) Math.ceil(percentile / 100.0 * data.size());
        return data.get(Math.min(index - 1, data.size() - 1));
    }


    // // @Test
//    public void testCreateEvidenceInBatch() throws InterruptedException {
//        int[] evidence_size = {3, 10, 20, 50, 100, 200};
//        for (int cnt = 1; cnt < 1000;) {
//            System.out.println("测试批量上链 " + cnt + " 条单据");
//            long startTime = System.currentTimeMillis();
//            testSyncEvidence(cnt);
//            long endTime = System.currentTimeMillis();
//
//            double durationSeconds = (endTime - startTime) / 1000.0;
//            System.out.println("Duration: " + durationSeconds + " seconds");
//            double tps = cnt / durationSeconds;
//            System.out.println("TPS: " + tps + " transactions/second");
//            System.out.println("================================");
//
//            if (cnt < 10) cnt += 2;
//            else if (cnt < 100) cnt += 10;
//            else  cnt += 50;
//        }
//    }


    // // // @Test
    public void testSyncEvidenceTPS() throws InterruptedException {
        // 测试参数
        int totalRequests = 3000; // 总请求数
        int concurrentThreads = 24; // 并发线程数，与 corePoolSize 匹配
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);

        // 准备测试数据
        List<SyncEvidenceDTO> requests = new ArrayList<>();
        for (int i = 0; i < totalRequests; i++) {
            SyncEvidenceDTO syncEvidenceDTO = new SyncEvidenceDTO();
            List<CreateEvidenceRequest> list = new ArrayList<>();
            List<String> pathList = new ArrayList<>();
            List<String> methodList = new ArrayList<>();
            for (int j = 1; j <= 3; j++) {
                CreateEvidenceRequest createEvidenceRequest = new CreateEvidenceRequest();
                createEvidenceRequest.setSystemId("systemid123123" + i + j);
                createEvidenceRequest.setRequestSn("request123123" + i + j);
                createEvidenceRequest.setBusinessType("CarbonTag");
                createEvidenceRequest.setRequestTime(DatetimeUtil.getCurrentDatetime());
                createEvidenceRequest.setBusinessData("bussinessData111123");
                createEvidenceRequest.setBusinessId("CISA-EPD-AYGT-202400570");
                createEvidenceRequest.setSender("user-CarbonTag");
                createEvidenceRequest.setSign(AccountUtil.encodeByteArray(AccountUtil.signData(priKey, createEvidenceRequest)));
                list.add(createEvidenceRequest);
            }
//        pathList.add("crosschain.cita.BaoWuEvidence");
//        methodList.add("sqlcita_sync_evidence");
            pathList.add("test.ZW_C845899_001.BaoWuEvidence");
            methodList.add("CreateEvidence");
            //syncEvidenceDTO.setRequest(list);
            syncEvidenceDTO.setPath(pathList);
            syncEvidenceDTO.setMethod(methodList);
            requests.add(syncEvidenceDTO);
        }

        // 创建线程池
        ExecutorService executor = Executors.newFixedThreadPool(concurrentThreads);
        CountDownLatch latch = new CountDownLatch(totalRequests);

        // 引入 RateLimiter，限制每秒 500 个任务
        RateLimiter rateLimiter = RateLimiter.create(500.0); // 每秒 500 个许可

        // 记录开始时间
        long startTime = System.currentTimeMillis();

        // 提交任务
        for (int i = 0; i < totalRequests; i++) {
            rateLimiter.acquire(); // 获取许可，可能阻塞以控制速率
            final int index = i;
            executor.submit(() -> {
                try {
                    Receipt receipt = crossChainSDK.syncEvidenceAsync(requests.get(index));
                    if (receipt.getCode() == Code.ROUTER_SUCCESS.getCode()) {
                        successCount.incrementAndGet();
                    } else {
                        failureCount.incrementAndGet();
                        System.err.println("Failed for request " + index + ": code=" + receipt.getCode());
                    }
                    System.out.println("[CrossChainSDK] createEvidence 回执: " + receipt);
                } catch (Exception e) {
                    failureCount.incrementAndGet();
                    System.err.println("Error for request " + index + ": " + e.getMessage());
                } finally {
                    latch.countDown();
                }
            });
        }

        // 等待所有任务完成
        latch.await();

        // 记录结束时间
        long endTime = System.currentTimeMillis();
        double durationSeconds = (endTime - startTime) / 1000.0;

        // 计算 TPS
        double tps = successCount.get() / durationSeconds;

        // 输出结果
        System.out.println("Total Requests: " + totalRequests);
        System.out.println("Successful Requests: " + successCount.get());
        System.out.println("Failed Requests: " + failureCount.get());
        System.out.println("Duration: " + durationSeconds + " seconds");
        System.out.println("TPS: " + tps + " transactions/second");

        // 关闭线程池
        executor.shutdown();
    }


    // @Test
    public void testQPS() throws InterruptedException {
        // 测试参数
        int totalRequests = 10000;
        int concurrentThreads = 10;
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);

        // 使用线程安全的队列存储响应时间（JDK 1.8 的 ConcurrentLinkedQueue）
        Queue<Long> responseTimes = new ConcurrentLinkedQueue<>();

        // 准备测试数据
        List<QueryEvidenceDTO> requests = new ArrayList<>();
        for (int i = 0; i < totalRequests; i++) {
            QueryEvidenceRequest queryEvidenceRequest = new QueryEvidenceRequest();
            queryEvidenceRequest.setSystemId("system123");
            queryEvidenceRequest.setRequestSn("request123");
            queryEvidenceRequest.setSender("user-CarbonTag");
            queryEvidenceRequest.setBusinessType("CarbonTag");
            queryEvidenceRequest.setSign(AccountUtil.encodeByteArray(AccountUtil.signData(priKey, queryEvidenceRequest)));
            QueryEvidenceDTO queryEvidenceDTO = new QueryEvidenceDTO();
            queryEvidenceDTO.setPath("test.ZW_C845899_001.BaoWuEvidence");
            queryEvidenceDTO.setMethod("GetEvidence");
            queryEvidenceDTO.setRequest(queryEvidenceRequest);
            requests.add(queryEvidenceDTO);
        }

        // 创建线程池
        ExecutorService executor = Executors.newFixedThreadPool(concurrentThreads);
        CountDownLatch latch = new CountDownLatch(totalRequests);

        // 记录开始时间
        long startTime = System.currentTimeMillis();

        // 提交任务
        for (int i = 0; i < totalRequests; i++) {
            final int index = i;
            executor.submit(() -> {
                long requestStartTime = System.currentTimeMillis(); // 记录单个请求的开始时间
                try {
                    CallResponse receipt = crossChainSDK.queryEvidence(requests.get(index));
                    long responseTime = System.currentTimeMillis() - requestStartTime; // 计算响应时间
                    responseTimes.add(responseTime); // 存储响应时间

                    if (receipt.getCode() == Code.SUCCESS.getCode()) {
                        successCount.incrementAndGet();
                    } else {
                        failureCount.incrementAndGet();
                        System.out.println("[CrossChainSDK] queryEvidence 回执: " + receipt);
                    }
                } catch (Exception e) {
                    long responseTime = System.currentTimeMillis() - requestStartTime;
                    responseTimes.add(responseTime); // 存储失败请求的响应时间
                    failureCount.incrementAndGet();
                    System.err.println("Error: " + e.getMessage());
                } finally {
                    latch.countDown();
                }
            });
        }

        // 等待所有任务完成
        latch.await();
        long endTime = System.currentTimeMillis();
        double durationSeconds = (endTime - startTime) / 1000.0;

        // 计算 QPS/TPS
        double qps = successCount.get() / durationSeconds;

        // 计算响应时间指标
        List<Long> sortedTimes = new ArrayList<>(responseTimes);
        Collections.sort(sortedTimes); // 排序以计算百分位数

        double avgResponseTime = sortedTimes.stream().mapToLong(v -> v).average().orElse(0.0);
        double p90 = calculatePercentile(sortedTimes, 90);
        double p95 = calculatePercentile(sortedTimes, 95);
        double p99 = calculatePercentile(sortedTimes, 99);

        // 输出结果
        System.out.println("========== 测试结果 ==========");
        System.out.println("总请求数: " + totalRequests);
        System.out.println("成功请求: " + successCount.get());
        System.out.println("失败请求: " + failureCount.get());
        System.out.println("持续时间: " + durationSeconds + " 秒");
        System.out.println("QPS/TPS: " + qps + " 次/秒");
        System.out.println("平均响应时间: " + avgResponseTime + " ms");
        System.out.println("P90 响应时间: " + p90 + " ms");
        System.out.println("P95 响应时间: " + p95 + " ms");
        System.out.println("P99 响应时间: " + p99 + " ms");

        // 关闭线程池
        executor.shutdown();
    }
}
