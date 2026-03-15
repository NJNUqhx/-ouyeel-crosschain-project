package com.ouyeel.bcp.cross.router.protocol;

import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Data
public class ValidationRequest {
    private List<String> paths;
    private String sender;
    private String originalData;
    private byte[] signedData;
    private Integer type;
}
