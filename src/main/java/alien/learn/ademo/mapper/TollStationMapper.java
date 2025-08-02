package alien.learn.ademo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import alien.learn.ademo.entity.TollStation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

@Mapper
public interface TollStationMapper extends BaseMapper<TollStation> {
    
    @Select("SELECT * FROM toll_stations " +
           "WHERE (#{name} IS NULL OR name LIKE CONCAT('%', #{name}, '%')) " +
           "AND (#{status} IS NULL OR status = #{status}) " +
           "ORDER BY created_at DESC")
    List<TollStation> searchStations(
        @Param("name") String name,
        @Param("status") String status
    );
    
    @Select("SELECT id, name, location, status FROM toll_stations")
    List<Map<String, Object>> getBasicStationInfo();
} 