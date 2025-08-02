package alien.learn.ademo.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import alien.learn.ademo.entity.ViolationAppeal;
import java.util.List;
import java.util.Map;

@Mapper
public interface ViolationAppealMapper extends BaseMapper<ViolationAppeal> {
    
    @Select("""
        SELECT 
            va.id,
            va.violation_id,
            va.user_id,
            va.appeal_reason,
            CONVERT(va.evidence_urls USING utf8) as evidence_urls,
            va.status,
            va.created_at,
            v.violation_type,
            v.description as violation_description,
            v.fine,
            v.location,
            v.violation_time,
            u.username as user_name,
            vh.plate_number
        FROM violation_appeals va
        JOIN violations v ON va.violation_id = v.id
        JOIN users u ON va.user_id = u.id
        JOIN vehicles vh ON v.vehicle_id = vh.id
        WHERE va.status = '待处理'
        ORDER BY va.created_at DESC
    """)
    List<Map<String, Object>> getPendingAppeals();

    @Select("""
        SELECT 
            va.id,
            va.violation_id,
            va.user_id,
            va.appeal_reason,
            CONVERT(va.evidence_urls USING utf8) as evidence_urls,
            va.status,
            va.created_at,
            v.violation_type,
            v.description as violation_description,
            v.fine,
            v.location,
            v.violation_time,
            u.username as user_name,
            vh.plate_number
        FROM violation_appeals va
        JOIN violations v ON va.violation_id = v.id
        JOIN users u ON va.user_id = u.id
        JOIN vehicles vh ON v.vehicle_id = vh.id
        WHERE va.id = #{appealId}
    """)
    Map<String, Object> getAppealDetail(Integer appealId);



    @Select("""
        SELECT 
            va.*,
            v.violation_type,
            v.description as violation_description,
            v.fine,
            v.location,
            v.violation_time
        FROM violation_appeals va
        JOIN violations v ON va.violation_id = v.id
        WHERE va.user_id = #{userId}
        ORDER BY va.created_at DESC
    """)
    List<Map<String, Object>> getUserAppeals(Integer userId);
} 