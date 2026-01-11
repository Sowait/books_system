package com.books.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.books.common.PageResult;
import com.books.common.Result;
import com.books.entity.User;
import com.books.service.UserService;
import com.books.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/user")
@CrossOrigin
public class UserController {

    @Autowired
    private UserService userService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    private Long getUserIdFromToken(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            return jwtUtil.getUserIdFromToken(token);
        }
        return null;
    }

    private String getRoleFromToken(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            return jwtUtil.getRoleFromToken(token);
        }
        return null;
    }

    @PostMapping("/register")
    public Result<String> register(@Valid @RequestBody User user) {
        boolean success = userService.register(user);
        if (success) {
            return Result.success("注册成功");
        } else {
            return Result.error("注册失败，用户名或邮箱已存在");
        }
    }

    @PostMapping("/login")
    public Result<String> login(@RequestBody User loginUser) {
        String token = userService.login(loginUser.getUsername(), loginUser.getPassword());
        if (token != null) {
            if(token.equals("A")){
                return Result.error("账号已被禁用,请联系管理员或监护人");
            }
            return Result.success("登录成功", token);
        } else {
            return Result.error("用户名或密码错误");
        }
    }

    @GetMapping("/info")
    public Result<User> getUserInfo(HttpServletRequest request) {
        Long userId = getUserIdFromToken(request);
        if (userId == null) {
            return Result.error("未登录或token无效");
        }
        User user = userService.getById(userId);
        if (user != null) {
            // 清除密码信息
            user.setPassword(null);
            return Result.success(user);
        } else {
            return Result.error("用户不存在");
        }
    }

    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user != null) {
            // 清除密码信息
            user.setPassword(null);
            return Result.success(user);
        } else {
            return Result.error("用户不存在");
        }
    }

    @DeleteMapping("/{id}")
    public Result<String> deleteUser(@PathVariable Long id, HttpServletRequest request) {
        String role = getRoleFromToken(request);
        if (role == null) {
            return Result.error(401, "未登录或token无效");
        }
        if (!"ADMIN".equals(role)) {
            return Result.error(403, "权限不足");
        }
        boolean success = userService.deleteUser(id);
        if (success) {
            return Result.success("用户删除成功", null);
        }
        return Result.error("用户删除失败");
    }

    @PutMapping("/update")
    public Result<String> updateUser(@RequestBody User user) {
        boolean success = userService.updateById(user);
        if (success) {
            return Result.success("更新成功");
        } else {
            return Result.error("更新失败");
        }
    }

    @GetMapping("/page")
    public Result<PageResult<User>> getUserPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String keyword) {
        
        Page<User> page = new Page<>(current, size);
        Page<User> userPage = userService.getUserPage(page, keyword);
        
        // 清除密码信息
        userPage.getRecords().forEach(user -> user.setPassword(null));
        
        PageResult<User> pageResult = PageResult.of(
            userPage.getTotal(), 
            userPage.getRecords(), 
            userPage.getCurrent(), 
            userPage.getSize()
        );
        
        return Result.success(pageResult);
    }

    @PutMapping("/status")
    public Result<String> updateUserStatus(
            @RequestParam Long userId,
            @RequestParam Integer status) {
        boolean success = userService.updateUserStatus(userId, status);
        if (success) {
            return Result.success("状态更新成功");
        } else {
            return Result.error("状态更新失败");
        }
    }

    @GetMapping("/check-username")
    public Result<Boolean> checkUsername(@RequestParam String username) {
        boolean exists = userService.existsByUsername(username);
        return Result.success(!exists); // 返回是否可用
    }

    @GetMapping("/check-email")
    public Result<Boolean> checkEmail(@RequestParam String email) {
        boolean exists = userService.existsByEmail(email);
        return Result.success(!exists); // 返回是否可用
    }

    @GetMapping("/children")
    public Result<List<User>> getChildren(@RequestParam Long parentId) {
        List<User> children = userService.getChildren(parentId);
        return Result.success(children);
    }

    @PostMapping("/child")
    public Result<String> addChild(@RequestBody User child) {
        try {
            String password = userService.addChild(child);
            return Result.success("子账户创建成功", password);
        } catch (Exception e) {
            return Result.error("创建子账户失败：" + e.getMessage());
        }
    }

    @PutMapping("/child/{id}")
    public Result<String> updateChild(@PathVariable Long id, @RequestBody User child) {
        child.setId(id);
        boolean success = userService.updateChild(child);
        if (success) {
            return Result.success("子账户更新成功");
        } else {
            return Result.error("子账户更新失败");
        }
    }

    @DeleteMapping("/child/{id}")
    public Result<String> deleteChild(@PathVariable Long id) {
        boolean success = userService.deleteChild(id);
        if (success) {
            return Result.success("子账户删除成功");
        } else {
            return Result.error("子账户删除失败");
        }
    }

    @PutMapping("/child/{id}/status")
    public Result<String> updateChildStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean success = userService.updateChildStatus(id, status);
        if (success) {
            return Result.success("状态更新成功");
        } else {
            return Result.error("状态更新失败");
        }
    }

    @GetMapping("/child/{id}/stats")
    public Result<Map<String, Object>> getChildStats(@PathVariable Long id) {
        Map<String, Object> stats = userService.getChildStats(id);
        return Result.success(stats);
    }

    @PostMapping("/child/{id}/reading-time")
    public Result<String> setReadingTimeLimit(@PathVariable Long id, @RequestParam Integer dailyLimit) {
        boolean success = userService.setReadingTimeLimit(id, dailyLimit);
        if (success) {
            return Result.success("阅读时长限制设置成功");
        } else {
            return Result.error("设置失败");
        }
    }

    @GetMapping("/child/{id}/reading-report")
    public Result<Map<String, Object>> getChildReadingReport(@PathVariable Long id, @RequestParam String startDate, @RequestParam String endDate) {
        Map<String, Object> report = userService.getChildReadingReport(id, startDate, endDate);
        return Result.success(report);
    }
}
