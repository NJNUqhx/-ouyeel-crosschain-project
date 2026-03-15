package com.ouyeel.bcp.cross.evidence.protocol;


import com.ouyeel.bcp.cross.evidence.application.validation.ValidPathFormat;
import com.ouyeel.bcp.cross.evidence.common.constants.OperationType;
import com.ouyeel.bcp.cross.evidence.utils.AccountUtil;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class CallRequest implements CrossChainSign, Serializable {
    @NotBlank(message = "CallRequest 资源路径不能为空或者空白")
    @ValidPathFormat(message = "CallRequest path格式无效")
    private String path;

    @NotBlank(message = "CallRequest 方法不能为空或者空白")
    private String method;

    @NotNull(message = "CallRequest 参数字段缺失")
    private String[] args;

    @NotNull(message = "CallRequest nonce字段缺失")
    private long nonce;

    @NotBlank(message = "CallRequest 发送方不能为空或者空白")
    private String sender;

    @NotNull(message = "CallRequest 签名字段缺失")
    private String sign;

    public CallRequest() {
    }

    @Override
    public String prepareSigningData() {
        StringBuilder data = new StringBuilder(path + method);
        for (String arg : args) {
            data.append(arg);
        }
        data.append(nonce).append(sender);
        return data.toString();
    }

    @Override
    public byte[] retrieveSignedData() {
        return AccountUtil.decodeByteArray(sign);
    }

    @Override
    public Integer getType() {
        return OperationType.CALL;
    }
}
