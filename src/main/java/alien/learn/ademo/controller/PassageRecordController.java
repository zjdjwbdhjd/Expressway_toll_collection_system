package alien.learn.ademo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import alien.learn.ademo.entity.User;
import alien.learn.ademo.entity.Vehicle;
import alien.learn.ademo.entity.PassageRecord;
import alien.learn.ademo.mapper.PassageRecordMapper;
import alien.learn.ademo.mapper.VehicleMapper;
import alien.learn.ademo.mapper.UserMapper;
import alien.learn.ademo.vo.PassageRecordVO;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import javax.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;
import java.math.BigDecimal;
import org.springframework.transaction.annotation.Transactional;

@Controller
@RequestMapping("/user/records")
public class PassageRecordController {
    
    @Autowired
    private PassageRecordMapper passageRecordMapper;
    
    @Autowired
    private VehicleMapper vehicleMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @GetMapping("")
    public String records(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        
        // 获取用户的所有车辆
        List<Vehicle> vehicles = vehicleMapper.selectList(
            new QueryWrapper<Vehicle>().eq("user_id", user.getId())
        );
        model.addAttribute("vehicles", vehicles);
        
        // 获取用户的所有通行记录
        List<PassageRecordVO> records = passageRecordMapper.findUserRecords(user.getId());
        model.addAttribute("records", records);
        
        return "user/records";
    }
    
    @GetMapping("/vehicle/{vehicleId}")
    @ResponseBody
    public List<PassageRecordVO> getVehicleRecords(@PathVariable Integer vehicleId) {
        return passageRecordMapper.findVehicleRecords(vehicleId);
    }
    
    @PostMapping("/pay/{id}")
    @ResponseBody
    public Map<String, Object> payFee(@PathVariable Integer id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return Map.of("success", false, "message", "请先登录");
        }
        
        try {
            // 获取通行记录
            PassageRecord record = passageRecordMapper.selectById(id);
            if (record == null) {
                return Map.of("success", false, "message", "记录不存在");
            }
            
            // 检查状态
            if (!"未支付".equals(record.getStatus())) {
                return Map.of("success", false, "message", "该记录无需缴费");
            }
            
            // 检查余额
            if (user.getBalance().compareTo(record.getFee()) < 0) {
                return Map.of("success", false, "message", "余额不足，请先充值");
            }
            
            // 扣除余额
            user.setBalance(user.getBalance().subtract(record.getFee()));
            userMapper.updateById(user);
            
            // 更新记录状态
            record.setStatus("已支付");
            passageRecordMapper.updateById(record);
            
            // 更新session中的用户信息
            session.setAttribute("user", user);
            
            return Map.of("success", true);
        } catch (Exception e) {
            e.printStackTrace();
            return Map.of("success", false, "message", "缴费失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/refund")
    @ResponseBody
    @Transactional
    public Map<String, Object> refundFee(@RequestBody Map<String, Object> params, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return Map.of("success", false, "message", "请先登录");
        }
        
        try {
            Integer recordId = Integer.valueOf(params.get("recordId").toString());
            BigDecimal refundAmount = new BigDecimal(params.get("refundAmount").toString());
            
            // 获取通行记录
            PassageRecord record = passageRecordMapper.selectById(recordId);
            if (record == null) {
                return Map.of("success", false, "message", "记录不存在");
            }
            
            // 检查状态
            if (!"已支付".equals(record.getStatus())) {
                return Map.of("success", false, "message", "该记录不可退款");
            }
            
            // 检查退款金额
            if (refundAmount.compareTo(record.getFee()) > 0) {
                return Map.of("success", false, "message", "退款金额不能超过实际支付金额");
            }
            
            // 更新用户余额
            user.setBalance(user.getBalance().add(refundAmount));
            userMapper.updateById(user);
            
            // 更新通行记录状态
            record.setStatus("已退款");
            passageRecordMapper.updateById(record);
            
            // 更新session中的用户信息
            session.setAttribute("user", user);
            
            return Map.of("success", true);
        } catch (Exception e) {
            e.printStackTrace();
            return Map.of("success", false, "message", "退款失败：" + e.getMessage());
        }
    }
} 