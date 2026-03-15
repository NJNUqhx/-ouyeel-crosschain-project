package com.ouyeel.bcp.cross.evidence.application.entity.dto;

import com.ouyeel.bcp.cross.evidence.application.entity.request.CreateEvidenceRequest;
import com.ouyeel.bcp.cross.evidence.application.validation.ValidPathListFormat;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class SyncEvidenceDTO {
    @NotNull(message = "SyncEvidenceDTO 资源路径字段缺失")
    @ValidPathListFormat(message = "SyncEvidenceDTO 资源路径格式不正确")
    private List<String> path;

    @NotNull(message = "SyncEvidenceDTO 方法字段缺失")
    private List<@NotBlank(message = "SyncEvidenceDTO 方法不能为空") String> method;


    @NotNull(message = "SyncEvidenceDTO 回调地址字段缺失")
    private String callbackUrl;

    @NotNull(message = "SyncEvidenceDTO 请求字段缺失")
    @Valid
    CreateEvidenceRequest request;
}
