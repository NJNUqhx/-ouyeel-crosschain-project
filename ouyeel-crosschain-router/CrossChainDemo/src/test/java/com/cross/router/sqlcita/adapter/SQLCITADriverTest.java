package com.cross.router.sqlcita.adapter;

import com.ouyeel.bcp.cross.router.adapter.sqlcita.plugin.SQLCITADriver;
import com.ouyeel.bcp.cross.router.common.exception.CrossChainRouterException;
import com.ouyeel.bcp.cross.router.protocol.CallRequest;
import com.ouyeel.bcp.cross.router.protocol.Transaction;
import org.yaml.snakeyaml.Yaml;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class SQLCITADriverTest {
    private SQLCITADriver sqlcitaDriver;

    SQLCITADriverTest() {
        Yaml yaml = new Yaml();
        String filePath = "src/main/resources/chains/cita.yml";
        try {
            // 读取 YAML 文件
            FileInputStream inputStream = new FileInputStream(filePath);
            Map<String, Object> data = yaml.load(inputStream);
            // System.out.println(data);

            sqlcitaDriver = new SQLCITADriver((Map<String, Object>) data.get("properties"));

        } catch (CrossChainRouterException CrossChainRouterException) {
            // System.out.println(CrossChainRouterException.getCode() + "," + CrossChainRouterException.getMessage());
        } catch (IOException ioException) {
            // System.out.println(ioException.getMessage());
        }
    }

    public Transaction getTransaction() {
        Transaction transaction = new Transaction();

        transaction.setPath("path");
        transaction.setMethod("sqlcita_create_evidence");

//        Evidence evidence = new Evidence();
//        evidence.generateRandomValues();
//        String[] args = new String[]{evidence.getUuId(), evidence.getBusinessType(), evidence.getBusinessId(), DatetimeUtil.getCurrentDatetime(), evidence.getBusinessData()};
//        transaction.setArgs(args);

        transaction.setNonce(123);
        transaction.setSender("qhx");
        transaction.setSign("signData");

        return transaction;
    }

    public CallRequest getCallRequest() {
        CallRequest callRequest = new CallRequest();

        callRequest.setPath("xxxx");
        callRequest.setMethod("sqlcita_query_evidence");
        String[] args = new String[]{"e5bffd93-1f59-44a2-9ca9-d8de0cb7b339"};
        callRequest.setArgs(args);
        callRequest.setNonce(123);
        callRequest.setSender("qhx");
        callRequest.setSign("signData");

        return callRequest;
    }

    // // // // // // @Test
    public void testSendTransaction() {
        //// System.out.println("testSendTransaction:");
        sqlcitaDriver.sendTransaction(null, getTransaction(), (errorCode, msg, receipt) -> {
            // System.out.println("receipt: " + receipt);
        });
    }

    // // // // // // @Test
    public void testCall() {
        // System.out.println("testCall:");
        CallRequest callRequest = getCallRequest();
        sqlcitaDriver.call(null, callRequest, (errorCode, msg, responseData) -> {
            // System.out.println("errorCode: " + errorCode);
            // System.out.println("msg: " + msg);
            // System.out.println("responseData: " + responseData);
        });
    }

    // 测试批量上链
    // // // // // // @Test
    public void TestCreateEvidenceConcurrent() {
        // System.out.println("--------------TestCreateEvidenceConcurrent----------------");

        ExecutorService executorService = Executors.newFixedThreadPool(10);

        // 提交10个任务
        for (int i = 0; i < 10; i++) {
            executorService.submit(() -> {
                // System.out.println("线程" + Thread.currentThread().getName() + "执行上链开始");

                testSendTransaction();

                // System.out.println("线程" + Thread.currentThread().getName() + "执行上链结束");

            });
        }

        // 关闭线程池
        executorService.shutdown();

        try {
            // 等待线程池内所有任务执行完成，最多等待 60 秒
            if (!executorService.awaitTermination(60, TimeUnit.SECONDS)) {
                // System.out.println("有任务超时未完成，强制关闭线程池...");
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
        }
    }
}
