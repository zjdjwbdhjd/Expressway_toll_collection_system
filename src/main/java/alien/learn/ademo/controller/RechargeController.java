package alien.learn.ademo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import alien.learn.ademo.entity.User;
import alien.learn.ademo.mapper.UserMapper;
import javax.servlet.http.HttpSession;
import java.math.BigDecimal;

@Controller
@RequestMapping("/user/recharge")
public class RechargeController {
    
    @Autowired
    private UserMapper userMapper;
    
    @GetMapping("")
    public String recharge(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        return "user/recharge";
    }
    
    @PostMapping("/submit")
    public String submitRecharge(
            @RequestParam BigDecimal amount,
            @RequestParam String payMethod,
            HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        
        // 添加状态检查
        if ("冻结".equals(user.getStatus())) {
            return "redirect:/user/index?error=account_frozen";
        }
        
        // 更新用户余额
        user.setBalance(user.getBalance().add(amount));
        userMapper.updateById(user);
        
        // 更新session中的用户信息
        session.setAttribute("user", user);
        
        return "redirect:/user/index?rechargeSuccess=true";
    }
} 