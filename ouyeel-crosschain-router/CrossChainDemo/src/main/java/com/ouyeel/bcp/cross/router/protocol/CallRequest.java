package com.ouyeel.bcp.cross.router.protocol;



import com.ouyeel.bcp.cross.router.utils.AccountUtil;
import com.ouyeel.bcp.cross.router.common.constants.OperationType;
import com.ouyeel.bcp.cross.router.validation.ValidPathFormat;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class CallRequest implements CrossChainSign, Serializable {
    @NotBlank(message = "CallRequest 资源路径不能为空")
    @ValidPathFormat(message = "CallRequest path格式无效")
    private String path;

    @NotNull(message = "CallRequest 方法字段缺失")
    @NotBlank(message = "CallRequest 方法不能为空")
    private String method;

    @NotNull(message = "CallRequest 参数字段缺失")
    private String[] args;

    @NotNull(message = "CallRequest nonce字段缺失")
    private long nonce;

    @NotNull(message = "CallRequest 发送方字段缺失")
    @NotBlank(message = "CallRequest 发送方不能为空")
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
