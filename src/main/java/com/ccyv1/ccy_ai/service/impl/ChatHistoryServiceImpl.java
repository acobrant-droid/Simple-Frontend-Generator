package com.ccyv1.ccy_ai.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.ccyv1.ccy_ai.model.enums.ChatHistoryMessageTypeEnum;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.ccyv1.ccy_ai.exception.BusinessException;
import com.ccyv1.ccy_ai.exception.ErrorCode;
import com.ccyv1.ccy_ai.model.dto.chat.ChatHistoryQueryRequest;
import com.ccyv1.ccy_ai.model.entity.ChatHistory;
import com.ccyv1.ccy_ai.mapper.ChatHistoryMapper;
import com.ccyv1.ccy_ai.service.ChatHistoryService;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 对话历史服务实现类
 *
 * @author ccy
 */
@Slf4j
@Service
public class ChatHistoryServiceImpl extends ServiceImpl<ChatHistoryMapper, ChatHistory> implements ChatHistoryService {

    /**
     * 构建查询条件包装器
     *
     * @param chatHistoryQueryRequest 查询请求参数
     * @return 查询包装器
     */
    @Override
    public QueryWrapper getQueryWrapper(ChatHistoryQueryRequest chatHistoryQueryRequest) {
        if (chatHistoryQueryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求参数为空");
        }
        Long appId = chatHistoryQueryRequest.getAppId();
        Long userId = chatHistoryQueryRequest.getUserId();
        String messageType = chatHistoryQueryRequest.getMessageType();
        String sortField = chatHistoryQueryRequest.getSortField();
        String sortOrder = chatHistoryQueryRequest.getSortOrder();
        return QueryWrapper.create()
                .eq("appId", appId)
                .eq("userId", userId)
                .eq("messageType", messageType)
                .orderBy(sortField, "ascend".equals(sortOrder));
    }

    /**
     * 查询指定应用的最新对话历史
     *
     * @param appId 应用ID
     * @param limit 查询数量限制
     * @return 对话历史列表（按创建时间倒序）
     */
    @Override
    public List<ChatHistory> listLatestByAppId(Long appId, int limit) {
        QueryWrapper qw = QueryWrapper.create()
                .eq("appId", appId)
                .orderBy("createTime", false)
                .limit(limit);
        return this.list(qw);
    }

    /**
     * 游标分页查询 - 查询指定ID之前的对话历史
     *
     * @param appId    应用ID
     * @param cursorId 游标ID（查询该ID之前的记录）
     * @param limit    查询数量限制
     * @return 对话历史列表（按ID倒序）
     */
    @Override
    public List<ChatHistory> listBeforeCursor(Long appId, Long cursorId, int limit) {
        QueryWrapper qw = QueryWrapper.create()
                .eq("appId", appId)
                .lt("id", cursorId)
                .orderBy("id", false)
                .limit(limit);
        return this.list(qw);
    }

    @Override
    public ChatHistory saveMessage(Long appId, Long userId, String message, String messageType) {
        ChatHistory chatHistory = new ChatHistory();
        chatHistory.setAppId(appId);
        chatHistory.setUserId(userId);
        chatHistory.setMessage(message);
        chatHistory.setMessageType(messageType);
        this.save(chatHistory);
        return chatHistory;
    }

    public int loadChatHistoryToMemory(Long appId, MessageWindowChatMemory chatMemory,int maxCount){
        try{
            //构建查询条件，起始点为1而不是0，用于排除最新的用户信息
            QueryWrapper queryWrapper = QueryWrapper.create()
                    .eq(ChatHistory::getAppId,appId)
                    .orderBy(ChatHistory::getCreateTime,false)
                    .limit(1, maxCount);
            List<ChatHistory> historyList = this.list(queryWrapper);
            if(CollUtil.isEmpty(historyList)){
                return 0;
            }
            //反转列表，确保按照时间正序（老的在前，新的在后）
            historyList = historyList.reversed();
            //按照时间顺序添加到记忆中去
            int loadedCount = 0;
            //先清理历史缓存，防止重复加载
            chatMemory.clear();
            for(ChatHistory history : historyList){
                if(ChatHistoryMessageTypeEnum.USER.getValue().equals(history.getMessageType())){
                    chatMemory.add(UserMessage.from(history.getMessage()));
                    loadedCount++;
                }else if(ChatHistoryMessageTypeEnum.AI.getValue().equals(history.getMessageType())){
                    chatMemory.add(AiMessage.from(history.getMessage()));
                    loadedCount++;
                }
            }
            log.info("成功为appID:{}加载了{}条历史对话",appId,loadedCount);
            return loadedCount;
        }catch (Exception e){
            log.error("加载历史对话失败：appId:{},error:{}",appId,e.getMessage(),e);
            //虽然加载失败但是并不影响系统对话，只是没有上下文而已，所以不终止
            return 0;
        }
    }
}
