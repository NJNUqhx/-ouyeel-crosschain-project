package com.ouyeel.bcp.cross.evidence.application.entity;

import com.ouyeel.bcp.cross.evidence.protocol.CallResponse;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AsyncCallResponse {
    private Integer requestId;
    private String callBackUrl;
    private CallResponse callResponse;
}
