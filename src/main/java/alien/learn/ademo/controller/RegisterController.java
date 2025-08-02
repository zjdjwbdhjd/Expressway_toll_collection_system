package alien.learn.ademo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import alien.learn.ademo.entity.User;
import alien.learn.ademo.mapper.UserMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import java.math.BigDecimal;
import java.util.Map;

@RestController
public class RegisterController {
    
    private static final String ADMIN_CODE = "123456"; // 管理员注册码
    
    @Autowired
    private UserMapper userMapper;
    
    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");
        String role = params.get("role");
        String adminCode = params.get("adminCode");
        
        // 验证用户名是否已存在
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        if (userMapper.selectOne(queryWrapper) != null) {
            return Map.of("success", false, "message", "用户名已存在");
        }
        
        // 验证管理员注册码
        if ("ADMIN".equals(role) && !ADMIN_CODE.equals(adminCode)) {
            return Map.of("success", false, "message", "管理员注册码错误");
        }
        
        // 创建新用户
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setRole(role);
        user.setBalance(BigDecimal.ZERO);
        user.setStatus("正常");
        
        userMapper.insert(user);
        
        return Map.of("success", true);
    }
} 