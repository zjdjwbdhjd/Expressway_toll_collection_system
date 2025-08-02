package alien.learn.ademo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import alien.learn.ademo.entity.User;
import alien.learn.ademo.entity.Violation;
import alien.learn.ademo.entity.ViolationAppeal;
import alien.learn.ademo.service.ViolationService;
import alien.learn.ademo.service.ViolationAppealService;
import alien.learn.ademo.vo.ViolationVO;
import javax.servlet.http.HttpSession;
import javax.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.math.BigDecimal;
import java.util.*;
import java.io.IOException;
import java.util.stream.Collectors;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.ss.usermodel.Row;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.util.StringUtils;
import alien.learn.ademo.service.UserService;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.annotation.Transactional;

@Controller
@RequestMapping("/user/violations")
public class ViolationController {
    
    @Autowired
    private ViolationService violationService;
    
    @Autowired
    private ViolationAppealService appealService;
    
    @Autowired
    private UserService userService;
    
    @GetMapping({"", "/"})
    public String violations(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        
        try {
            // 获取用户的所有违法记录
            List<Violation> violations = violationService.findUserViolations(user.getId());
            model.addAttribute("violations", violations);
            
            // 获取所有违法类型（用于筛选）
            List<String> violationTypes = violationService.getAllViolationTypes();
            model.addAttribute("violationTypes", violationTypes);
            
            // 获取每个违法记录的申诉状态
            Map<Integer, ViolationAppeal> appealMap = new HashMap<>();
            for (Violation violation : violations) {
                ViolationAppeal appeal = appealService.selectOne(
                    new QueryWrapper<ViolationAppeal>()
                        .eq("violation_id", violation.getId())
                );
                if (appeal != null) {
                    appealMap.put(violation.getId(), appeal);
                }
            }
            model.addAttribute("appealMap", appealMap);
            
            return "user/violations";
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "获取违法记录失败");
            return "error";
        }
    }
    
    @PostMapping("/pay")
    @ResponseBody
    @Transactional
    public Map<String, Object> payViolation(@RequestParam Integer id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return Map.of("success", false, "message", "请先登录");
        }
        
        try {
            // 获取违法记录
            Violation violation = violationService.selectById(id);
            if (violation == null) {
                return Map.of("success", false, "message", "记录不存在");
            }
            
            // 检查状态
            if (!"未处理".equals(violation.getStatus())) {
                return Map.of("success", false, "message", "该记录不可缴费");
            }
            
            // 检查用户余额
            if (user.getBalance().compareTo(violation.getFine()) < 0) {
                return Map.of("success", false, "message", "余额不足");
            }
            
            // 扣除用户余额
            user.setBalance(user.getBalance().subtract(violation.getFine()));
            userService.updateById(user);
            
            // 更新违法记录状态
            violation.setStatus("已缴费");
            violationService.updateById(violation);
            
            // 更新session中的用户信息
            session.setAttribute("user", user);
            
            return Map.of("success", true);
        } catch (Exception e) {
            e.printStackTrace();
            return Map.of("success", false, "message", e.getMessage());
        }
    }
    
    @PostMapping("/appeal")
    @ResponseBody
    @Transactional
    public Map<String, Object> submitAppeal(
            @RequestParam Integer violationId,
            @RequestParam String appealReason,
            @RequestParam(required = false) MultipartFile[] files,
            HttpSession session) {
        
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return Map.of("success", false, "message", "请先登录");
        }
        
        try {
            Violation violation = violationService.selectById(violationId);
            if (violation == null) {
                return Map.of("success", false, "message", "违法记录不存在");
            }
            
            if (!"未处理".equals(violation.getStatus())) {
                return Map.of("success", false, "message", "该记录不可申诉");
            }
            
            // 创建申诉记录
            ViolationAppeal appeal = new ViolationAppeal();
            appeal.setViolationId(violationId);
            appeal.setUserId(user.getId());
            appeal.setAppealReason(appealReason);
            appeal.setStatus("待处理");
            appeal.setCreatedAt(LocalDateTime.now());
            
            // 处理上传的文件
            List<String> fileUrls = new ArrayList<>();
            if (files != null && files.length > 0) {
                for (MultipartFile file : files) {
                    // 这里应该实现文件上传逻辑，返回文件URL
                    String fileUrl = uploadFile(file);
                    fileUrls.add(fileUrl);
                }
            }
            appeal.setEvidenceUrls(fileUrls.isEmpty() ? null : String.join(",", fileUrls));
            
            // 提交申诉
            appealService.submitAppeal(appeal);
            
            return Map.of("success", true);
        } catch (Exception e) {
            e.printStackTrace();
            return Map.of("success", false, "message", e.getMessage());
        }
    }
    
    // 文件上传处理方法
    private String uploadFile(MultipartFile file) {
        // 这里简单返回文件名，实际项目中应该实现真正的文件上传逻辑
        return file.getOriginalFilename();
    }
    
    @GetMapping("/appeals")
    public String getMyAppeals(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        
        List<Map<String, Object>> appeals = appealService.getUserAppeals(user.getId());
        model.addAttribute("appeals", appeals);
        return "user/appeals";
    }

    // 导出功能
    @GetMapping("/export")
    public void exportViolations(HttpSession session, HttpServletResponse response) throws IOException {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return;
        }

        List<Violation> violations = violationService.findUserViolations(user.getId());
        
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=violations.xlsx");
        
        XSSFWorkbook workbook = new XSSFWorkbook();
        XSSFSheet sheet = workbook.createSheet("违法记录");
        
        // 创建标题行
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("车牌号");
        headerRow.createCell(1).setCellValue("违法类型");
        headerRow.createCell(2).setCellValue("违法描述");
        headerRow.createCell(3).setCellValue("罚款金额");
        headerRow.createCell(4).setCellValue("违法地点");
        headerRow.createCell(5).setCellValue("违法时间");
        headerRow.createCell(6).setCellValue("状态");
        
        // 填充数据
        int rowNum = 1;
        for (Violation violation : violations) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(violation.getPlateNumber());
            row.createCell(1).setCellValue(violation.getViolationType());
            row.createCell(2).setCellValue(violation.getDescription());
            row.createCell(3).setCellValue(violation.getFine().doubleValue());
            row.createCell(4).setCellValue(violation.getLocation());
            row.createCell(5).setCellValue(
                violation.getViolationTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
            );
            row.createCell(6).setCellValue(getStatusText(violation.getStatus()));
        }
        
        workbook.write(response.getOutputStream());
        workbook.close();
    }

    // 统计分析
    @GetMapping("/stats")
    @ResponseBody
    public Map<String, Object> getViolationStats(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return Collections.emptyMap();
        }

        List<Violation> violations = violationService.findUserViolations(user.getId());
        
        // 按类型统计
        Map<String, Long> typeStats = violations.stream()
            .collect(Collectors.groupingBy(Violation::getViolationType, Collectors.counting()));
        
        // 按月份统计
        Map<String, Long> monthStats = violations.stream()
            .collect(Collectors.groupingBy(
                v -> v.getViolationTime().format(DateTimeFormatter.ofPattern("yyyy-MM")),
                Collectors.counting()
            ));
        
        // 计算总罚款
        BigDecimal totalFee = violations.stream()
            .map(Violation::getFine)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        return Map.of(
            "typeStats", typeStats,
            "monthStats", monthStats,
            "totalFee", totalFee,
            "totalCount", violations.size()
        );
    }

    // 搜索和筛选
    @GetMapping("/search")
    @ResponseBody
    public List<Violation> searchViolations(
            @RequestParam(required = false) String plateNumber,
            @RequestParam(required = false) String violationType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            HttpSession session) {
        
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return Collections.emptyList();
        }

        return violationService.searchViolations(
            user.getId(), plateNumber, violationType, 
            status, startDate, endDate
        );
    }

    private String getStatusText(String status) {
        return switch (status) {
            case "UNPAID" -> "未缴费";
            case "PAID" -> "已缴费";
            case "APPEALING" -> "申诉中";
            default -> status;
        };
    }
} 