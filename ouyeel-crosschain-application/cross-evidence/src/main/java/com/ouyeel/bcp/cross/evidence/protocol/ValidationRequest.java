package com.ouyeel.bcp.cross.evidence.protocol;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ValidationRequest {
    private List<String> paths;
    private String sender;
    private String originalData;
    private byte[] signedData;
    private Integer type;
}
