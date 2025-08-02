package alien.learn.ademo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import alien.learn.ademo.entity.Vehicle;
import alien.learn.ademo.entity.User;
import alien.learn.ademo.entity.PassageRecord;
import alien.learn.ademo.entity.Violation;
import alien.learn.ademo.entity.ViolationAppeal;
import alien.learn.ademo.mapper.VehicleMapper;
import alien.learn.ademo.mapper.PassageRecordMapper;
import alien.learn.ademo.mapper.ViolationMapper;
import alien.learn.ademo.mapper.ViolationAppealMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import javax.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.stream.Collectors;
import java.time.LocalDateTime;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/user/vehicles")
public class VehicleController {
    
    @Autowired
    private VehicleMapper vehicleMapper;
    
    @Autowired
    private PassageRecordMapper passageRecordMapper;
    
    @Autowired
    private ViolationMapper violationMapper;
    
    @Autowired
    private ViolationAppealMapper violationAppealMapper;
    
    @GetMapping("")
    public String vehicles(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        
        try {
            // 查询用户的车辆
            List<Vehicle> vehicles = vehicleMapper.selectList(
                new QueryWrapper<Vehicle>()
                    .eq("user_id", user.getId())
            );
            
            // 直接使用 Vehicle 对象，不需要转换
            model.addAttribute("vehicles", vehicles);
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("vehicles", new ArrayList<>());
        }
        
        return "user/vehicles";
    }
    
    @PostMapping("/add")
    public String addVehicle(@ModelAttribute Vehicle vehicle, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        
        try {
            // 先检查车牌号是否已存在
            Vehicle existingVehicle = vehicleMapper.selectOne(
                new QueryWrapper<Vehicle>()
                    .eq("plate_number", vehicle.getPlateNumber())
            );
            
            if (existingVehicle != null) {
                // 使用 Flash Attributes 传递错误信息
                redirectAttributes.addFlashAttribute("error", "该车牌号已被注册");
                return "redirect:/user/vehicles";
            }
            
            vehicle.setUserId(user.getId());
            vehicle.setStatus("正常");
            vehicle.setCreatedAt(LocalDateTime.now());
            
            // 从表单获取的 type 字段直接使用
            vehicleMapper.insert(vehicle);
            
            // 添加成功消息
            redirectAttributes.addFlashAttribute("success", "车辆添加成功");
            return "redirect:/user/vehicles";
            
        } catch (Exception e) {
            // 使用 Flash Attributes 传递错误信息
            redirectAttributes.addFlashAttribute("error", "添加失败，请稍后重试");
            return "redirect:/user/vehicles";
        }
    }

    @PostMapping("/delete/{id}")
    @ResponseBody
    @Transactional
    public Map<String, Object> deleteVehicle(@PathVariable Integer id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return Map.of("success", false, "message", "请先登录");
        }
        
        // 验证车辆属于当前用户
        Vehicle vehicle = vehicleMapper.selectById(id);
        if (vehicle == null || !vehicle.getUserId().equals(user.getId())) {
            return Map.of("success", false, "message", "无权操作此车辆");
        }
        
        try {
            // 1. 先删除违法记录相关的申诉记录
            List<Violation> violations = violationMapper.selectList(
                new QueryWrapper<Violation>().eq("vehicle_id", id)
            );
            for (Violation violation : violations) {
                // 删除每个违法记录关联的申诉记录
                violationAppealMapper.delete(
                    new QueryWrapper<ViolationAppeal>().eq("violation_id", violation.getId())
                );
            }
            
            // 2. 删除违法记录
            violationMapper.delete(
                new QueryWrapper<Violation>().eq("vehicle_id", id)
            );
            
            // 3. 删除通行记录
            passageRecordMapper.delete(
                new QueryWrapper<PassageRecord>().eq("vehicle_id", id)
            );
            
            // 4. 最后删除车辆
            vehicleMapper.deleteById(id);
            
            return Map.of("success", true);
        } catch (Exception e) {
            e.printStackTrace();
            return Map.of("success", false, "message", "删除失败：" + e.getMessage());
        }
    }

    @PostMapping("/update/{id}")
    @ResponseBody
    public Map<String, Object> updateVehicle(@PathVariable Integer id, 
                                           @RequestParam String plateNumber,
                                           @RequestParam String type,
                                           HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return Map.of("success", false, "message", "请先登录");
        }
        
        Vehicle vehicle = vehicleMapper.selectById(id);
        if (vehicle == null || !vehicle.getUserId().equals(user.getId())) {
            return Map.of("success", false, "message", "无权操作此车辆");
        }
        
        vehicle.setPlateNumber(plateNumber);
        vehicle.setType(type);
        vehicleMapper.updateById(vehicle);
        
        return Map.of("success", true);
    }
} 