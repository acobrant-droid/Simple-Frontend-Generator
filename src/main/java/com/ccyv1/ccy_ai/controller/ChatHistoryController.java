package com.ccyv1.ccy_ai.controller;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.ccyv1.ccy_ai.annotation.AuthCheck;
import com.ccyv1.ccy_ai.common.BaseResponse;
import com.ccyv1.ccy_ai.common.ResultUtils;
import com.ccyv1.ccy_ai.constant.UserConstant;
import com.ccyv1.ccy_ai.exception.BusinessException;
import com.ccyv1.ccy_ai.exception.ErrorCode;
import com.ccyv1.ccy_ai.exception.ThrowUtils;
import com.ccyv1.ccy_ai.model.dto.chat.ChatHistoryQueryRequest;
import com.ccyv1.ccy_ai.model.entity.App;
import com.ccyv1.ccy_ai.model.entity.ChatHistory;
import com.ccyv1.ccy_ai.model.entity.User;
import com.ccyv1.ccy_ai.service.AppService;
import com.ccyv1.ccy_ai.service.ChatHistoryService;
import com.ccyv1.ccy_ai.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/chatHistory")
public class ChatHistoryController {

    @Resource
    private ChatHistoryService chatHistoryService;

    @Resource
    private AppService appService;

    @Resource
    private UserService userService;

    @GetMapping("/latest")
    public BaseResponse<List<ChatHistory>> listLatest(
            @RequestParam Long appId,
            @RequestParam(defaultValue = "10") int limit,
            HttpServletRequest request) {
        ThrowUtils.throwIf(appId == null || appId <= 0, ErrorCode.PARAMS_ERROR, "应用 ID 不能为空");
        ThrowUtils.throwIf(limit <= 0 || limit > 50, ErrorCode.PARAMS_ERROR, "每页最多查询 50 条");
        User loginUser = userService.getLoginUser(request);
        checkAppAccess(appId, loginUser);
        List<ChatHistory> list = chatHistoryService.listLatestByAppId(appId, limit);
        return ResultUtils.success(list);
    }

    @GetMapping("/before")
    public BaseResponse<List<ChatHistory>> listBeforeCursor(
            @RequestParam Long appId,
            @RequestParam Long cursorId,
            @RequestParam(defaultValue = "10") int limit,
            HttpServletRequest request) {
        ThrowUtils.throwIf(appId == null || appId <= 0, ErrorCode.PARAMS_ERROR, "应用 ID 不能为空");
        ThrowUtils.throwIf(cursorId == null || cursorId <= 0, ErrorCode.PARAMS_ERROR, "游标 ID 不能为空");
        ThrowUtils.throwIf(limit <= 0 || limit > 50, ErrorCode.PARAMS_ERROR, "每页最多查询 50 条");
        User loginUser = userService.getLoginUser(request);
        checkAppAccess(appId, loginUser);
        List<ChatHistory> list = chatHistoryService.listBeforeCursor(appId, cursorId, limit);
        return ResultUtils.success(list);
    }

    @PostMapping("/admin/list/page")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<ChatHistory>> listChatHistoryByAdmin(@RequestBody ChatHistoryQueryRequest chatHistoryQueryRequest) {
        ThrowUtils.throwIf(chatHistoryQueryRequest == null, ErrorCode.PARAMS_ERROR);
        long pageNum = chatHistoryQueryRequest.getPageNum();
        long pageSize = chatHistoryQueryRequest.getPageSize();
        QueryWrapper queryWrapper = chatHistoryService.getQueryWrapper(chatHistoryQueryRequest);
        Page<ChatHistory> page = chatHistoryService.page(Page.of(pageNum, pageSize), queryWrapper);
        return ResultUtils.success(page);
    }

    /**
     * 校验当前用户是否有权访问该应用的对话历史（仅应用创建者和管理员）
     */
    private void checkAppAccess(Long appId, User loginUser) {
        App app = appService.getById(appId);
        ThrowUtils.throwIf(app == null, ErrorCode.NOT_FOUND_ERROR, "应用不存在");
        if (!app.getUserId().equals(loginUser.getId()) && !UserConstant.ADMIN_ROLE.equals(loginUser.getUserRole())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
    }
}
