package com.ouyeel.bcp.cross.evidence.application.entity;

import com.ouyeel.bcp.cross.evidence.protocol.Receipt;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
public class AsyncReceipt {
    private String callBackUrl;
    private Receipt receipt;

}
