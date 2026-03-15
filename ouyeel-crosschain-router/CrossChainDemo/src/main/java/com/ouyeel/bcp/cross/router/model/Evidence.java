package com.ouyeel.bcp.cross.router.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 通用单据结构
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Evidence {
    private String systemId;
    private String requestSn;
    private String businessType;
    private String businessId; // sqlcita
    private String businessFlowId;
    private String businessData; // json
    private String requestTime;
}