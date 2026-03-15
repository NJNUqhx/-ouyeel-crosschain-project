package com.ouyeel.bcp.cross.evidence.protocol;

import com.ouyeel.bcp.cross.evidence.common.constants.OperationType;
import com.ouyeel.bcp.cross.evidence.utils.AccountUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AccountRequest implements Serializable, CrossChainSign {
    @NotNull(message = "AccountRequest 方法字段缺失")
    @NotBlank(message = "AccountRequest 方法不能为空")
    private String method;

    @NotNull(message = "AccountRequest 参数字段缺失")
    private String[] args;


    @NotNull(message = "AccountRequest 发送方字段缺失")
    @NotBlank(message = "AccountRequest 发送方不能为空")
    private String sender;

    @NotNull(message = "AccountRequest 签名字段缺失")
    private String sign;


    @Override
    public String prepareSigningData() {
        StringBuilder data = new StringBuilder(method);
        if (args != null)
            for (String arg : args) {
                data.append(arg);
            }
        data.append(sender);
        return data.toString();
    }

    @Override
    public byte[] retrieveSignedData() {
        return AccountUtil.decodeByteArray(sign);
    }

    @Override
    public Integer getType() {
        return OperationType.GENERAL;
    }

}
