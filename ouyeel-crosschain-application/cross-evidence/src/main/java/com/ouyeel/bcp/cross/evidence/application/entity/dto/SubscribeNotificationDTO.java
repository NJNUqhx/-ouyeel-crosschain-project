package com.ouyeel.bcp.cross.evidence.application.entity.dto;

import com.ouyeel.bcp.cross.evidence.application.entity.request.SubscribeNotificationRequest;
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
public class SubscribeNotificationDTO {
    @NotBlank(message = "SubscribeNotificationDTO 资源路径不能为空或者空白")
    @ValidPathFormat(message = "SubscribeNotificationDTO path格式无效")
    private String path;

    @NotBlank(message = "SubscribeNotificationDTO 方法不能为空或者空白")
    private String method;

    @NotNull(message = "SubscribeNotificationDTO 回调地址字段缺失")
    private String callbackUrl;

    @Valid
    @NotNull(message = "SubscribeNotificationDTO request字段缺失")
    private SubscribeNotificationRequest request;
}
