package com.ouyeel.bcp.cross.evidence.application.entity;

import com.ouyeel.bcp.cross.evidence.protocol.CallRequest;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@Data
public class AsyncCallRequest {
    private Integer id;
    private String callBackUrl;
    private CallRequest callRequest;

    public AsyncCallRequest(String callBackUrl, CallRequest callRequest) {
        this.callBackUrl = callBackUrl;
        this.callRequest = callRequest;
    }

}
