package com.ouyeel.bcp.cross.evidence.application.entity.dto;

import com.ouyeel.bcp.cross.evidence.application.entity.request.QueryEvidenceRequest;
import com.ouyeel.bcp.cross.evidence.application.validation.ValidPathFormat;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class QueryEvidenceDTO {
    @NotBlank(message = "QueryEvidenceDTO 资源路径路径不能为空或者空白")
    @ValidPathFormat(message = "QueryEvidenceDTO path格式无效")
    private String path;

    @NotBlank(message = "QueryEvidenceDTO 方法不能为空或者空白")
    private String method;

    @Valid
    @NotNull(message = "QueryEvidenceDTO 请求字段缺失")
    private QueryEvidenceRequest request;
}
