package com.ccyv1.ccy_ai;

import com.ccyv1.ccy_ai.ai.model.enums.CodeGenTypeEnum;
import com.ccyv1.ccy_ai.core.AiCodeGeneratorFacade;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.core.publisher.Flux;

import java.io.File;
import java.util.List;

@SpringBootTest
class AiCodeGeneratorFacadeTest {

    @Resource
    private AiCodeGeneratorFacade aiCodeGeneratorFacade;

    @Test
    void generateAndSaveCode() {
        File file = aiCodeGeneratorFacade.generateAndSaveCode("生成一个登录页面，总共不超过 20 行代码", CodeGenTypeEnum.MULTI_FILE, 1L);
        Assertions.assertNotNull(file);
    }

    @Test
    void generateAndSaveCodeStream() {
        Flux<String> codeStream = aiCodeGeneratorFacade.generateAndSaveCodeStream("生成一个登录页面，总共不超过 20 行代码", CodeGenTypeEnum.HTML, 1L);
        // 阻塞等待所有数据收集完成
        List<String> result = codeStream.collectList().block();
        // 验证结果
        Assertions.assertNotNull(result);
        // 拼接字符串，得到完整内容
        String completeContent = String.join("", result);
        Assertions.assertNotNull(completeContent);
    }

    @Test
    void generateVueProjectCodeStream() {
        Flux<String> codeStream = aiCodeGeneratorFacade.generateAndSaveCodeStream(
                "我叫陈曹宇请为我创建一个科幻风格的个人摄影博客网站，使用 Vue3 组合式 API 与 Vue Router 开发为包含两个页面的单页应用。首页为全屏沉浸式科幻着陆页，背景使用深空黑配合动态粒子星空与微弱流动网格特效，中央放置带有全息投影边框和玻璃拟态效果的个人简介卡片，包含头像占位、摄影师姓名、职业标签以及带有打字机效果的简短中文介绍文字，底部设置一个带有脉冲霓虹光效的\\\"进入档案\\\"按钮，点击后通过像素化溶解风格的数字传送过渡动画跳转至作品展示页；作品展示页顶部保留极简科幻风格导航栏，主体采用左侧垂直时间轴导航，右侧展示对应日期的摄影作品网格，每张作品卡片包含懒加载的占位缩略图、拍摄日期、作品标题及光圈快门 ISO 等 EXIF 参数，点击作品弹出带有全息边框的全屏灯箱查看大图与完整拍摄信息，鼠标悬停时显示\\\"数据加载中\\\"风格的科幻提示。整体视觉配色以深空黑为主背景，霓虹青、电光紫、数据绿为强调色，全站叠加扫描线效果，标题使用故障艺术文字，正文使用 Noto Sans SC 字体，配合自定义科幻光标、滚动视差渐显、页面切换音效感的动画反馈，确保桌面端为左右分栏布局、移动端自动切换为顶部时间轴与垂直瀑布流网格的响应式适配。使用 picsum.photos 提供 8 张占位图并按三个日期分类展示，所有文本使用真实有意义的中文摄影相关内容，组件按页面和可复用模块合理拆分，样式统一使用原生 CSS 实现，严禁使用任何状态管理库、类型校验库或 UI 组件库，最终输出完整可运行且能通过 npm install、npm run dev 和 npm run build 正常使用的 Vue3 工程项目，文件总数控制在 30 个以内",
                CodeGenTypeEnum.VUE_PROJECT, 3L);
        // 阻塞等待所有数据收集完成
        List<String> result = codeStream.collectList().block();
        // 验证结果
        Assertions.assertNotNull(result);
        String completeContent = String.join("", result);
        Assertions.assertNotNull(completeContent);
    }
}
