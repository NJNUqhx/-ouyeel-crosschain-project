package com.ouyeel.bcp.cross.router.adapter.sqlcita.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EvidenceInfo {
    private String tableName;
    private List<String> dataInfo;

    private static final ObjectMapper mapper = new ObjectMapper();

}
