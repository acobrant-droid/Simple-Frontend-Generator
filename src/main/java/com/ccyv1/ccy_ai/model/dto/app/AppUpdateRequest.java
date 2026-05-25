package com.ccyv1.ccy_ai.model.dto.app;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

@Data
public class AppUpdateRequest implements Serializable {

    @NotNull(message = "应用 id 不能为空")
    private Long id;

    private String appName;

    private static final long serialVersionUID = 1L;
}
