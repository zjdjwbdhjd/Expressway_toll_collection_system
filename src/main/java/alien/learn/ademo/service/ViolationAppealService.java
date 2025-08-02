package alien.learn.ademo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import alien.learn.ademo.entity.ViolationAppeal;
import alien.learn.ademo.entity.Violation;
import alien.learn.ademo.mapper.ViolationAppealMapper;
import alien.learn.ademo.mapper.ViolationMapper;
import java.util.List;
import java.util.Map;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.service.IService;
import java.time.LocalDateTime;

@Service
public class ViolationAppealService extends ServiceImpl<ViolationAppealMapper, ViolationAppeal> {
    
    @Autowired
    private ViolationAppealMapper appealMapper;
    
    @Autowired
    private ViolationMapper violationMapper;
    
    public ViolationAppeal selectOne(QueryWrapper<ViolationAppeal> queryWrapper) {
        return appealMapper.selectOne(queryWrapper);
    }
    
    public List<Map<String, Object>> getUserAppeals(Integer userId) {
        return appealMapper.getUserAppeals(userId);
    }
    
    @Transactional
    public void submitAppeal(ViolationAppeal appeal) {
        // 保存申诉记录
        appealMapper.insert(appeal);
        
        // 更新违法记录状态
        Violation violation = violationMapper.selectById(appeal.getViolationId());
        violation.setStatus("申诉中");
        violationMapper.updateById(violation);
    }
    
    @Transactional
    public void handleAppeal(Integer appealId, String status, String adminReply, Integer adminId) {
        ViolationAppeal appeal = appealMapper.selectById(appealId);
        if (appeal == null) {
            throw new RuntimeException("申诉记录不存在");
        }
        
        appeal.setStatus(status);
        appeal.setAdminReply(adminReply);
        appeal.setAdminId(adminId);
        appeal.setUpdatedAt(LocalDateTime.now());
        appealMapper.updateById(appeal);
        
        // 更新违法记录状态
        Violation violation = violationMapper.selectById(appeal.getViolationId());
        if ("通过".equals(status)) {
            violation.setStatus("申诉通过");
        } else if ("驳回".equals(status)) {
            violation.setStatus("未处理");
        }
        violationMapper.updateById(violation);
    }
    
    public List<Map<String, Object>> getPendingAppeals() {
        return appealMapper.getPendingAppeals();
    }
    
    public Map<String, Object> getAppealDetail(Integer appealId) {
        return appealMapper.getAppealDetail(appealId);
    }
} 