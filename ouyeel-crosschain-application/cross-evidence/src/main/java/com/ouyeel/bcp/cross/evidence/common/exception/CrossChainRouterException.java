package com.ouyeel.bcp.cross.evidence.common.exception;

import com.ouyeel.bcp.cross.evidence.common.constants.Code;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class CrossChainRouterException extends RuntimeException{
    private Integer code;

    public CrossChainRouterException(Code code) {
        super(code.getMessage());
        this.code = code.getCode();
    }

    public CrossChainRouterException(Integer code, String message) {
        super(message);
        this.code = code;
    }
}
