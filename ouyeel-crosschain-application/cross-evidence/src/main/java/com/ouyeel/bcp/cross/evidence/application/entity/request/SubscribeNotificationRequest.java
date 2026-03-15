package com.ouyeel.bcp.cross.evidence.application.entity.request;

import com.ouyeel.bcp.cross.evidence.application.validation.ValidInvokeTime;
import com.ouyeel.bcp.cross.evidence.application.validation.ValidTimeNULLFormat;
import com.ouyeel.bcp.cross.evidence.protocol.CrossChainSign;
import com.ouyeel.bcp.cross.evidence.utils.AccountUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import static com.ouyeel.bcp.cross.evidence.common.constants.OperationType.SEND_TRANSACTION;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class SubscribeNotificationRequest implements CrossChainSign {
    @ValidTimeNULLFormat(message = "SubscribeNotificationRequest endTime 时间格式不正确")
    private String endTime;

    // 最小间隔 5 分钟
    // 最大间隔 24 * 60 分钟
    @Max(1440)
    @Min(1)
    private Integer intervalTime;

    @NotBlank(message = "SubscribeNotificationRequest 业务类型不能为空或者空白")
    private String businessType;

    @NotBlank(message = "SubscribeNotificationRequest 发送方不能为空或者空白")
    private String sender;

    @NotBlank(message = "SubscribeNotificationRequest 请求时间不能为空或者空白")
    @ValidInvokeTime(message = "SubscribeNotificationRequest 请求时间格式不正确或者超时")
    private String invokeTime;

    @NotNull(message = "SubscribeNotificationRequest 签名不能为空")
    private String sign;

    @Override
    public String prepareSigningData() {
        return endTime + intervalTime + businessType + sender + invokeTime;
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
