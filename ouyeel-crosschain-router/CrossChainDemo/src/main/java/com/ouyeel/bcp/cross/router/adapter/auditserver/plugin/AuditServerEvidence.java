package com.ouyeel.bcp.cross.router.adapter.auditserver.plugin;

import com.ouyeel.bcp.cross.router.common.constants.Code;
import com.ouyeel.bcp.cross.router.common.exception.CrossChainRouterException;
import lombok.Data;
import org.bouncycastle.asn1.x509.GeneralName;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
@Data
public class AuditServerEvidence {
    // 成员变量
    private String uuid;
    private String businessType;
    private String businessId;
    private String requestTime;
    private String businessData;
    private String businessFlowId;
    private General general;

    // 构造方法
    public AuditServerEvidence(String uuId, String businessType, String businessId,
                               String businessFlowId, String businessData,String requestTime) {
        this.uuid = uuId;
        this.businessType = businessType;
        this.businessId = businessId;
        this.requestTime = requestTime;
        this.businessData = businessData;
        this.businessFlowId = businessFlowId;
        general = new General("uuid");
    }

    // 静态方法：将 String[] 转换为多个 Evidence 对象
    public static List<AuditServerEvidence> newEvidenceFromStringArray(String[] data) {
        if (data == null) {
            throw new IllegalArgumentException("Input array is null");
        }

        // 检查数组长度是否是 7 的倍数
        if (data.length % 7 != 0) {
            throw new CrossChainRouterException(Code.ADAPTER_EVIDENCE_ARGS_ERROR);
        }

        List<AuditServerEvidence> evidenceList = new ArrayList<>();
 //new String[]{request.getSystemId(), request.getRequestSn(), request.getBusinessType(), request.getBusinessId(), request.getBusinessFlowId(), request.getBusinessData(), request.getRequestTime()});
        // 每7个元素一组创建一个 AuditServerEvidence 对象
        for (int i = 0; i < data.length; i += 7) {
            evidenceList.add(new AuditServerEvidence(
                    data[i] + data[i+1],   // uuId 是前两个元素拼接
                    data[i+2],             // businessType
                    data[i+3],             // businessId
                    data[i+4],             // businessFlowId
                    data[i+5],             // businessData
                    data[i+6]              // requestTime
            ));
        }

        return evidenceList;
    }
}
