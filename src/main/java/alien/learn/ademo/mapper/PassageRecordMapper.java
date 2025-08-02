package alien.learn.ademo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import alien.learn.ademo.entity.PassageRecord;
import alien.learn.ademo.vo.PassageRecordVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Result;

@Mapper
public interface PassageRecordMapper extends BaseMapper<PassageRecord> {
    
    @Select("""
        SELECT 
            pr.*,
            v.plate_number,
            es.name as entry_station_name,
            xs.name as exit_station_name
        FROM passage_records pr
        JOIN vehicles v ON pr.vehicle_id = v.id
        LEFT JOIN toll_stations es ON pr.entry_station_id = es.id
        LEFT JOIN toll_stations xs ON pr.exit_station_id = xs.id
        WHERE v.user_id = #{userId}
        ORDER BY pr.entry_time DESC
    """)
    List<PassageRecordVO> findUserRecords(Integer userId);
    
    @Select("""
        SELECT 
            pr.*,
            v.plate_number,
            es.name as entry_station_name,
            xs.name as exit_station_name
        FROM passage_records pr
        JOIN vehicles v ON pr.vehicle_id = v.id
        LEFT JOIN toll_stations es ON pr.entry_station_id = es.id
        LEFT JOIN toll_stations xs ON pr.exit_station_id = xs.id
        WHERE v.id = #{vehicleId}
        ORDER BY pr.entry_time DESC
    """)
    List<PassageRecordVO> findVehicleRecords(Integer vehicleId);
    
    @Update("""
        UPDATE passage_records 
        SET refund_amount = #{refundAmount},
            refund_reason = #{reason},
            status = 'REFUNDED'
        WHERE id = #{recordId} AND status = 'PAID'
    """)
    int processRefund(@Param("recordId") Integer recordId, 
                     @Param("refundAmount") BigDecimal refundAmount,
                     @Param("reason") String reason);
    
    @Select("SELECT COALESCE(SUM(fee), 0) FROM passage_records " +
           "WHERE entry_time >= #{today} AND status = '已完成'")
    BigDecimal sumTodayIncome(@Param("today") LocalDateTime today);
    
    @Select("SELECT pr.*, v.plate_number, " +
            "es.name as entry_station_name, " +
            "xs.name as exit_station_name " +
            "FROM passage_records pr " +
            "JOIN vehicles v ON pr.vehicle_id = v.id " +
            "LEFT JOIN toll_stations es ON pr.entry_station_id = es.id " +
            "LEFT JOIN toll_stations xs ON pr.exit_station_id = xs.id " +
            "WHERE (pr.entry_station_id = #{stationId} OR pr.exit_station_id = #{stationId}) " +
            "AND (#{startDate} IS NULL OR pr.entry_time >= #{startDate}) " +
            "AND (#{endDate} IS NULL OR pr.entry_time <= #{endDate}) " +
            "ORDER BY pr.entry_time DESC")
    List<Map<String, Object>> findStationPassages(
        @Param("stationId") Integer stationId,
        @Param("startDate") String startDate,
        @Param("endDate") String endDate
    );
    
    @Select("SELECT pr.*, v.plate_number " +
            "FROM passage_records pr " +
            "JOIN vehicles v ON pr.vehicle_id = v.id " +
            "WHERE v.plate_number = #{plateNumber} " +
            "AND (#{startDate} IS NULL OR pr.entry_time >= #{startDate}) " +
            "AND (#{endDate} IS NULL OR pr.entry_time <= #{endDate}) " +
            "ORDER BY pr.entry_time DESC")
    List<Map<String, Object>> findVehiclePassages(
        @Param("plateNumber") String plateNumber,
        @Param("startDate") String startDate,
        @Param("endDate") String endDate
    );
    
    @Select("SELECT COUNT(*) FROM passage_records WHERE entry_time BETWEEN #{startTime} AND #{endTime}")
    long countVehiclesInTimeRange(@Param("startTime") LocalDateTime startTime, 
                                @Param("endTime") LocalDateTime endTime);
    
    @Select("""
        SELECT ts.name, COUNT(*) as count 
        FROM passage_records pr
        JOIN toll_stations ts ON pr.entry_station_id = ts.id
        WHERE pr.entry_time BETWEEN #{startTime} AND #{endTime}
        GROUP BY ts.id, ts.name
    """)
    List<Map<String, Object>> getStationFlow(@Param("startTime") LocalDateTime startTime,
                                           @Param("endTime") LocalDateTime endTime);
    
