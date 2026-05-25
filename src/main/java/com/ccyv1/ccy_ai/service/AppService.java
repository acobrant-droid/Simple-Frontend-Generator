package com.ccyv1.ccy_ai.service;

import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.service.IService;
import com.ccyv1.ccy_ai.model.dto.app.AppAddRequest;
import com.ccyv1.ccy_ai.model.dto.app.AppQueryRequest;
import com.ccyv1.ccy_ai.model.entity.App;
import com.ccyv1.ccy_ai.model.entity.User;
import com.ccyv1.ccy_ai.model.vo.AppVO;
import reactor.core.publisher.Flux;

import java.util.List;

public interface AppService extends IService<App> {

    AppVO getAppVO(App app);

    List<AppVO> getAppVOList(List<App> appList);

    QueryWrapper getQueryWrapper(AppQueryRequest appQueryRequest);

    Flux<String> chatToGenCode(Long appId, String message, User loginUser);

    String deployApp(Long appId, User loginUser);

    void generateAppScreenshotAsync(Long appId, String appUrl);

    Long createApp(AppAddRequest appAddRequest, User loginUser);

    String rebuildApp(Long appId, User loginUser);
}
