package alien.learn.ademo.controller;

import alien.learn.ademo.entity.Vehicle;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpSession;
import alien.learn.ademo.entity.User;
import alien.learn.ademo.entity.PassageRecord;
import alien.learn.ademo.entity.Violation;
import alien.learn.ademo.entity.TollStation;
import alien.learn.ademo.mapper.UserMapper;
import alien.learn.ademo.mapper.VehicleMapper;
import alien.learn.ademo.mapper.PassageRecordMapper;
import alien.learn.ademo.mapper.ViolationMapper;
import alien.learn.ademo.mapper.TollStationMapper;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.Arrays;
import java.util.Map;
import java.util.List;
import java.math.BigDecimal;
import java.util.ArrayList;
import org.springframework.util.StringUtils;
import alien.learn.ademo.service.ViolationAppealService;
import org.springframework.transaction.annotation.Transactional;
import java.time.temporal.ChronoUnit;

@Controller
@RequestMapping("/admin")
public class AdminController {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private VehicleMapper vehicleMapper;
    
    @Autowired
    private PassageRecordMapper passageRecordMapper;
    
    @Autowired
    private ViolationMapper violationMapper;
    
    @Autowired
    private TollStationMapper tollStationMapper;
    
    @Autowired
    private ViolationAppealService appealService;
    
    @GetMapping("/index")
    public String index(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }
        
        try {
            LocalDateTime today = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
            
            // 基础统计数据
            long onlineUsers = userMapper.countOnlineUsers();
            long todayPassageCount = passageRecordMapper.selectCount(
                new QueryWrapper<PassageRecord>()
                    .ge("entry_time", today)
            );
            long todayViolationCount = violationMapper.selectCount(
                new QueryWrapper<Violation>()
                    .ge("violation_time", today)
            );
            BigDecimal todayIncome = passageRecordMapper.sumTodayIncome(today);
            
            // 告警信息
            List<Map<String, String>> alerts = Arrays.asList(
                Map.of(
                    "title", "收费站拥堵预警",
                    "message", "北京南站当前车辆排队数量超过阈值",
                    "time", "10分钟前"
                ),
                Map.of(
                    "title", "系统负载告警",
                    "message", "天津西站系统负载过高",
                    "time", "15分钟前"
                )
            );
            
            model.addAttribute("onlineUsers", onlineUsers);
            model.addAttribute("todayPassageCount", todayPassageCount);
            model.addAttribute("todayViolationCount", todayViolationCount);
            model.addAttribute("todayIncome", todayIncome != null ? todayIncome : BigDecimal.ZERO);
            model.addAttribute("alerts", alerts);
            
        } catch (Exception e) {
            // 如果发生错误，添加默认值
            model.addAttribute("onlineUsers", 0);
            model.addAttribute("todayPassageCount", 0);
            model.addAttribute("todayViolationCount", 0);
            model.addAttribute("todayIncome", "0.00");
            model.addAttribute("alerts", new ArrayList<>());
        }
        
