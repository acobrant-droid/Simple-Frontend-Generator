package com.ccyv1.ccy_ai.service;

import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.service.IService;
import com.ccyv1.ccy_ai.model.dto.chat.ChatHistoryQueryRequest;
import com.ccyv1.ccy_ai.model.entity.ChatHistory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;

import java.util.List;

public interface ChatHistoryService extends IService<ChatHistory> {

    QueryWrapper getQueryWrapper(ChatHistoryQueryRequest chatHistoryQueryRequest);

    List<ChatHistory> listLatestByAppId(Long appId, int limit);

    List<ChatHistory> listBeforeCursor(Long appId, Long cursorId, int limit);

    ChatHistory saveMessage(Long appId, Long userId, String message, String messageType);
    int loadChatHistoryToMemory(Long appId, MessageWindowChatMemory chatMemory, int maxCount);
}
