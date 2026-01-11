package com.books.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.books.entity.Comment;
import com.books.entity.Order;
import com.books.entity.User;
import com.books.entity.UserBehavior;
import com.books.mapper.UserMapper;
import com.books.service.UserService;
import com.books.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private com.books.mapper.UserBehaviorMapper userBehaviorMapper;
    
    @Autowired
    private com.books.mapper.CommentMapper commentMapper;
    
    @Autowired
    private com.books.mapper.OrderMapper orderMapper;
    
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public boolean register(User user) {
        // 检查用户名是否已存在
        if (existsByUsername(user.getUsername())) {
            return false;
        }
        
        // 检查邮箱是否已存在
        if (StringUtils.hasText(user.getEmail()) && existsByEmail(user.getEmail())) {
            return false;
        }
        
        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        
        // 设置默认值
        if (user.getStatus() == null) {
            user.setStatus(1); // 默认启用
        }
        if (!StringUtils.hasText(user.getRole())) {
            user.setRole("CHILD"); // 默认角色
        }
        
        return save(user);
    }

    @Override
    public String login(String username, String password) {
        User user = findByUsername(username);
        if (user == null) {
            return null;
        }
        System.out.print("---------------------");
        System.out.print(user);
         System.out.print(user.getPassword());
          System.out.print("---------------------");
        if (!passwordEncoder.matches(password, user.getPassword())) {
            return null;
        }
        
        if (user.getStatus() != 1) {
            return "A";
        }
        
        return jwtUtil.generateToken(user.getUsername(), user.getId(), user.getRole());
    }

    @Override
    public User findByUsername(String username) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("username", username);
        return getOne(wrapper);
    }

    @Override
    public Page<User> getUserPage(Page<User> page, String keyword) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like("username", keyword)
                    .or().like("email", keyword)
                    .or().like("phone", keyword));
        }
        wrapper.orderByDesc("created_at");
        return page(page, wrapper);
    }

    @Override
    public boolean updateUserStatus(Long userId, Integer status) {
        User user = new User();
        user.setId(userId);
        user.setStatus(status);
        return updateById(user);
    }

    @Override
    public boolean deleteUser(Long userId) {
        try {
            User user = getById(userId);
            if (user == null) {
                return false;
            }
            return removeById(userId);
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public boolean existsByUsername(String username) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("username", username);
        return count(wrapper) > 0;
    }
    @Override
    public boolean existsByEmail(String email) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("email", email);
        return count(wrapper) > 0;
    }

    @Override
    public List<User> getChildren(Long parentId) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("parent_id", parentId);
        wrapper.eq("role", "CHILD");
        wrapper.orderByDesc("created_at");
        List<User> children = list(wrapper);
        // 清除密码信息
        children.forEach(child -> child.setPassword(null));
        return children;
    }

    @Override
    public String addChild(User child) throws Exception {
        // 验证家长账户
        if (child.getParentId() == null) {
            throw new Exception("家长ID不能为空");
        }
        
        User parent = getById(child.getParentId());
        if (parent == null || !"PARENT".equals(parent.getRole())) {
            throw new Exception("家长账户不存在或权限不足");
        }
        
        // 设置子账户信息
        child.setRole("CHILD");
        child.setStatus(1);
        child.setCreatedAt(LocalDateTime.now());
        child.setUpdatedAt(LocalDateTime.now());
        
        // 生成随机密码
        String password = generateRandomPassword();
        child.setPassword("$2a$10$Wo2pFO8oWOzUayKYHiT9M..R9p8aeyleFvqEohEvulCKkGA1YtaUa");
        boolean success = save(child);
        if (!success) {
            throw new Exception("子账户创建失败");
        }
        
        return password;
    }

    @Override
    public boolean updateChild(User child) {
        // 验证是否为子账户
        User existingChild = getById(child.getId());
        if (existingChild == null || !"CHILD".equals(existingChild.getRole())) {
            return false;
        }
        
        child.setUpdatedAt(LocalDateTime.now());
        // 不允许修改角色和父账户ID
        child.setRole(null);
        child.setParentId(null);
        
        return updateById(child);
    }

    @Override
    public boolean deleteChild(Long childId) {
        User child = getById(childId);
        if (child == null || !"CHILD".equals(child.getRole())) {
            return false;
        }
        
        return removeById(childId);
    }

    @Override
    public boolean updateChildStatus(Long childId, Integer status) {
        User child = getById(childId);
        if (child == null || !"CHILD".equals(child.getRole())) {
            return false;
        }
        
        child.setStatus(status);
        child.setUpdatedAt(LocalDateTime.now());
        return updateById(child);
    }

    @Override
    public Map<String, Object> getChildStats(Long childId) {
        Map<String, Object> stats = new HashMap<>();
        
        User child = getById(childId);
        if (child == null || !"CHILD".equals(child.getRole())) {
            return stats;
        }
        
        // 获取子账户的基本信息
        stats.put("username", child.getUsername());
        stats.put("ageRange", child.getAgeRange());
        stats.put("status", child.getStatus());
        stats.put("createdAt", child.getCreatedAt());
        
        // 查询收藏图书数量
        QueryWrapper<UserBehavior> collectWrapper = new QueryWrapper<>();
        collectWrapper.eq("user_id", childId)
                     .eq("behavior_type", "COLLECT");
        Long collectCount = userBehaviorMapper.selectCount(collectWrapper);
        stats.put("favoriteCount", collectCount != null ? collectCount.intValue() : 0);
        
        // 查询评论数量
        QueryWrapper<Comment> commentWrapper = new QueryWrapper<>();
        commentWrapper.eq("user_id", childId);
        Long commentCount = commentMapper.selectCount(commentWrapper);
        stats.put("commentCount", commentCount != null ? commentCount.intValue() : 0);
        
        // 查询订单数量
        QueryWrapper<Order> orderWrapper = new QueryWrapper<>();
        orderWrapper.eq("user_id", childId);
        Long orderCount = orderMapper.selectCount(orderWrapper);
        stats.put("orderCount", orderCount != null ? orderCount.intValue() : 0);
        
        return stats;
    }

    @Override
    public boolean setReadingTimeLimit(Long childId, Integer dailyLimit) {
        // 这里可以实现阅读时长限制功能
        // 可能需要在用户表中添加相关字段，或者创建新的配置表
        return true;
    }

    @Override
    public Map<String, Object> getChildReadingReport(Long childId, String startDate, String endDate) {
        Map<String, Object> report = new HashMap<>();
        
        User child = getById(childId);
        if (child == null || !"CHILD".equals(child.getRole())) {
            return report;
        }
        
        // 这里可以实现阅读报告功能
        // 包括：
        // - 阅读时长统计
        // - 阅读图书数量
        // - 阅读偏好分析
        // - 阅读进度等
        
        return report;
    }

    /**
     * 生成随机密码
     */
    private String generateRandomPassword() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder password = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            int index = (int) (Math.random() * chars.length());
            password.append(chars.charAt(index));
        }
        return password.toString();
    }
}
