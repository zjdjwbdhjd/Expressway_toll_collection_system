package alien.learn.ademo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpSession;
import alien.learn.ademo.entity.User;
import alien.learn.ademo.mapper.UserMapper;
import alien.learn.ademo.common.Result;
import java.math.BigDecimal;
import java.util.Map;

@Controller
@RequestMapping("/user")
public class UserController {
    
    @Autowired
    private UserMapper userMapper;
    
    @GetMapping("/index")
    public String index(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        return "user/index";
    }

    @PostMapping("/withdraw")
    @ResponseBody
    public Result withdraw(@RequestBody Map<String, Object> params, HttpSession session) {
        User user = (User) session.getAttribute("user");
        BigDecimal amount = new BigDecimal(params.get("amount").toString());
        
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return Result.error("退款金额必须大于0");
        }
        
        if (userMapper.withdraw(user.getId(), amount) > 0) {
            // 更新 session 中的用户余额
            user.setBalance(user.getBalance().subtract(amount));
            session.setAttribute("user", user);
            return Result.success();
        }
        return Result.error("退款失败，余额不足");
    }
} 