package com.ouyeel.bcp.cross.router.adapter.sqlcita.utils;

import com.ouyeel.bcp.cross.router.protocol.Transaction;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SQLCITATransaction implements Serializable {
    private Transaction transaction;
    private String pubKey;
    private String priKey;
}
