package alien.learn.ademo.service;

import alien.learn.ademo.entity.PassageRecord;
import alien.learn.ademo.entity.TollStation;
import alien.learn.ademo.entity.Vehicle;
import alien.learn.ademo.entity.Violation;
import java.util.List;
import java.util.Map;

public interface MonitorService {
    
    /**
     * 获取实时通行记录
     */
    List<PassageRecord> getRealTimePassageRecords();
    
    /**
     * 获取收费站状态
     */
    List<TollStation> getTollStationStatus();
    
    /**
     * 获取车辆监控信息
     */
    List<Vehicle> getVehicleMonitorInfo();
    
    /**
     * 获取违法监控信息
     */
    List<Violation> getViolationMonitorInfo();
    
    /**
     * 获取统计信息
     */
    Map<String, Object> getStatistics();
    
    /**
     * 获取实时交通流量
     */
    Map<String, Integer> getTrafficFlow();
} 