    @Select("""
        SELECT ts.name, COUNT(*) as count 
        FROM passage_records pr
        JOIN toll_stations ts ON pr.entry_station_id = ts.id
        WHERE pr.entry_time BETWEEN #{startTime} AND #{endTime}
        GROUP BY ts.id, ts.name
        ORDER BY count DESC
        LIMIT 5
    """)
    List<Map<String, Object>> getPeakStations(@Param("startTime") LocalDateTime startTime,
                                             @Param("endTime") LocalDateTime endTime);
    
    @Select("""
        SELECT COALESCE(
            AVG(
                ABS(
                    TIME_TO_SEC(TIMEDIFF(exit_time, entry_time)) / 3600 * 
                    (SELECT COALESCE(AVG(fee), 50) FROM toll_stations)
                )
            ), 
            0
        ) as avg_speed
        FROM passage_records 
        WHERE entry_time BETWEEN #{startTime} AND #{endTime}
        AND exit_time IS NOT NULL
    """)
    double getAverageSpeed(@Param("startTime") LocalDateTime startTime,
                          @Param("endTime") LocalDateTime endTime);
    
    @Select("""
        SELECT 
            COALESCE(COUNT(*), 0) as currentFlow,
            COALESCE(AVG(NULLIF(speed, 0)), 0) as avgSpeed
        FROM passage_records 
        WHERE (entry_station_id = #{stationId} OR exit_station_id = #{stationId})
        AND entry_time BETWEEN #{startTime} AND #{endTime}
    """)
    @Results({
        @Result(column = "currentFlow", property = "currentFlow"),
        @Result(column = "avgSpeed", property = "avgSpeed")
    })
    Map<String, Object> getStationFlowData(
        @Param("stationId") Integer stationId,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );
    
    @Select("""
        SELECT 
            CONCAT(LPAD(hour_num, 2, '0'), ':00') as hour,
            COUNT(*) as flow,
            COALESCE(AVG(NULLIF(speed, 0)), 0) as avgSpeed
        FROM (
            SELECT 
                HOUR(entry_time) as hour_num,
                speed
            FROM passage_records 
            WHERE (entry_station_id = #{stationId} OR exit_station_id = #{stationId})
            AND entry_time BETWEEN #{startTime} AND #{endTime}
        ) t
        GROUP BY hour_num
        ORDER BY hour_num
    """)
    @Results({
        @Result(column = "hour", property = "hour"),
        @Result(column = "flow", property = "flow"),
        @Result(column = "avgSpeed", property = "avgSpeed")
    })
    List<Map<String, Object>> getStationHourlyData(
        @Param("stationId") Integer stationId,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );
    
    @Select("""
        SELECT 
            COUNT(*) as total,
            COALESCE(AVG(NULLIF(speed, 0)), 0) as avgSpeed,
            COALESCE(MAX(speed), 0) as maxSpeed,
            COALESCE(MIN(NULLIF(speed, 0)), 0) as minSpeed
        FROM passage_records 
        WHERE entry_time >= DATE_SUB(NOW(), INTERVAL 5 MINUTE)
    """)
    Map<String, Object> getRealTimeStats();
    
    @Select("""
        SELECT 
            ts.id,
            ts.name,
            COUNT(pr.id) as vehicleCount,
            COALESCE(AVG(NULLIF(pr.speed, 0)), 0) as avgSpeed
        FROM toll_stations ts
        LEFT JOIN passage_records pr ON (pr.entry_station_id = ts.id OR pr.exit_station_id = ts.id)
            AND pr.entry_time >= DATE_SUB(NOW(), INTERVAL 5 MINUTE)
        GROUP BY ts.id, ts.name
    """)
    List<Map<String, Object>> getRealTimeStationStats();
    
    @Select("SELECT DATE_FORMAT(entry_time, '%H:00') as hour, " +
            "COUNT(*) as flow " +
            "FROM passage_records " +
            "WHERE entry_time BETWEEN #{startTime} AND #{endTime} " +
            "GROUP BY DATE_FORMAT(entry_time, '%H:00') " +
            "ORDER BY hour")
    List<Map<String, Object>> getHourlyData(LocalDateTime startTime, LocalDateTime endTime);
}