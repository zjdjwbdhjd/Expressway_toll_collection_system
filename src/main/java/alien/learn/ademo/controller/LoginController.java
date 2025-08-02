package alien.learn.ademo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import alien.learn.ademo.entity.User;
import alien.learn.ademo.mapper.UserMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import javax.servlet.http.HttpSession;

@Controller
public class LoginController {
    
    @Autowired
    private UserMapper userMapper;
    
    @GetMapping("/")
    public String root() {
        return "redirect:/login";
    }
    
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }
    
    @PostMapping("/login")
    public String login(String username, String password, HttpSession session) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username)
                   .eq("password", password);
        
        User user = userMapper.selectOne(queryWrapper);
        
        if (user != null) {
            session.setAttribute("user", user);
            
            if ("ADMIN".equals(user.getRole())) {
                return "redirect:/admin/index";
            } else {
                return "redirect:/user/index";
            }
        }
        
        return "redirect:/login?error";
    }
    
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
} 