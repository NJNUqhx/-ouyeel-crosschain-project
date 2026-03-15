package com.ouyeel.bcp.cross.evidence.application.service;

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


@Slf4j
@Service
public class CrossChainOnChainService {
    private final RouterSDK routerSDK;
    private final TaskManager taskManager;
    private final BlockchainRetryService blockchainRetryService;

    @Autowired
    public CrossChainOnChainService(RouterSDK routerSDK, TaskManager taskManager, BlockchainRetryService blockchainRetryService) {
        this.routerSDK = routerSDK;
        this.taskManager = taskManager;
        this.blockchainRetryService = blockchainRetryService;
    }


    /**
     * 同步创建存证
     *
     * @param transaction 交易信息
     * @return 交易回执
     */
    public Receipt createEvidence(Transaction transaction) {
        String txId = transaction.getSender() + "_" + transaction.getNonce();
        try {
            Receipt receipt = routerSDK.sendTransaction(transaction);
            log.info("[应用Service] 交易结果 txId={}, receipt={}", txId, receipt);
            return receipt;
        } catch (Exception e) {
            log.error("[应用Service] 交易异常 txId={}", txId, e);
            return new Receipt(Code.ROUTER_SDK_ERROR);
        }
    }

    /**
     * 异步创建存证
     *
     * @param asyncTransaction 交易信息
     */
    @Async("taskExecutor") // 使用自定义线程池
    public void createEvidenceAsync(AsyncTransaction asyncTransaction) {

        String taskId = taskManager.registerCreateEvidenceTask(asyncTransaction);

        try {
            Receipt res = routerSDK.sendTransaction(asyncTransaction.getTransaction());
            AsyncReceipt asyncReceipt = new AsyncReceipt(asyncTransaction.getCallbackUrl(), res);
            if (res.getCode() == Code.ADAPTER_ERROR_RETRY.getCode()) {
                ChainRetryTask ct = new ChainRetryTask(taskId, asyncTransaction);
                log.info("[应用Service] 交易重试 taskId={}", taskId);
                blockchainRetryService.enqueueTask(ct);
            } else {
                taskManager.addReceipt(taskId, asyncReceipt);
                log.info("[应用Service] 交易完成 taskId={}, code={}", taskId, res.getCode());
            }
        } catch (Exception e) {
            log.error("[应用Service] 交易异常 taskId={}", taskId, e);
        }
    }
}
