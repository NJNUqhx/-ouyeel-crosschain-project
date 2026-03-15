package com.ouyeel.bcp.cross.evidence.protocol;

import com.ouyeel.bcp.cross.evidence.common.constants.Code;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Receipt implements Serializable {
    private String[] result;
    private int code;
    private String message;
    private String path;
    private String method;
    private String[] args;
    private String transactionHash;
    private byte[] transactionBytes;
    private long blockNumber;

    public Receipt(Code code){
        this.code = code.getCode();
        this.message = code.getMessage();
    }

    public Receipt(int code, String message){
        this.code = code;
        this.message = message;
    }

}
