package com.ouyeel.bcp.cross.evidence.application.service;


import com.ouyeel.bcp.cross.evidence.protocol.CallRequest;
import com.ouyeel.bcp.cross.evidence.protocol.CallResponse;
import com.ouyeel.bcp.cross.evidence.sdk.RouterSDK;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class CrossChainQueryService {
    private final RouterSDK routerSDK;
    @Autowired
    public CrossChainQueryService(RouterSDK routerSDK) {
        this.routerSDK = routerSDK;
    }
    /**
     * 查询存证
     * @param callRequest 查询请求
     * @return 查询响应
     */
    public CallResponse queryEvidence(CallRequest callRequest) {
        String txId = callRequest.getSender() + "_" + callRequest.getNonce();
        try {
            log.info("[应用Service] 查询存证 txId={}, path={}", txId, callRequest.getPath());
            return routerSDK.call(callRequest);
        } catch (Exception e) {
            log.error("[应用Service] 查询异常 txId={}", txId, e);
            throw new RuntimeException(e);
        }
    }
}
