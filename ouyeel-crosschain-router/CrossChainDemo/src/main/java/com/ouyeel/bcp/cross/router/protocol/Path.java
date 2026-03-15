package com.ouyeel.bcp.cross.router.protocol;

import lombok.Data;

@Data
public class Path {
    private String zone;
    private String chain;
    private String resource;
}