        return "admin/index";
    }
    
    @GetMapping("/vehicle/query")
    @ResponseBody
    public Map<String, Object> queryVehicle(@RequestParam String licensePlate) {
        return Map.of(
            "checkpoints", Arrays.asList(
                Map.of("time", "2024-12-24 10:00", "location", "检查点A", "speed", "80 km/h"),
                Map.of("time", "2024-12-24 11:00", "location", "检查点B", "speed", "90 km/h")
            ),
            "routes", Arrays.asList(
                Map.of("start", "起点A", "end", "终点B", "fee", "50元", "distance", "100公里", "violation", "无")
            )
        );
    }
    
    @PostMapping("/passage/add")
    @ResponseBody
    public Map<String, Object> addPassageRecord(@RequestBody PassageRecord record) {
        try {
            // 验证车辆信息
            Vehicle vehicle = vehicleMapper.selectOne(
                new QueryWrapper<Vehicle>()
                    .eq("plate_number", record.getEntryPlateNumber())
            );
            
            if (vehicle == null) {
                return Map.of("success", false, "message", "车辆未注册");
            }
            
            // 设置车辆ID
            record.setVehicleId(vehicle.getId());
            
            // 保存通行记录
            passageRecordMapper.insert(record);
            
            return Map.of("success", true);
        } catch (Exception e) {
            return Map.of("success", false, "message", "添加失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/query")
    public String query(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }
        
        // 获取所有收费站信息
        List<TollStation> stations = tollStationMapper.selectList(null);
        model.addAttribute("stations", stations);
        
        return "admin/query";
    }
    
    @GetMapping("/query/vehicle")
    @ResponseBody
    public Map<String, Object> queryVehicle(
            @RequestParam String plateNumber,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        
        try {
            // 处理空日期，如果为空则传null
            startDate = (startDate == null || startDate.trim().isEmpty()) ? null : startDate + " 00:00:00";
            endDate = (endDate == null || endDate.trim().isEmpty()) ? null : endDate + " 23:59:59";
            
            List<Map<String, Object>> passages = passageRecordMapper.findVehiclePassages(
                plateNumber, startDate, endDate
            );
            return Map.of("success", true, "passages", passages);
        } catch (Exception e) {
            e.printStackTrace();
            return Map.of("success", false, "message", "查询失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/query/station")
    @ResponseBody
    public Map<String, Object> queryStation(
            @RequestParam Integer stationId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        
        try {
            // 如果日期为空，使用较大的日期范围
            if (startDate == null || startDate.trim().isEmpty()) {
                startDate = "2000-01-01 00:00:00";  // 使用一个较早的日期
            } else {
                startDate = startDate + " 00:00:00";
            }
            
            if (endDate == null || endDate.trim().isEmpty()) {
                endDate = "2099-12-31 23:59:59";  // 使用一个较晚的日期
            } else {
                endDate = endDate + " 23:59:59";
            }
            
            List<Map<String, Object>> passages = passageRecordMapper.findStationPassages(
                stationId, startDate, endDate
            );
            
            if (passages.isEmpty()) {
                return Map.of("success", true, 
                            "passages", passages, 
                            "message", "该时间段内没有查询到通行记录");
            }
            
            return Map.of("success", true, "passages", passages);
        } catch (Exception e) {
            e.printStackTrace();
            return Map.of("success", false, "message", "查询失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/entry")
    public String entry(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }
        
        // 获取所有收费站信息
        List<TollStation> stations = tollStationMapper.selectList(null);
        model.addAttribute("stations", stations);
        
        return "admin/entry";
    }
    
    @PostMapping("/passage/entry")
    @ResponseBody
    public Map<String, Object> recordEntry(@RequestBody PassageRecord record) {
        try {
            // 根据车牌号查询车辆ID
            Vehicle vehicle = vehicleMapper.selectOne(
                new QueryWrapper<Vehicle>()
                    .eq("plate_number", record.getEntryPlateNumber())
            );
            
            if (vehicle == null) {
                return Map.of("success", false, "message", "未找到该车辆信息，请先注册车辆");
            }
            
            // 设置必要字段
            record.setVehicleId(vehicle.getId());
            record.setEntryTime(LocalDateTime.now());
            record.setStatus("进行中");
            record.setCreatedAt(LocalDateTime.now());
            
            passageRecordMapper.insert(record);
            return Map.of("success", true);
        } catch (Exception e) {
            e.printStackTrace();  // 添加错误日志打印
            return Map.of("success", false, "message", "添加失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/passage/exit")
    @ResponseBody
    public Map<String, Object> recordExit(@RequestBody Map<String, Object> params) {
        try {
            String plateNumber = (String) params.get("plateNumber");
            Integer stationId = (Integer) params.get("stationId");
            
            // 查找对应的入站记录
            PassageRecord entryRecord = passageRecordMapper.selectOne(
                new QueryWrapper<PassageRecord>()
                    .eq("entry_plate_number", plateNumber)
                    .eq("status", "进行中")
                    .orderByDesc("entry_time")
                    .last("LIMIT 1")
            );
            
            if (entryRecord == null) {
                return Map.of("success", false, "message", "未找到对应的入站记录");
            }
            
            // 更新出站信息
            LocalDateTime exitTime = LocalDateTime.now();
            entryRecord.setExitStationId(stationId);
            entryRecord.setExitPlateNumber(plateNumber);
            entryRecord.setExitTime(exitTime);
            
            // 计算费用
            long hours = ChronoUnit.HOURS.between(entryRecord.getEntryTime(), exitTime);
            BigDecimal fee = new BigDecimal(hours * 5); // 假设每小时5元
            entryRecord.setFee(fee);
            entryRecord.setStatus("已完成");
            
            passageRecordMapper.updateById(entryRecord);
            
            return Map.of("success", true, "fee", fee);
        } catch (Exception e) {
            return Map.of("success", false, "message", "添加失败：" + e.getMessage());
        }
    }
    
    // 用户管理页面
    @GetMapping("/users")
    public String users(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }
        
        // 获取所有用户
        List<User> users = userMapper.selectList(null);
        model.addAttribute("users", users);
        
        return "admin/users";
    }
    
    // 搜索用户
    @GetMapping("/users/search")
    @ResponseBody
    public List<User> searchUsers(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status) {
        
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        if (StringUtils.hasText(username)) {
            queryWrapper.like("username", username);
        }
        if (StringUtils.hasText(role)) {
            queryWrapper.eq("role", role);
        }
        if (StringUtils.hasText(status)) {
            queryWrapper.eq("status", status);
        }
        
        return userMapper.selectList(queryWrapper);
    }
    
    // 获取单个用户信息
    @GetMapping("/users/{id}")
    @ResponseBody
    public User getUser(@PathVariable Integer id) {
        return userMapper.selectById(id);
    }
    
    // 添加用户
    @PostMapping("/users/add")
    @ResponseBody
    public Map<String, Object> addUser(@RequestBody User user) {
        try {
            // 检查用户名是否已存在
            User existingUser = userMapper.findByUsername(user.getUsername());
            if (existingUser != null) {
                return Map.of("success", false, "message", "用户名已存在");
            }
            
            user.setStatus("正常");
            user.setCreatedAt(LocalDateTime.now());
            userMapper.insert(user);
            
            return Map.of("success", true);
        } catch (Exception e) {
            return Map.of("success", false, "message", "添加失败：" + e.getMessage());
        }
    }
    
    // 更新用户信息
    @PostMapping("/users/update")
    @ResponseBody
    public Map<String, Object> updateUser(@RequestBody User user) {
        try {
            User existingUser = userMapper.selectById(user.getId());
            if (existingUser == null) {
                return Map.of("success", false, "message", "用户不存在");
            }
            
            // 如果密码为空，保持原密码不变
            if (!StringUtils.hasText(user.getPassword())) {
                user.setPassword(existingUser.getPassword());
            }
            
            userMapper.updateById(user);
            return Map.of("success", true);
        } catch (Exception e) {
            return Map.of("success", false, "message", "更新失败：" + e.getMessage());
        }
    }
    
    // 切换用户状态
    @PostMapping("/users/toggle-status")
    @ResponseBody
    public Map<String, Object> toggleUserStatus(@RequestBody Map<String, Object> params) {
        try {
            Integer userId = (Integer) params.get("userId");
            String status = (String) params.get("status");
            
            User user = new User();
            user.setId(userId);
            user.setStatus(status);
            
            userMapper.updateById(user);
            return Map.of("success", true);
        } catch (Exception e) {
            return Map.of("success", false, "message", "操作失败：" + e.getMessage());
        }
    }
    
    // 删除用户
    @PostMapping("/users/delete")
    @ResponseBody
    public Map<String, Object> deleteUser(@RequestBody Map<String, Object> params) {
        try {
            Integer userId = (Integer) params.get("userId");
            userMapper.deleteById(userId);
            return Map.of("success", true);
        } catch (Exception e) {
            return Map.of("success", false, "message", "删除失败：" + e.getMessage());
        }
    }
    
    // 车辆管理页面
    @GetMapping("/vehicles")
    public String vehicles(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }
        
        // 获取所有车辆和用户
        List<Map<String, Object>> vehicles = vehicleMapper.findAllWithUsername();
        List<User> users = userMapper.selectList(
            new QueryWrapper<User>()
                .eq("role", "USER")
                .eq("status", "正常")
        );
        
        model.addAttribute("vehicles", vehicles);
        model.addAttribute("users", users);
        
        return "admin/vehicles";
    }
    
    // 搜索车辆
    @GetMapping("/vehicles/search")
    @ResponseBody
    public List<Map<String, Object>> searchVehicles(
            @RequestParam(defaultValue = "") String plateNumber,
            @RequestParam(defaultValue = "") String type,
            @RequestParam(defaultValue = "") String status) {
        
        // 添加日志输出，方便调试
        System.out.println("搜索参数：plateNumber=" + plateNumber + ", type=" + type + ", status=" + status);
        
        List<Map<String, Object>> results = vehicleMapper.searchVehicles(plateNumber, type, status);
        
        // 添加日志输出，方便调试
        System.out.println("搜索结果数量：" + results.size());
        
        return results;
    }
    
    // 获取单个车辆信息
    @GetMapping("/vehicles/{id}")
    @ResponseBody
    public Vehicle getVehicle(@PathVariable Integer id) {
        return vehicleMapper.selectById(id);
    }
    
    // 添加车辆
    @PostMapping("/vehicles/add")
    @ResponseBody
    public Map<String, Object> addVehicle(@RequestBody Vehicle vehicle) {
        try {
            // 检查车牌号是否已存在
            Vehicle existingVehicle = vehicleMapper.selectOne(
                new QueryWrapper<Vehicle>()
                    .eq("plate_number", vehicle.getPlateNumber())
            );
            if (existingVehicle != null) {
                return Map.of("success", false, "message", "车牌号已存在");
            }
            
            vehicle.setStatus("正常");
            vehicle.setCreatedAt(LocalDateTime.now());
            vehicleMapper.insert(vehicle);
            
            return Map.of("success", true);
        } catch (Exception e) {
            return Map.of("success", false, "message", "添加失败：" + e.getMessage());
        }
    }
    
    // 更新车辆信息
    @PostMapping("/vehicles/update")
    @ResponseBody
    public Map<String, Object> updateVehicle(@RequestBody Vehicle vehicle) {
        try {
            // 检查车牌号是否被其他车辆使用
            Vehicle existingVehicle = vehicleMapper.selectOne(
                new QueryWrapper<Vehicle>()
                    .eq("plate_number", vehicle.getPlateNumber())
                    .ne("id", vehicle.getId())
            );
            if (existingVehicle != null) {
                return Map.of("success", false, "message", "车牌号已被其他车辆使用");
            }
            
            vehicleMapper.updateById(vehicle);
            return Map.of("success", true);
        } catch (Exception e) {
            return Map.of("success", false, "message", "更新失败：" + e.getMessage());
        }
    }
    
    // 切换车辆状态
    @PostMapping("/vehicles/toggle-status")
    @ResponseBody
    public Map<String, Object> toggleVehicleStatus(@RequestBody Map<String, Object> params) {
        try {
            Integer vehicleId = (Integer) params.get("vehicleId");
            String status = (String) params.get("status");
            
            Vehicle vehicle = new Vehicle();
            vehicle.setId(vehicleId);
            vehicle.setStatus(status);
            
            vehicleMapper.updateById(vehicle);
            return Map.of("success", true);
        } catch (Exception e) {
            return Map.of("success", false, "message", "操作失败：" + e.getMessage());
        }
    }
    
    // 删除车辆
    @PostMapping("/vehicles/delete")
    @ResponseBody
    public Map<String, Object> deleteVehicle(@RequestBody Map<String, Object> params) {
        try {
            Integer vehicleId = (Integer) params.get("vehicleId");
            vehicleMapper.deleteById(vehicleId);
            return Map.of("success", true);
        } catch (Exception e) {
            return Map.of("success", false, "message", "删除失败：" + e.getMessage());
        }
    }
    
    // 违法管理页面
    @GetMapping("/violations")
    public String violations(Model model) {
        try {
            // 获取所有违法记录
            List<Violation> violations = violationMapper.searchViolationsForAdmin(null, null, null);
            model.addAttribute("violations", violations);
            
            // 获取所有违法类型
            List<String> violationTypes = violationMapper.getAllViolationTypes();
            model.addAttribute("violationTypes", violationTypes);
            
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "获取违法记录失败");
        }
        
        return "admin/violations";
    }
    
    // 搜索违法记录
    @GetMapping("/violations/search")
    @ResponseBody
    public List<Violation> searchViolations(
            @RequestParam(required = false) String plateNumber,
            @RequestParam(required = false) String violationType,
            @RequestParam(required = false) String status) {
            
        return violationMapper.searchViolationsForAdmin(plateNumber, violationType, status);
    }
    
    // 获取单个违法记录
    @GetMapping("/violations/{id}")
    @ResponseBody
    public Violation getViolation(@PathVariable Integer id) {
        return violationMapper.selectById(id);
    }
    
    // 添加违法记录
    @PostMapping("/violations/add")
    @ResponseBody
    public Map<String, Object> addViolation(@RequestBody Violation violation) {
        try {
            // 根据车牌号查找车辆ID
            Vehicle vehicle = vehicleMapper.selectOne(
                new QueryWrapper<Vehicle>()
                    .eq("plate_number", violation.getPlateNumber())
            );
            
            if (vehicle == null) {
                return Map.of("success", false, "message", "车辆不存在");
            }
            
            violation.setVehicleId(vehicle.getId());
            violation.setStatus("未缴费");
            violationMapper.insert(violation);
            
            return Map.of("success", true);
        } catch (Exception e) {
            return Map.of("success", false, "message", "添加失败：" + e.getMessage());
        }
    }
    
    // 更新违法记录
    @PostMapping("/violations/update")
    @ResponseBody
    public Map<String, Object> updateViolation(@RequestBody Violation violation) {
        try {
            violationMapper.updateById(violation);
            return Map.of("success", true);
        } catch (Exception e) {
            return Map.of("success", false, "message", "更新失败：" + e.getMessage());
        }
    }
    
    // 删除违法记录
    @PostMapping("/violations/delete")
    @ResponseBody
    public Map<String, Object> deleteViolation(@RequestBody Map<String, Object> params) {
        try {
            Integer violationId = (Integer) params.get("violationId");
            violationMapper.deleteById(violationId);
            return Map.of("success", true);
        } catch (Exception e) {
            return Map.of("success", false, "message", "删除失败：" + e.getMessage());
        }
    }
    
    // 收费站管理页面
    @GetMapping("/stations")
    public String stations(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }
        
        try {
            // 使用 MyBatis-Plus 的方法获取所有收费站
            List<TollStation> stations = tollStationMapper.selectList(null);
            model.addAttribute("stations", stations);
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("stations", new ArrayList<>());
        }
        
        return "admin/stations";
    }
    
    // 搜索收费站
    @GetMapping("/stations/search")
    @ResponseBody
    public List<TollStation> searchStations(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String status) {
        
        try {
            // 处理空参数
            name = (name != null && !name.trim().isEmpty()) ? name.trim() : null;
            status = (status != null && !status.trim().isEmpty()) ? status.trim() : null;
            
            return tollStationMapper.searchStations(name, status);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    // 获取单个收费站
    @GetMapping("/stations/{id}")
    @ResponseBody
    public TollStation getStation(@PathVariable Integer id) {
        return tollStationMapper.selectById(id);
    }
    
    // 添加收费站
    @PostMapping("/stations/add")
    @ResponseBody
    public Map<String, Object> addStation(@RequestBody TollStation station) {
        try {
            // 检查是否已存在同名收费站
            TollStation existingStation = tollStationMapper.selectOne(
                new QueryWrapper<TollStation>()
                    .eq("name", station.getName())
            );
            
            if (existingStation != null) {
                return Map.of("success", false, "message", "收费站名称已存在");
            }
            
            tollStationMapper.insert(station);
            return Map.of("success", true);
        } catch (Exception e) {
            return Map.of("success", false, "message", "添加失败：" + e.getMessage());
        }
    }
    
    // 更新收费站
    @PostMapping("/stations/update")
    @ResponseBody
    public Map<String, Object> updateStation(@RequestBody TollStation station) {
        try {
            // 检查是否已存在同名收费站（排除自身）
            TollStation existingStation = tollStationMapper.selectOne(
                new QueryWrapper<TollStation>()
                    .eq("name", station.getName())
                    .ne("id", station.getId())
            );
            
            if (existingStation != null) {
                return Map.of("success", false, "message", "收费站名称已存在");
            }
            
            tollStationMapper.updateById(station);
            return Map.of("success", true);
        } catch (Exception e) {
            return Map.of("success", false, "message", "更新失败：" + e.getMessage());
        }
    }
    
    // 删除收费站
    @PostMapping("/stations/delete")
    @ResponseBody
    public Map<String, Object> deleteStation(@RequestBody Map<String, Object> params) {
        try {
            Integer stationId = (Integer) params.get("stationId");
            tollStationMapper.deleteById(stationId);
            return Map.of("success", true);
        } catch (Exception e) {
            return Map.of("success", false, "message", "删除失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/appeals")
    public String getAppeals(Model model) {
        List<Map<String, Object>> appeals = appealService.getPendingAppeals();
        model.addAttribute("appeals", appeals);
        model.addAttribute("active", "appeals");
        return "admin/appeals";
    }
    
    @GetMapping("/appeals/{id}")
    public String getAppealDetail(@PathVariable Integer id, Model model) {
        Map<String, Object> appeal = appealService.getAppealDetail(id);
        model.addAttribute("appeal", appeal);
        model.addAttribute("active", "appeals");
        return "admin/appeal-detail";
    }
    
    @PostMapping("/appeals/{id}/handle")
    @ResponseBody
    @Transactional
    public Map<String, Object> handleAppeal(
            @PathVariable Integer id,
            @RequestParam String status,
            @RequestParam String reply,
            HttpSession session) {
        try {
            User admin = (User) session.getAttribute("user");
            appealService.handleAppeal(id, status, reply, admin.getId());
            return Map.of("success", true);
        } catch (Exception e) {
            e.printStackTrace();
            return Map.of("success", false, "message", e.getMessage());
        }
    }
    
    // 获取待处理申诉数量（用于导航栏显示）
    @ModelAttribute("pendingAppealsCount")
    public long getPendingAppealsCount() {
        return appealService.getPendingAppeals().size();
    }
} 