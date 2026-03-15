package com.ouyeel.bcp.cross.evidence.application.service;

import com.alibaba.fastjson.JSONObject;
import com.ouyeel.bcp.cross.evidence.application.entity.AsyncReceipt;
import com.ouyeel.bcp.cross.evidence.application.entity.AsyncTransaction;
import com.ouyeel.bcp.cross.evidence.application.retry.BlockchainRetryService;
import com.ouyeel.bcp.cross.evidence.application.retry.ChainRetryTask;
import com.ouyeel.bcp.cross.evidence.application.task.service.TaskManager;
import com.ouyeel.bcp.cross.evidence.common.constants.Code;
import com.ouyeel.bcp.cross.evidence.protocol.Receipt;
import com.ouyeel.bcp.cross.evidence.protocol.Transaction;
import com.ouyeel.bcp.cross.evidence.sdk.RouterSDK;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import com.ouyeel.bcp.cross.evidence.utils.TransactionUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CrossChainSyncEvidenceService {
    private final TaskManager taskManager;
    private final RouterSDK routerSDK;
    private final BlockchainRetryService blockchainRetryService;
    private final CrossChainEncryptService crossChainEncryptService;

    @Autowired
    public CrossChainSyncEvidenceService(RouterSDK routerSDK, TaskManager taskManager, BlockchainRetryService blockchainRetryService, CrossChainEncryptService crossChainEncryptService) {
        this.routerSDK = routerSDK;
        this.taskManager = taskManager;
        this.blockchainRetryService = blockchainRetryService;
        this.crossChainEncryptService = crossChainEncryptService;
    }



    /**
     * 同步多链存证
     * @param transaction 交易信息
     * @return 交易回执
     */
    public Receipt syncEvidenceSync(Transaction transaction) {
        String txId = transaction.getSender() + "_" + transaction.getNonce();
        log.info("[应用Service] 同步多链存证开始 txId={}", txId);

        List<String> pathList = TransactionUtil.getPathList(transaction);
        List<String> methodList = TransactionUtil.getMethodList(transaction);

        // 分解构造新的交易
        List<Transaction> transactions = new ArrayList<>();
        for (int i = 0; i < pathList.size(); i++) {
            Transaction tx = new Transaction();
            tx.setPath(pathList.get(i));
            tx.setMethod(methodList.get(i));
            tx.setArgs(transaction.getArgs());
            tx.setSender(transaction.getSender());
            crossChainEncryptService.encryptTransaction(tx);
            transactions.add(tx);
        }

        // 异步并发执行
        List<CompletableFuture<Receipt>> futureList = new ArrayList<>();
        for (Transaction tx : transactions) {
            CompletableFuture<Receipt> future = CompletableFuture.supplyAsync(() -> routerSDK.sendTransaction(tx));
            futureList.add(future);
        }

        List<Receipt> receipts = CompletableFuture.allOf(futureList.toArray(new CompletableFuture[0]))
                .thenApply(v -> futureList.stream()
                        .map(CompletableFuture::join) // 获取结果
                        .collect(Collectors.toList()))
                .join();

        // 汇总回执
        Receipt receipt = new Receipt(Code.SUCCESS);
        String[] res = new String[receipts.size() + 1];
        res[0] = receipts.size() + "";
        for (int i = 0; i < receipts.size(); i++) {
            // 将回执结果转化为 JSON 字符串
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("code", receipts.get(i).getCode());
            jsonObject.put("message", receipts.get(i).getMessage());
            jsonObject.put("result", receipts.get(i).getResult());
            res[i + 1] = jsonObject.toJSONString();
        }
        receipt.setResult(res);

        log.info("[应用Service] 同步多链存证完成 txId={}, 子交易数={}", txId, receipts.size());
        return receipt;
    }

    /**
     * 异步多链存证
     * @param asyncTransaction 交易信息
     */
    @Async("taskExecutor") // 使用自定义线程池
    public void syncEvidenceAsync(AsyncTransaction asyncTransaction) {
        String originalTaskId = TaskManager.generateTaskId(asyncTransaction.toString());

        log.info("[应用Service] 异步多链存证开始 taskId={}", originalTaskId);
        taskManager.registerSyncEvidenceTask(asyncTransaction);

        // 分解构造子交易
        Transaction transaction = asyncTransaction.getTransaction();
        List<String> pathList = TransactionUtil.getPathList(transaction);
        List<String> methodList = TransactionUtil.getMethodList(transaction);
        log.info("[应用Service] 开始处理{} 个子链交易 taskId={}", pathList.size(), originalTaskId);

        for (int i = 0; i < pathList.size(); i++) {
            Transaction tx = new Transaction();
            tx.setPath(pathList.get(i));
            tx.setMethod(methodList.get(i));
            tx.setArgs(transaction.getArgs());
            tx.setSender(transaction.getSender());
            crossChainEncryptService.encryptTransaction(tx);
            log.info(tx.toString());
            taskManager.addChildTransaction(originalTaskId, tx);

            CompletableFuture<Receipt> future = CompletableFuture.supplyAsync(() -> {
                try {
                    return routerSDK.sendTransaction(tx);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }).handle((receipt, throwable) -> {
                AsyncReceipt asyncReceipt = new AsyncReceipt(asyncTransaction.getCallbackUrl(), receipt);
                if (throwable != null) {
                    String childTaskId = TaskManager.getTaskId(tx);
                    log.error("[应用Service] 子交易异常 childTaskId={}", childTaskId, throwable);
                    return new Receipt(Code.ROUTER_SDK_ERROR);
                } else {
                    String childTaskId = TaskManager.getTaskId(tx);
                    if (receipt.getCode() == Code.SUCCESS.getCode()) {
                        taskManager.addReceipt(childTaskId, asyncReceipt);
                        log.info("[应用Service] 子交易完成 childTaskId={}, path={}", childTaskId, tx.getPath());
                        return receipt;
                    } else {
                        ChainRetryTask ct = new ChainRetryTask(childTaskId, new AsyncTransaction(tx,asyncTransaction.getCallbackUrl()));
                        log.info("[应用Service] 子交易重试 childTaskId={}", childTaskId);
                        blockchainRetryService.enqueueTask(ct);
                        return new Receipt(Code.APPLICATION_CHAIN_RETRYING);
                    }
                }
            });
        }
    }
}
