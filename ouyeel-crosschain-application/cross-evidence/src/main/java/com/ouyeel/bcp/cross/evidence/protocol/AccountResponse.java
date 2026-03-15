package com.ouyeel.bcp.cross.evidence.protocol;

import com.ouyeel.bcp.cross.evidence.common.constants.Code;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountResponse implements Serializable {
    private int code;
    private String message;
    private String[] result;

    public AccountResponse(Code code){
        this.code = code.getCode();
        this.message = code.getMessage();
        this.result = null;
    }
}
