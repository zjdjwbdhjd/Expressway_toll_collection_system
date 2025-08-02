package alien.learn.ademo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import alien.learn.ademo.mapper.PassageRecordMapper;
import alien.learn.ademo.mapper.TollStationMapper;
import alien.learn.ademo.entity.TollStation;
import alien.learn.ademo.service.MonitorService;
import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/monitor")
public class MonitorController {
    
    @Autowired
    private MonitorService monitorService;
    
    @Autowired
    private TollStationMapper tollStationMapper;
    
    @Autowired
    private PassageRecordMapper passageRecordMapper;
    
    @GetMapping("")
    public String monitor(Model model) {
        // 获取所有收费站的基础信息
        model.addAttribute("stations", tollStationMapper.getBasicStationInfo());
        return "admin/monitor";
    }
    
    @GetMapping("/real-time-data")
    @ResponseBody
    public Map<String, Object> getRealTimeData() {
        try {
            // 获取实时统计数据
            Map<String, Object> realTimeStats = passageRecordMapper.getRealTimeStats();
            
            // 获取各收费站实时数据
            List<Map<String, Object>> stationStats = passageRecordMapper.getRealTimeStationStats();
            
            // 获取24小时趋势数据
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime dayAgo = now.minusHours(24);
            List<Map<String, Object>> hourlyData = passageRecordMapper.getHourlyData(dayAgo, now);
            
            // 生成预警信息
            List<Map<String, String>> alerts = new ArrayList<>();
            
            // 检查总体车流量预警
            int totalVehicles = ((Number) realTimeStats.get("total")).intValue();
            double avgSpeed = ((Number) realTimeStats.get("avgSpeed")).doubleValue();
            double maxSpeed = ((Number) realTimeStats.get("maxSpeed")).doubleValue();
            double minSpeed = ((Number) realTimeStats.get("minSpeed")).doubleValue();
            
            // 总体车流量预警
            if (totalVehicles > 15) {
                alerts.add(Map.of(
                    "type", "总体车流量预警",
                    "level", "danger",
                    "message", "系统车流量过大，请加强疏导",
                    "time", LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
                ));
            }
            
            // 系统平均速度预警
            if (avgSpeed < 40) {
                alerts.add(Map.of(
                    "type", "系统速度预警",
                    "level", "danger",
                    "message", "系统平均速度过低，请注意路况",
                    "time", LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
                ));
            }
            
            // 超速预警
            if (maxSpeed > 120) {
                alerts.add(Map.of(
                    "type", "超速预警",
                    "level", "danger",
                    "message", String.format("检测到最高车速%.1fkm/h，请加强监控", maxSpeed),
                    "time", LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
                ));
            }
            
            // 收费站拥堵预警
            for (Map<String, Object> station : stationStats) {
                int count = ((Number) station.get("vehicleCount")).intValue();
                double stationAvgSpeed = ((Number) station.get("avgSpeed")).doubleValue();
                String stationName = (String) station.get("name");
                
                if (count > 6) {
                    alerts.add(Map.of(
                        "type", "收费站拥堵",
                        "level", "danger",
                        "message", stationName + "车流量过大(" + count + "辆)，请及时疏导",
                        "time", LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
                    ));
                }
                
                if (stationAvgSpeed < 40) {
                    alerts.add(Map.of(
                        "type", "收费站低速",
                        "level", "warning",
                        "message", stationName + "平均车速过低(" + String.format("%.1f", stationAvgSpeed) + "km/h)，请关注",
                        "time", LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
                    ));
                }
                
                if (stationAvgSpeed > 100) {
                    alerts.add(Map.of(
                        "type", "收费站超速",
                        "level", "warning",
                        "message", stationName + "平均车速过高(" + String.format("%.1f", stationAvgSpeed) + "km/h)，请注意",
                        "time", LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
                    ));
                }
            }
            
            // 修改高峰站点数据的处理
            List<Map<String, Object>> peakStations = stationStats.stream()
                .sorted((a, b) -> ((Number) b.get("vehicleCount")).intValue() - 
                                 ((Number) a.get("vehicleCount")).intValue())
                .limit(5)
                .map(station -> {
                    Map<String, Object> peakStation = new HashMap<>();
                    peakStation.put("name", station.get("name"));
                    peakStation.put("value", station.get("vehicleCount")); // 注意这里使用 "value" 而不是 "count"
                    peakStation.put("speed", ((Number) station.get("avgSpeed")).doubleValue());
                    return peakStation;
                })
                .collect(Collectors.toList());

            return Map.of(
                "totalVehicles", realTimeStats.get("total"),
                "avgSpeed", Math.round(((Number) realTimeStats.get("avgSpeed")).doubleValue() * 10.0) / 10.0,
                "maxSpeed", Math.round(((Number) realTimeStats.get("maxSpeed")).doubleValue() * 10.0) / 10.0,
                "minSpeed", Math.round(((Number) realTimeStats.get("minSpeed")).doubleValue() * 10.0) / 10.0,
                "stationFlow", stationStats,
                "peakStations", peakStations,
                "alerts", alerts,
                "hourlyData", hourlyData,
                "timestamp", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
            );
        } catch (Exception e) {
            e.printStackTrace();
            return Map.of(
                "error", "获取实时数据失败：" + e.getMessage()
            );
        }
    }
    
