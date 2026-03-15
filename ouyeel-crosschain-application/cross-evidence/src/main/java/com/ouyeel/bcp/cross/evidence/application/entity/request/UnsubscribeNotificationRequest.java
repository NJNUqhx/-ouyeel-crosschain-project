package com.ouyeel.bcp.cross.evidence.application.entity.request;

import com.ouyeel.bcp.cross.evidence.application.validation.ValidInvokeTime;
import com.ouyeel.bcp.cross.evidence.protocol.CrossChainSign;
import com.ouyeel.bcp.cross.evidence.utils.AccountUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import static com.ouyeel.bcp.cross.evidence.common.constants.OperationType.SEND_TRANSACTION;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class UnsubscribeNotificationRequest implements CrossChainSign {
    @NotBlank(message = "UnsubscribeNotificationRequest 业务类型不能为空或者空白")
    private String businessType;

    @NotBlank(message = "UnsubscribeNotificationRequest 发送方不能为空或者空白")
    private String sender;

    @NotBlank(message = "UnsubscribeNotificationRequest 请求时间不能为空或者空白")
    @ValidInvokeTime(message = "UnsubscribeNotificationRequest 请求时间格式不正确或者超时")
    private String invokeTime;

    @NotNull(message = "UnsubscribeNotificationRequest 签名字段不能为空")
    private String sign;

    @Override
    public String prepareSigningData() {
        return businessType + sender + invokeTime;
    }

    @Override
    public byte[] retrieveSignedData() {
        return AccountUtil.decodeByteArray(sign);
    }

    @Override
    public Integer getType() {
        return SEND_TRANSACTION;
    }
}
