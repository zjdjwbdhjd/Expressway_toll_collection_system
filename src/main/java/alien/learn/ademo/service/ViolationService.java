package alien.learn.ademo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import alien.learn.ademo.entity.Violation;
import alien.learn.ademo.mapper.ViolationMapper;
import alien.learn.ademo.vo.ViolationVO;
import java.util.List;

@Service
public class ViolationService {
    
    @Autowired
    private ViolationMapper violationMapper;
    
    public List<Violation> findUserViolations(Integer userId) {
        return violationMapper.findUserViolations(userId);
    }
    
    public List<String> getAllViolationTypes() {
        return violationMapper.getAllViolationTypes();
    }
    
    public Violation selectById(Integer id) {
        return violationMapper.getViolationDetail(id);
    }
    
    public void updateById(Violation violation) {
        Violation updateViolation = new Violation();
        updateViolation.setId(violation.getId());
        updateViolation.setVehicleId(violation.getVehicleId());
        updateViolation.setViolationType(violation.getViolationType());
        updateViolation.setDescription(violation.getDescription());
        updateViolation.setFine(violation.getFine());
        updateViolation.setLocation(violation.getLocation());
        updateViolation.setViolationTime(violation.getViolationTime());
        updateViolation.setStatus(violation.getStatus());
        updateViolation.setPoints(violation.getPoints());
        violationMapper.updateById(updateViolation);
    }
    
    public List<Violation> searchViolations(
            Integer userId, String plateNumber, String violationType, 
            String status, String startDate, String endDate) {
        return violationMapper.searchViolations(
            userId, plateNumber, violationType, status, startDate, endDate);
    }
} 