    @GetMapping("/station/{stationId}")
    @ResponseBody
    public Map<String, Object> getStationData(@PathVariable Integer stationId) {
        LocalDateTime now = LocalDateTime.now();
        // 修改为查询最近24小时的数据
        LocalDateTime dayAgo = now.minusHours(24);
        
        try {
            // 获取站点信息
            TollStation station = tollStationMapper.selectById(stationId);
            if (station == null) {
                return Map.of("error", "收费站不存在");
            }
            
            // 获取站点车流量数据
            Map<String, Object> flowData = passageRecordMapper.getStationFlowData(
                stationId, dayAgo, now
            );
            
            // 获取小时数据
            List<Map<String, Object>> hourlyData = passageRecordMapper.getStationHourlyData(
                stationId, dayAgo, now
            );
            
            // 如果没有数据，创建模拟数据
            if (hourlyData == null || hourlyData.isEmpty()) {
                hourlyData = generateMockHourlyData();
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("stationName", station.getName());
            result.put("id", station.getId());
            result.put("currentFlow", flowData.get("currentFlow"));
            result.put("avgSpeed", flowData.get("avgSpeed"));
            result.put("congestionLevel", getCongestionLevel(flowData));
            result.put("alerts", generateStationAlerts(stationId, flowData));
            result.put("hourlyData", hourlyData);
            result.put("timestamp", now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> error = new HashMap<>();
            error.put("error", "获取数据失败：" + e.getMessage());
            return error;
        }
    }
    
    private String getCongestionLevel(Map<String, Object> flowData) {
        int currentFlow = ((Number) flowData.get("currentFlow")).intValue();
        if (currentFlow > 200) return "严重拥堵";
        if (currentFlow > 150) return "中度拥堵";
        if (currentFlow > 100) return "轻度拥堵";
        return "畅通";
    }
    
    private List<Map<String, String>> generateStationAlerts(Integer stationId, Map<String, Object> flowData) {
        List<Map<String, String>> alerts = new ArrayList<>();
        int currentFlow = ((Number) flowData.get("currentFlow")).intValue();
        double avgSpeed = ((Number) flowData.get("avgSpeed")).doubleValue();
        
        // 车流量预警
        if (currentFlow > 200) {
            alerts.add(Map.of(
                "type", "拥堵预警",
                "level", "danger",
                "message", "当前车流量过大，建议车辆绕行",
                "time", LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
            ));
        } else if (currentFlow > 150) {
            alerts.add(Map.of(
                "type", "车流预警",
                "level", "warning",
                "message", "车流量较大，请注意控制车距",
                "time", LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
            ));
        }
        
        // 速度预警
        if (avgSpeed < 40) {
            alerts.add(Map.of(
                "type", "速度预警",
                "level", "warning",
                "message", "车辆通行速度过慢，请关注路况",
                "time", LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
            ));
        }
        
        return alerts;
    }
    
    private List<Map<String, String>> generateAlerts() {
        // 模拟一些预警信息
        return Arrays.asList(
            Map.of(
                "type", "拥堵预警",
                "location", "京港澳高速K102处",
                "message", "车流量较大，请绕行",
                "level", "warning",
                "time", LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
            ),
            Map.of(
                "type", "事故预警",
                "location", "京沪高速K45处",
                "message", "发生交通事故，请谨慎驾驶",
                "level", "danger",
                "time", LocalDateTime.now().minusMinutes(5).format(DateTimeFormatter.ofPattern("HH:mm:ss"))
            )
        );
    }
    
    // 生成模拟数据
    private List<Map<String, Object>> generateMockHourlyData() {
        List<Map<String, Object>> mockData = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        
        for (int i = 0; i < 24; i++) {
            String hour = String.format("%02d:00", now.minusHours(i).getHour());
            Map<String, Object> hourData = new HashMap<>();
            hourData.put("hour", hour);
            hourData.put("flow", (int)(Math.random() * 100)); // 随机生成0-100的流量
            hourData.put("avgSpeed", 60 + Math.random() * 40); // 随机生成60-100的速度
            mockData.add(hourData);
        }
        
        return mockData;
    }
} 