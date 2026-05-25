package com.ccyv1.ccy_ai;

import cn.hutool.core.bean.BeanUtil;
import com.ccyv1.ccy_ai.common.BaseResponse;
import com.ccyv1.ccy_ai.constant.UserConstant;
import com.ccyv1.ccy_ai.model.dto.user.*;
import com.ccyv1.ccy_ai.model.entity.User;
import com.ccyv1.ccy_ai.model.enums.UserRoleEnum;
import com.ccyv1.ccy_ai.model.vo.LoginUserVO;
import com.ccyv1.ccy_ai.model.vo.UserVO;
import com.ccyv1.ccy_ai.service.UserService;
import com.mybatisflex.core.paginate.Page;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.util.DigestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 用户服务测试类
 *
 * @author ccy
 */
@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class UserServiceTest {

    @Resource
    private UserService userService;

    // 测试用的账号信息（使用时间戳避免重复）
    private static final String TEST_ACCOUNT = "testuser_" + System.currentTimeMillis();
    private static final String TEST_PASSWORD = "12345678";
    private static final String TEST_ADMIN_ACCOUNT = "admin_" + (System.currentTimeMillis() + 1);
    private static final String TEST_ADMIN_PASSWORD = "12345678";

    private static Long testUserId;
    private static Long adminUserId;

    /**
     * 测试1：用户注册
     */
    @Test
    @Order(1)
    @DisplayName("测试用户注册")
    void testUserRegister() {
        System.out.println("========== 测试1：用户注册 ==========");
        
        // 正常注册
        long userId = userService.userRegister(TEST_ACCOUNT, TEST_PASSWORD, TEST_PASSWORD);
        assertTrue(userId > 0, "注册失败，用户ID应该大于0");
        testUserId = userId;
        System.out.println("✅ 注册成功，用户ID: " + userId);

        // 测试重复注册
        assertThrows(Exception.class, () -> {
            userService.userRegister(TEST_ACCOUNT, TEST_PASSWORD, TEST_PASSWORD);
        }, "重复注册应该抛出异常");
        System.out.println("✅ 重复注册正确抛出异常");

        // 测试密码不一致
        assertThrows(Exception.class, () -> {
            userService.userRegister("testuser002", TEST_PASSWORD, "different");
        }, "密码不一致应该抛出异常");
        System.out.println("✅ 密码不一致正确抛出异常");

        // 测试账号过短
        assertThrows(Exception.class, () -> {
            userService.userRegister("abc", TEST_PASSWORD, TEST_PASSWORD);
        }, "账号过短应该抛出异常");
        System.out.println("✅ 账号过短正确抛出异常");

        // 测试密码过短
        assertThrows(Exception.class, () -> {
            userService.userRegister("testuser003", "123", "123");
        }, "密码过短应该抛出异常");
        System.out.println("✅ 密码过短正确抛出异常");
        
        System.out.println();
    }

    /**
     * 测试2：创建管理员用户
     */
    @Test
    @Order(2)
    @DisplayName("测试创建管理员用户")
    void testCreateAdminUser() {
        System.out.println("========== 测试2：创建管理员用户 ==========");
        
        // 直接创建管理员用户（绕过注册逻辑）
        User adminUser = new User();
        adminUser.setUserAccount(TEST_ADMIN_ACCOUNT);
        adminUser.setUserPassword(DigestUtils.md5DigestAsHex((UserConstant.SALT + TEST_ADMIN_PASSWORD).getBytes()));
        adminUser.setUserName("测试管理员");
        adminUser.setUserRole(UserRoleEnum.ADMIN.getValue());
        
        boolean saved = userService.save(adminUser);
        assertTrue(saved, "管理员用户创建失败");
        adminUserId = adminUser.getId();
        System.out.println("✅ 管理员用户创建成功，ID: " + adminUserId);
        System.out.println();
    }

    /**
     * 测试3：用户登录
     */
    @Test
    @Order(3)
    @DisplayName("测试用户登录")
    void testUserLogin() {
        System.out.println("========== 测试3：用户登录 ==========");
        
        MockHttpServletRequest request = new MockHttpServletRequest();
        
        // 正常登录
        LoginUserVO loginUserVO = userService.userLogin(TEST_ACCOUNT, TEST_PASSWORD, request);
        assertNotNull(loginUserVO, "登录失败，返回值为null");
        assertEquals(TEST_ACCOUNT, loginUserVO.getUserAccount(), "登录用户账号不匹配");
        // VO 中不包含密码字段，这是正确的设计
        System.out.println("✅ 用户登录成功，用户名: " + loginUserVO.getUserName());

        // 检查 Session 中是否有登录态
        HttpSession session = request.getSession();
        Object userObj = session.getAttribute(UserConstant.USER_LOGIN_STATE);
        assertNotNull(userObj, "Session 中应该有登录用户信息");
        System.out.println("✅ Session 中已保存登录态");

        // 测试错误密码
        assertThrows(Exception.class, () -> {
            userService.userLogin(TEST_ACCOUNT, "wrongpassword", request);
        }, "错误密码应该抛出异常");
        System.out.println("✅ 错误密码正确抛出异常");

        // 测试用户不存在
        assertThrows(Exception.class, () -> {
            userService.userLogin("nonexistent", TEST_PASSWORD, request);
        }, "用户不存在应该抛出异常");
        System.out.println("✅ 用户不存在正确抛出异常");
        
        System.out.println();
    }

    /**
     * 测试4：获取登录用户
     */
    @Test
    @Order(4)
    @DisplayName("测试获取登录用户")
    void testGetLoginUser() {
        System.out.println("========== 测试4：获取登录用户 ==========");
        
        // 先登录
        MockHttpServletRequest request = new MockHttpServletRequest();
        userService.userLogin(TEST_ACCOUNT, TEST_PASSWORD, request);
        
        // 获取登录用户
        User loginUser = userService.getLoginUser(request);
        assertNotNull(loginUser, "获取登录用户失败");
        assertEquals(TEST_ACCOUNT, loginUser.getUserAccount(), "用户账号不匹配");
        System.out.println("✅ 获取登录用户成功: " + loginUser.getUserName());
        
        // 测试未登录情况
        MockHttpServletRequest emptyRequest = new MockHttpServletRequest();
        assertThrows(Exception.class, () -> {
            userService.getLoginUser(emptyRequest);
        }, "未登录应该抛出异常");
        System.out.println("✅ 未登录正确抛出异常");
        
        System.out.println();
    }

    /**
     * 测试5：获取用户 VO
     */
    @Test
    @Order(5)
    @DisplayName("测试获取用户VO")
    void testGetUserVO() {
        System.out.println("========== 测试5：获取用户VO ==========");
        
        User user = userService.getById(testUserId);
        assertNotNull(user, "用户不存在");
        
        UserVO userVO = userService.getUserVO(user);
        assertNotNull(userVO, "转换VO失败");
        // VO 中不包含密码字段，这是正确的设计
        assertEquals(user.getUserName(), userVO.getUserName(), "用户名不匹配");
        System.out.println("✅ 获取用户VO成功，已脱敏");
        
        // 测试 null 情况
        UserVO nullVO = userService.getUserVO(null);
        assertNull(nullVO, "null用户应该返回null VO");
        System.out.println("✅ null用户正确处理");
        
        System.out.println();
    }

    /**
     * 测试6：获取用户 VO 列表
     */
    @Test
    @Order(6)
    @DisplayName("测试获取用户VO列表")
    void testGetUserVOList() {
        System.out.println("========== 测试6：获取用户VO列表 ==========");
        
        List<User> userList = userService.list();
        List<UserVO> userVOList = userService.getUserVOList(userList);
        
        assertNotNull(userVOList, "VO列表为null");
        assertFalse(userVOList.isEmpty(), "VO列表为空");
        
        // 检查所有VO都不包含敏感信息（VO设计中本身就不包含密码字段）
        for (UserVO vo : userVOList) {
            assertNotNull(vo.getId(), "VO ID不能为null");
            assertNotNull(vo.getUserAccount(), "VO账号不能为null");
        }
        System.out.println("✅ 获取用户VO列表成功，共 " + userVOList.size() + " 个用户，已全部脱敏");
        
        // 测试空列表
        List<UserVO> emptyList = userService.getUserVOList(List.of());
        assertNotNull(emptyList, "空列表应该返回非null");
        assertTrue(emptyList.isEmpty(), "应该返回空列表");
        System.out.println("✅ 空列表正确处理");
        
        System.out.println();
    }

    /**
     * 测试7：查询条件包装器
     */
    @Test
    @Order(7)
    @DisplayName("测试查询条件包装器")
    void testGetQueryWrapper() {
        System.out.println("========== 测试7：查询条件包装器 ==========");
        
        UserQueryRequest queryRequest = new UserQueryRequest();
        queryRequest.setUserAccount("test");
        queryRequest.setUserName("测试");
        queryRequest.setUserRole("user");
        
        var queryWrapper = userService.getQueryWrapper(queryRequest);
        assertNotNull(queryWrapper, "查询包装器为null");
        System.out.println("✅ 查询条件包装器生成成功");
        
        // 测试 null 请求
        assertThrows(Exception.class, () -> {
            userService.getQueryWrapper(null);
        }, "null请求应该抛出异常");
        System.out.println("✅ null请求正确抛出异常");
        
        System.out.println();
    }

    /**
     * 测试8：分页查询用户
     */
    @Test
    @Order(8)
    @DisplayName("测试分页查询用户")
    void testListUserVOByPage() {
        System.out.println("========== 测试8：分页查询用户 ==========");
        
        UserQueryRequest queryRequest = new UserQueryRequest();
        queryRequest.setPageNum(1);
        queryRequest.setPageSize(10);
        
        Page<User> userPage = userService.page(Page.of(1, 10), 
                userService.getQueryWrapper(queryRequest));
        
        assertNotNull(userPage, "分页结果为null");
        assertFalse(userPage.getRecords().isEmpty(), "分页结果为空");
        System.out.println("✅ 分页查询成功，共 " + userPage.getTotalRow() + " 条记录");
        
        // 转换为VO
        List<UserVO> userVOList = userService.getUserVOList(userPage.getRecords());
        assertEquals(userPage.getRecords().size(), userVOList.size(), "VO数量不匹配");
        System.out.println("✅ 转换为VO成功，共 " + userVOList.size() + " 个用户");
        
        System.out.println();
    }

    /**
     * 测试9：更新用户
     */
    @Test
    @Order(9)
    @DisplayName("测试更新用户")
    void testUpdateUser() {
        System.out.println("========== 测试9：更新用户 ==========");
        
        User user = userService.getById(testUserId);
        assertNotNull(user, "用户不存在");
        
        // 更新用户昵称
        String newUserName = "测试用户-已更新";
        user.setUserName(newUserName);
        
        boolean updated = userService.updateById(user);
        assertTrue(updated, "更新失败");
        
        // 验证更新结果
        User updatedUser = userService.getById(testUserId);
        assertEquals(newUserName, updatedUser.getUserName(), "更新后的用户名不匹配");
        System.out.println("✅ 用户更新成功，新昵称: " + newUserName);
        
        System.out.println();
    }

    /**
     * 测试10：用户注销
     */
    @Test
    @Order(10)
    @DisplayName("测试用户注销")
    void testUserLogout() {
        System.out.println("========== 测试10：用户注销 ==========");
        
        // 先登录
        MockHttpServletRequest request = new MockHttpServletRequest();
        userService.userLogin(TEST_ACCOUNT, TEST_PASSWORD, request);
        
        // 验证已登录
        User loginUser = userService.getLoginUser(request);
        assertNotNull(loginUser, "应该已登录");
        System.out.println("✅ 用户已登录");
        
        // 注销
        boolean logoutResult = userService.userLogout(request);
        assertTrue(logoutResult, "注销失败");
        System.out.println("✅ 用户注销成功");
        
        // 验证已注销
        assertThrows(Exception.class, () -> {
            userService.getLoginUser(request);
        }, "注销后应该无法获取登录用户");
        System.out.println("✅ 注销后正确无法获取登录用户");
        
        // 测试未登录注销
        MockHttpServletRequest emptyRequest = new MockHttpServletRequest();
        assertThrows(Exception.class, () -> {
            userService.userLogout(emptyRequest);
        }, "未登录注销应该抛出异常");
        System.out.println("✅ 未登录注销正确抛出异常");
        
        System.out.println();
    }

    /**
     * 测试11：根据ID获取用户
     */
    @Test
    @Order(11)
    @DisplayName("测试根据ID获取用户")
    void testGetUserById() {
        System.out.println("========== 测试11：根据ID获取用户 ==========");
        
        User user = userService.getById(testUserId);
        assertNotNull(user, "用户不存在");
        assertEquals(TEST_ACCOUNT, user.getUserAccount(), "用户账号不匹配");
        System.out.println("✅ 根据ID获取用户成功: " + user.getUserName());
        
        // 测试不存在的ID
        User nullUser = userService.getById(999999L);
        assertNull(nullUser, "不存在的ID应该返回null");
        System.out.println("✅ 不存在的ID正确返回null");
        
        System.out.println();
    }

    /**
     * 测试12：管理员权限测试
     */
    @Test
    @Order(12)
    @DisplayName("测试管理员权限")
    void testAdminPermission() {
        System.out.println("========== 测试12：管理员权限测试 ==========");
        
        // 获取管理员用户
        User adminUser = userService.getById(adminUserId);
        assertNotNull(adminUser, "管理员用户不存在");
        assertEquals(UserRoleEnum.ADMIN.getValue(), adminUser.getUserRole(), "用户角色不是管理员");
        System.out.println("✅ 管理员用户存在，角色: " + adminUser.getUserRole());
        
        // 获取普通用户
        User normalUser = userService.getById(testUserId);
        assertNotNull(normalUser, "普通用户不存在");
        assertEquals(UserRoleEnum.USER.getValue(), normalUser.getUserRole(), "用户角色不是普通用户");
        System.out.println("✅ 普通用户存在，角色: " + normalUser.getUserRole());
        
        System.out.println();
    }

    /**
     * 清理测试数据
     */
    @Test
    @Order(13)
    @DisplayName("清理测试数据")
    void cleanupTestData() {
        System.out.println("========== 测试13：清理测试数据 ==========");
        
        // 删除测试用户
        if (testUserId != null) {
            boolean deleted = userService.removeById(testUserId);
            System.out.println("✅ 删除测试用户: " + (deleted ? "成功" : "失败"));
        }
        
        if (adminUserId != null) {
            boolean deleted = userService.removeById(adminUserId);
            System.out.println("✅ 删除管理员用户: " + (deleted ? "成功" : "失败"));
        }
        
        System.out.println("========== 所有测试完成 ==========");
    }
}
