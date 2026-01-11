package com.books.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.books.entity.User;

import java.util.List;
import java.util.Map;

public interface UserService extends IService<User> {
    
    /**
     * 用户注册
     */
    boolean register(User user);
    
    /**
     * 用户登录
     */
    String login(String username, String password);
    
    /**
     * 根据用户名查找用户
     */
    User findByUsername(String username);
    
    /**
     * 分页查询用户
     */
    Page<User> getUserPage(Page<User> page, String keyword);
    
    /**
     * 更新用户状态
     */
    boolean updateUserStatus(Long userId, Integer status);

    boolean deleteUser(Long userId);
    
    /**
     * 检查用户名是否存在
     */
    boolean existsByUsername(String username);
    
    /**
     * 检查邮箱是否存在
     */
    boolean existsByEmail(String email);
    
    /**
     * 获取家长的子账户列表
     */
    List<User> getChildren(Long parentId);
    
    /**
     * 添加子账户
     */
    String addChild(User child) throws Exception;
    
    /**
     * 更新子账户信息
     */
    boolean updateChild(User child);
    
    /**
     * 删除子账户
     */
    boolean deleteChild(Long childId);
    
    /**
     * 更新子账户状态
     */
    boolean updateChildStatus(Long childId, Integer status);
    
    /**
     * 获取子账户统计信息
     */
    Map<String, Object> getChildStats(Long childId);
    
    /**
     * 设置子账户阅读时长限制
     */
    boolean setReadingTimeLimit(Long childId, Integer dailyLimit);
    
    /**
     * 获取子账户阅读报告
     */
    Map<String, Object> getChildReadingReport(Long childId, String startDate, String endDate);
}
