package alien.learn.ademo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import alien.learn.ademo.entity.Violation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

@Mapper
public interface ViolationMapper extends BaseMapper<Violation> {
    @Select("""
        SELECT v.*, vh.plate_number 
        FROM violations v
        JOIN vehicles vh ON v.vehicle_id = vh.id
        WHERE vh.user_id = #{userId}
        <if test="plateNumber != null and plateNumber != ''">
            AND vh.plate_number LIKE CONCAT('%', #{plateNumber}, '%')
        </if>
        <if test="violationType != null and violationType != ''">
            AND v.violation_type = #{violationType}
        </if>
        <if test="status != null and status != ''">
            AND v.status = #{status}
        </if>
        <if test="startDate != null and startDate != ''">
            AND v.violation_time >= #{startDate}
        </if>
        <if test="endDate != null and endDate != ''">
            AND v.violation_time &lt;= #{endDate}
        </if>
        ORDER BY v.violation_time DESC
    """)
    List<Violation> searchViolations(
        @Param("userId") Integer userId,
        @Param("plateNumber") String plateNumber,
        @Param("violationType") String violationType,
        @Param("status") String status,
        @Param("startDate") String startDate,
        @Param("endDate") String endDate
    );
    
    @Select("""
        SELECT v.*, vh.plate_number 
        FROM violations v
        JOIN vehicles vh ON v.vehicle_id = vh.id
        WHERE vh.user_id = #{userId}
        ORDER BY v.violation_time DESC
    """)
    List<Violation> findUserViolations(@Param("userId") Integer userId);
    
    @Select("SELECT DISTINCT violation_type FROM violations")
    List<String> getAllViolationTypes();
    
    @Select("""
        <script>
        SELECT v.*, vh.plate_number 
        FROM violations v
        JOIN vehicles vh ON v.vehicle_id = vh.id
        WHERE 1=1
        <if test="plateNumber != null and plateNumber != ''">
            AND vh.plate_number LIKE CONCAT('%', #{plateNumber}, '%')
        </if>
        <if test="violationType != null and violationType != ''">
            AND v.violation_type = #{violationType}
        </if>
        <if test="status != null and status != ''">
            AND v.status = #{status}
        </if>
        ORDER BY v.violation_time DESC
        </script>
    """)
    List<Violation> searchViolationsForAdmin(
        @Param("plateNumber") String plateNumber,
        @Param("violationType") String violationType,
        @Param("status") String status
    );
    
    // 获取违法记录详情（包含车牌号）
    Violation getViolationDetail(Integer id);
} 