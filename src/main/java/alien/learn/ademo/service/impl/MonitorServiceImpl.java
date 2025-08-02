package alien.learn.ademo.service.impl;

import alien.learn.ademo.entity.PassageRecord;
import alien.learn.ademo.entity.TollStation;
import alien.learn.ademo.entity.Vehicle;
import alien.learn.ademo.entity.Violation;
import alien.learn.ademo.mapper.PassageRecordMapper;
import alien.learn.ademo.mapper.TollStationMapper;
import alien.learn.ademo.mapper.VehicleMapper;
import alien.learn.ademo.mapper.ViolationMapper;
import alien.learn.ademo.service.MonitorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MonitorServiceImpl implements MonitorService {

    @Autowired
    private PassageRecordMapper passageRecordMapper;

    @Autowired
    private TollStationMapper tollStationMapper;

    @Autowired
    private VehicleMapper vehicleMapper;

    @Autowired
    private ViolationMapper violationMapper;

    @Override
    public List<PassageRecord> getRealTimePassageRecords() {
        // 获取最近的通行记录
        return passageRecordMapper.selectList(null);
    }

    @Override
    public List<TollStation> getTollStationStatus() {
        // 获取所有收费站状态
        return tollStationMapper.selectList(null);
    }

    @Override
    public List<Vehicle> getVehicleMonitorInfo() {
        // 获取车辆监控信息
        return vehicleMapper.selectList(null);
    }

    @Override
    public List<Violation> getViolationMonitorInfo() {
        // 获取违法监控信息
        return violationMapper.selectList(null);
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 统计总车辆数
        long totalVehicles = vehicleMapper.selectCount(null);
        statistics.put("totalVehicles", totalVehicles);
        
        // 统计总用户数
        // 这里需要UserMapper，暂时设为0
        statistics.put("totalUsers", 0L);
        
        // 统计今日通行记录数
        long todayPassages = passageRecordMapper.selectCount(null);
        statistics.put("todayPassages", todayPassages);
        
        // 统计违法记录数
        long totalViolations = violationMapper.selectCount(null);
        statistics.put("totalViolations", totalViolations);
        
        return statistics;
    }

    @Override
    public Map<String, Integer> getTrafficFlow() {
        Map<String, Integer> trafficFlow = new HashMap<>();
        
        // 获取各收费站的车流量
        List<TollStation> stations = tollStationMapper.selectList(null);
        for (TollStation station : stations) {
            // 这里可以根据实际需求统计每个收费站的车流量
            trafficFlow.put(station.getName(), 0);
        }
        
        return trafficFlow;
    }
} 