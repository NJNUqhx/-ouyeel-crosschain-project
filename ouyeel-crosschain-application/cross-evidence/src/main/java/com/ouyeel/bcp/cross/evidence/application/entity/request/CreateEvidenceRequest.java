package com.ouyeel.bcp.cross.evidence.application.entity.request;

import com.ouyeel.bcp.cross.evidence.application.validation.ValidTimeFormat;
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
public class CreateEvidenceRequest implements CrossChainSign {
    @NotBlank(message = "CreateEvidenceRequest 系统ID不能为空或者空白")
    private String systemId;

    @NotBlank(message = "CreateEvidenceRequest 请求序列号不能为空或者空白")
    private String requestSn;

    @NotBlank(message = "CreateEvidenceRequest 业务类型不能为空或者空白")
    private String businessType;

    @NotBlank(message = "CreateEvidenceRequest 业务ID不能为空或者空白")
    private String businessId;

    @NotBlank(message = "CreateEvidenceRequest 业务流水号不能为空或者空白")
    private String businessFlowId;

    @NotBlank(message = "CreateEvidenceRequest 业务数据不能为空或者空白")
    private String businessData;

    @NotBlank(message = "CreateEvidenceRequest 请求时间不能为空或者空白")
    private String requestTime;

    @NotBlank(message = "CreateEvidenceRequest 发送方不能为空或者空白")
    private String sender;

    @NotNull(message = "CreateEvidenceRequest 签名不能为空")
    private String sign;

    @Override
    public String prepareSigningData() {
        return systemId + requestSn + businessType + businessId + businessFlowId + businessData + requestTime + sender;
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