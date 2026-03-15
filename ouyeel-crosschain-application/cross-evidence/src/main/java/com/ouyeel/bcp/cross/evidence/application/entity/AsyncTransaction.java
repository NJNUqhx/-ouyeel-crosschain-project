package com.ouyeel.bcp.cross.evidence.application.entity;

import com.ouyeel.bcp.cross.evidence.protocol.Transaction;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AsyncTransaction {
    private Transaction transaction;
    private String callbackUrl;
}
