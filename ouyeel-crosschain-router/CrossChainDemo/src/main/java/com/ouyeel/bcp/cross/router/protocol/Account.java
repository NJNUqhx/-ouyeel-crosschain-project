package com.ouyeel.bcp.cross.router.protocol;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Account {
    private String identity;
    private String pubKey;
    private String priKey;
}
