package com.ouyeel.bcp.cross.router.router;

import com.ouyeel.bcp.cross.router.common.constants.Code;
import com.ouyeel.bcp.cross.router.common.exception.CrossChainRouterException;
import com.ouyeel.bcp.cross.router.config.RouterConfig;
import com.ouyeel.bcp.cross.router.protocol.CallRequest;
import com.ouyeel.bcp.cross.router.protocol.CallResponse;
import com.ouyeel.bcp.cross.router.protocol.Receipt;
import com.ouyeel.bcp.cross.router.protocol.Transaction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 路由器控制层
 */
@Slf4j
@RestController
@Validated
@RequestMapping("/router")
public class RouterController {

    @Autowired
    private RouterManager routerManager;

    @Autowired
    private RouterConfig routerConfig;

    /**
     * 接收 sendTransaction 交易
     * @param transaction
     * @return
     */
    @PostMapping("/sendTransaction")
    public CompletableFuture<ResponseEntity<Receipt>> sendTransaction(@Valid @RequestBody Transaction transaction) {
        log.info("[Router] 接收到 sendTransaction 请求 - {}", transaction);
        Receipt res = new Receipt();
        res.setPath(transaction.getPath());
        res.setMethod(transaction.getMethod());
        res.setArgs(transaction.getArgs());

        // 添加模拟测试代码
        CompletableFuture<Receipt> future = new CompletableFuture<>();
        if (routerConfig.getMockFailure()){
            Receipt receipt = new Receipt(Code.ADAPTER_ERROR_RETRY.getCode(), "Mock Failure");
            future.complete(receipt);
            return future.thenApply(ResponseEntity::ok);
        }

        // 创建一个调度线程池用于超时
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

        try {

            routerManager.sendTransaction(transaction, (errorCode, msg, receipt) -> {
                if (errorCode == Code.SUCCESS.getCode()) {
                    log.info("[Router] 交易成功 - 回调结果: {}", receipt);
                    res.setCode(Code.SUCCESS.getCode());
                    res.setMessage(Code.SUCCESS.getMessage());
                    res.setResult(receipt.getResult());
                    res.setTransactionBytes(receipt.getTransactionBytes());
                } else {
                    log.error("[Router] 交易失败 - 路径: {}, 错误码: {}, 错误信息: {}", transaction.getPath(), errorCode, msg);
                    res.setCode(errorCode);
                    res.setMessage(msg != null ? msg : "Transaction failed");
                }
                future.complete(res);
            });

            int timeout = routerConfig.getTimeoutSendTransaction();
            scheduler.schedule(() -> {
                if (!future.isDone()) {
                    log.error("[Router] 交易超时 - 路径: {}, 超时时间: {}s", transaction.getPath(), timeout);
                    res.setCode(Code.ROUTER_TIME_OUT.getCode());
                    res.setMessage("Request timed out");
                    future.complete(res);
                }
            }, timeout, TimeUnit.SECONDS);

        } catch (CrossChainRouterException e) {
            log.error("[Router] 交易异常 - 路径: {}, 错误码: {}, 错误信息: {}", transaction.getPath(), e.getCode(), e.getMessage());
            res.setCode(e.getCode());
            res.setMessage(e.getMessage());
            future.complete(res);
        } catch (Exception e) {
            log.error("[Router] 交易异常 - 路径: {}, 错误信息: {}", transaction.getPath(), e.getMessage());
            res.setCode(Code.UNEXPECTED_ERROR.getCode());
            res.setMessage(e.getMessage());
            future.complete(res);
        } finally {
            // 关闭调度器，避免资源泄漏
            scheduler.shutdown();
        }

        return future.exceptionally(throwable -> {
            log.error("[Router] 交易处理异常 - 路径: {}, 错误信息: {}", transaction.getPath(), throwable.getMessage());
            res.setCode(Code.UNEXPECTED_ERROR.getCode());
            res.setMessage("Request failed unexpectedly: " + throwable.getMessage());
            return res;
        }).thenApply(ResponseEntity::ok);
    }


    /**
     * 接收 call 交易
     * @param callRequest
     * @return
     */
    @PostMapping("/call")
    public CompletableFuture<ResponseEntity<CallResponse>> call(@Valid @RequestBody CallRequest callRequest) {
        log.info("[Router] 接收到 call 请求 - {}", callRequest);

        CallResponse response = new CallResponse();
        response.setPath(callRequest.getPath());
        response.setMethod(callRequest.getMethod());
        response.setArgs(callRequest.getArgs());
        CompletableFuture<CallResponse> future = new CompletableFuture<>();
        // 创建一个调度线程池用于超时
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

        try {
            routerManager.call(callRequest, (errorCode, msg, callResponse) -> {
                if (errorCode == Code.SUCCESS.getCode()) {
                    log.info("[Router] 调用成功 - 回执: {}", callResponse);
                } else {
                    log.error("[Router] 调用失败 - 路径: {}, 错误码: {}, 错误信息: {}", callRequest.getPath(), errorCode, msg);
                }
                response.setCode(errorCode);
                response.setMessage(msg);
                response.setResult(callResponse.getResult());
                future.complete(response);
            });
            int timeout = routerConfig.getTimeoutCall();
            scheduler.schedule(() -> {
                if (!future.isDone()) {
                    log.error("[Router] 调用超时 - 路径: {}, 超时时间: {}s", callRequest.getPath(), timeout);
                    response.setCode(Code.ROUTER_TIME_OUT.getCode());
                    response.setMessage("Request timed out");
                    future.complete(response);
                }
            }, timeout, TimeUnit.SECONDS);
        } catch (CrossChainRouterException e) {
            log.error("[Router] 调用异常 - 路径: {}, 错误码: {}, 错误信息: {}", callRequest.getPath(), e.getCode(), e.getMessage());
            response.setCode(e.getCode());
            response.setMessage(e.getMessage());
            future.complete(response);
        } catch (Exception e) {
            log.error("[Router] 调用异常 - 路径: {}, 错误信息: {}", callRequest.getPath(), e.getMessage());
            response.setCode(Code.UNEXPECTED_ERROR.getCode());
            response.setMessage(e.getMessage());
            future.complete(response);
        }finally {
            // 关闭调度器，避免资源泄漏
            scheduler.shutdown();
        }

        return future.exceptionally(throwable -> {
            log.error("[Router] 调用处理异常 - 路径: {}, 错误信息: {}", callRequest.getPath(), throwable.getMessage());
            response.setCode(Code.UNEXPECTED_ERROR.getCode());
            response.setMessage("Request failed unexpectedly: " + throwable.getMessage());
            return response;
        }).thenApply(ResponseEntity::ok);
    }

}
