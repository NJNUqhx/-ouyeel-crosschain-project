package com.ouyeel.bcp.cross.evidence.application.entity.request;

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
public class QueryEvidenceRequest implements CrossChainSign {
    @NotBlank(message = "QueryEvidenceRequest 系统ID不能为空或者空白")
    private String systemId;

    @NotBlank(message = "QueryEvidenceRequest 请求序列号不能为空或者空白")
    private String requestSn;

    @NotBlank(message = "QueryEvidenceRequest 业务类型不能为空或者空白")
    private String businessType;

    @NotBlank(message = "QueryEvidenceRequest 发送方不能为空或者空白")
    private String sender;

    @NotNull(message = "QueryEvidenceRequest 签名字段不能为空")
    private String sign;

    @Override
    public String prepareSigningData() {
        return systemId + requestSn + sender;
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
