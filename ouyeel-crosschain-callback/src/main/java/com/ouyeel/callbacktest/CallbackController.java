package com.ouyeel.callbacktest;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Slf4j
@RequestMapping("/callback")
public class CallbackController {

    @PostMapping("/response")
    public CallbackResponse receiveResponse(@RequestBody CallbackRequest request) {
        log.info("receive response: {}", request);
        return new CallbackResponse(0, "success");
    }

    @Data
    private static class CallbackResponse {
        private Integer code;
        private String message;

        // 构造器，getter，setter方法
        public CallbackResponse(Integer code, String message) {
            this.code = code;
            this.message = message;
        }
    }

    @Data
    private static class CallbackRequest {
        private int txResultCode; // 上链存证结果响应码
        private String txResultMessage; // 上链存证结果响应信息
        private List<TxResultData> txResultData;

        @Data
        public static class TxResultData {
            private String systemId; // 请求方系统id
            private String requestSn; // 请求唯一序列号
            private String businessType; // 业务单据类型（可选）
            private String txHash; // 交易哈希
            private String blockNumber; // 交易块高
            private String blockTime; // 交易时间
            private String path; // 区块链路径
            private String method; // 合约方法
        }
    }
}
