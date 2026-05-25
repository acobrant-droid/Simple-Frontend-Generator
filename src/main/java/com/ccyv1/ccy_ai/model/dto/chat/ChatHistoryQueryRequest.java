package com.ccyv1.ccy_ai.model.dto.chat;

import com.ccyv1.ccy_ai.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@EqualsAndHashCode(callSuper = true)
@Data
public class ChatHistoryQueryRequest extends PageRequest implements Serializable {

    private Long appId;

    private Long userId;

    private String messageType;

    private static final long serialVersionUID = 1L;
}
