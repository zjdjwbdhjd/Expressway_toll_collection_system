package alien.learn.ademo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import alien.learn.ademo.entity.Vehicle;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

@Mapper
public interface VehicleMapper extends BaseMapper<Vehicle> {

    @Select("""
        SELECT v.id, v.plate_number AS plateNumber, v.type, 
               v.user_id AS userId, v.status, v.created_at AS createdAt,
               u.username 
        FROM vehicles v 
        LEFT JOIN users u ON v.user_id = u.id
    """)
    List<Map<String, Object>> findAllWithUsername();

    @Select("""
        SELECT v.id, v.plate_number AS plateNumber, v.type, 
               v.user_id AS userId, v.status, v.created_at AS createdAt,
               u.username 
        FROM vehicles v 
        LEFT JOIN users u ON v.user_id = u.id 
        WHERE (#{plateNumber} = '' OR v.plate_number LIKE CONCAT('%', #{plateNumber}, '%'))
        AND (#{type} = '' OR v.type = #{type})
        AND (#{status} = '' OR v.status = #{status})
    """)
    List<Map<String, Object>> searchVehicles(
        @Param("plateNumber") String plateNumber,
        @Param("type") String type,
        @Param("status") String status
    );
} 