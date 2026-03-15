package com.ouyeel.bcp.cross.evidence.application.entity.dto;

import com.ouyeel.bcp.cross.evidence.application.entity.request.CreateEvidenceRequest;
import com.ouyeel.bcp.cross.evidence.application.validation.ValidPathFormat;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class CreateEvidenceDTO {
    @NotBlank(message = "CreateEvidenceDTO 资源路径不能为空或者空白")
    @ValidPathFormat(message = "CreateEvidenceDTO path格式无效")
    private String path;

    @NotBlank(message = "CreateEvidenceDTO 方法不能为空或者空白")
    private String method;

    @NotNull(message = "CreateEvidenceDTO 回调地址不能为空")
    private String callbackUrl;

    @Valid
    @NotNull(message = "CreateEvidenceDTO 请求字段缺失")
    private CreateEvidenceRequest request;
}
