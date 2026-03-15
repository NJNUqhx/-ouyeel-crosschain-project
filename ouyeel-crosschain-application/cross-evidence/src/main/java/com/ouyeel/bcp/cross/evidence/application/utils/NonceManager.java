package com.ouyeel.bcp.cross.evidence.application.utils;
import java.util.concurrent.TimeUnit;


import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.ouyeel.bcp.cross.evidence.application.entity.request.CreateEvidenceRequest;
import com.ouyeel.bcp.cross.evidence.common.exception.CrossChainApplicationException;
import com.ouyeel.bcp.cross.evidence.common.constants.Code;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class NonceManager {

    private final Cache<String, Long> nonceStore;
    private final boolean enableCheck;

    public NonceManager(
            @Value("${nonce.expiration.time:5}") long expirationTime,
            @Value("${nonce.enable-check:true}") boolean enableCheck  // 从配置中读取是否启用检查
    ) {
        this.enableCheck = enableCheck;
        this.nonceStore = CacheBuilder.newBuilder()
                .expireAfterWrite(expirationTime, TimeUnit.valueOf("MINUTES"))
                .build();
    }

    public void validateNonce(CreateEvidenceRequest request) {
        if (!enableCheck) {
            log.debug("Nonce重复校验已关闭，跳过校验");
            return;
        }
        String requestSn = request.getRequestSn();
        String systemId = request.getSystemId();
        String nonce = requestSn + systemId;

        Long existing = nonceStore.asMap().putIfAbsent(nonce, System.currentTimeMillis());
        if (existing != null) {
            log.info("nonce重复{}", nonce);
            throw new CrossChainApplicationException(
                    Code.APPLICATION_NONCE_REPEATED.getCode(),
                    String.format("%s: nonce [%s] is repeated", Code.APPLICATION_NONCE_REPEATED.getMessage(), nonce)
            );
        } else {
            markNonceAsUsed(nonce);
            log.debug("不重复，标记{}", nonce);
        }
    }

    public void markNonceAsUsed(String nonce) {
        nonceStore.put(nonce, System.currentTimeMillis());
    }
}

