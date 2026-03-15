package com.ouyeel.bcp.cross.evidence.protocol;


import com.ouyeel.bcp.cross.evidence.common.constants.Code;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CallResponse implements Serializable {
    private String[] result;
    private long code;
    private String message;
    private String path;
    private String method;
    private String[] args;

    public CallResponse(Code code) {
        this.code = code.getCode();
        this.message = code.getMessage();
    }

    public CallResponse(int code, String message) {
        this.code = code;
        this.message = message;
    }

}