package com.ouyeel.bcp.cross.router.adapter.sqlcita.plugin;

import com.ouyeel.bcp.cross.router.protocol.Account;
import com.ouyeel.bcp.cross.router.adapter.base.Driver;
import com.ouyeel.bcp.cross.router.adapter.sqlcita.utils.SQLCITATransaction;
import com.ouyeel.bcp.cross.router.adapter.sqlcita.utils.TransactionConstant;
import com.ouyeel.bcp.cross.router.common.constants.Code;
import com.ouyeel.bcp.cross.router.common.exception.CrossChainRouterException;
import com.ouyeel.bcp.cross.router.protocol.CallRequest;
import com.ouyeel.bcp.cross.router.protocol.CallResponse;
import com.ouyeel.bcp.cross.router.protocol.Receipt;
import com.ouyeel.bcp.cross.router.protocol.Transaction;
import lombok.extern.slf4j.Slf4j;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;

import static com.ouyeel.bcp.cross.router.adapter.sqlcita.utils.TransformUtil.objectToByteArray;

@Slf4j
public class SQLCITADriver implements Driver {
    private SQLCITAConnection connection;

    private static final String SIGNATURE_TYPE = "SQLCITA";

    private static final String TYPE = "SQLCITA";

    public SQLCITADriver(Map<String, Object> properties) {
        connection = new SQLCITAConnection(properties);
    }

    @Override
    public void start() throws RuntimeException {

    }

    @Override
    public void stop() throws RuntimeException {

    }

    /**
     * 发送 sendTransaction
     * @param account
     * @param transaction
     * @param receiptCallback
     */
    @Override
    public void sendTransaction(Account account, Transaction transaction, ReceiptCallback receiptCallback) {
        try {
            String path = transaction.getPath();
            log.info("[适配层] sendTransaction 处理资源路径 " + path);
            SQLCITATransaction sqlcitaTransaction = new SQLCITATransaction(transaction, account.getPubKey(), account.getPriKey());
            connection.asyncSend(path, TransactionConstant.Type.SEND_TRANSACTION, objectToByteArray(sqlcitaTransaction), (errorCode, msg, responseData) -> {
                if (errorCode != Code.SUCCESS.getCode()) {
                    receiptCallback.onResponse(errorCode, msg, null);
                } else {
                    Receipt receipt = new Receipt();
                    String[] result = new String[1];
                    result[0] = new String(responseData, StandardCharsets.UTF_8);
                    receipt.setResult(result);
                    receipt.setCode(errorCode);
                    receipt.setMessage(msg);
                    receipt.setMethod(transaction.getMethod());
                    receipt.setArgs(transaction.getArgs());
                    receipt.setPath(transaction.getPath());
                    receipt.setTransactionBytes("".getBytes(StandardCharsets.UTF_8));
                    receipt.setTransactionHash("");
                    receipt.setBlockNumber(0);
                    receiptCallback.onResponse(errorCode, msg, receipt);
                    log.info("回调结果:");
                    log.info("errorCode: " + errorCode + ", msg: " + msg + ", responseData: " + Arrays.toString(responseData) + ", receipt: " + receipt);
                }

            });

        } catch (CrossChainRouterException CrossChainRouterException) {
            log.error("[适配层] sendTransaction 异常 " + CrossChainRouterException.getCode() + "," + CrossChainRouterException.getMessage());
            receiptCallback.onResponse(CrossChainRouterException.getCode(), CrossChainRouterException.getMessage(), new Receipt(CrossChainRouterException.getCode(), CrossChainRouterException.getMessage()));

        } catch (Exception e) {
            log.error("[适配层] sendTransaction 异常 " + Code.UNEXPECTED_ERROR.getCode() + ", " + Code.UNEXPECTED_ERROR.getMessage());
            receiptCallback.onResponse(Code.UNEXPECTED_ERROR.getCode(), Code.UNEXPECTED_ERROR.getMessage(), new Receipt(Code.UNEXPECTED_ERROR));
        }

    }

    /**
     * 发送 call
     * @param account
     * @param callRequest
     * @param callResponseCallback
     */
    @Override
    public void call(Account account, CallRequest callRequest, CallResponseCallback callResponseCallback) {
        try {
            String path = callRequest.getPath();
            log.info("[适配层] call 处理资源路径 " + path);
            connection.asyncSend(path, TransactionConstant.Type.CALL, objectToByteArray(callRequest), (errorCode, msg, responseData) -> {
                if (errorCode != Code.SUCCESS.getCode()) {
                    callResponseCallback.onResponse(errorCode, msg, null);
                } else {
                    CallResponse callresponse = new CallResponse();

                    if (responseData == null) {
                        callresponse.setResult(new String[]{});
                    } else {
                        String[] results = new String[1];
                        results[0] = new String(responseData, StandardCharsets.UTF_8);
                        callresponse.setResult(results);
                    }

                    callresponse.setCode(errorCode);
                    callresponse.setMessage(msg);
                    callresponse.setPath(callRequest.getPath());
                    callresponse.setMethod(callRequest.getMethod());
                    callresponse.setArgs(callRequest.getArgs());

                    callResponseCallback.onResponse(errorCode, msg, callresponse);

                    log.info("[适配层] SQLCITADriver回调结果:");
                    log.info("callresponse: " + callresponse + ", errorCode: " + errorCode + ", msg: " + msg + ", responseData: " + Arrays.toString(responseData));
                }

            });

        } catch (CrossChainRouterException CrossChainRouterException) {
            log.error("[适配层] call 异常 " + CrossChainRouterException.getCode() + ", " + CrossChainRouterException.getMessage());
            callResponseCallback.onResponse(CrossChainRouterException.getCode(), CrossChainRouterException.getMessage(), new CallResponse(CrossChainRouterException.getCode(), CrossChainRouterException.getMessage()));

        } catch (Exception e) {
            log.error("[适配层] call 异常 " + Code.UNEXPECTED_ERROR.getCode() + "," + Code.UNEXPECTED_ERROR.getMessage());
            callResponseCallback.onResponse(Code.UNEXPECTED_ERROR.getCode(), Code.UNEXPECTED_ERROR.getMessage(), new CallResponse(Code.UNEXPECTED_ERROR));
        }

    }

    @Override
    public void getTransactionReceipt(String var1, ReceiptCallback var2) {

    }

    @Override
    public void getBlockByHash(String var1, BlockCallback var2) {

    }

    @Override
    public void getBlockByNumber(long var1, BlockCallback var3) {

    }

    @Override
    public long getBlockNumber() {
        return 0;
    }

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public String getSignatureType() {
        return SIGNATURE_TYPE;
    }

    @Override
    public void listResources(ResourcesCallback var1) {

    }
}
