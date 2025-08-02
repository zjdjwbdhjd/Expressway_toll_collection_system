package alien.learn.ademo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Param;
import alien.learn.ademo.entity.User;
import java.math.BigDecimal;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    
    @Select("SELECT * FROM users WHERE username = #{username}")
    User findByUsername(String username);

    @Update("UPDATE users SET balance = balance - #{amount} WHERE id = #{userId} AND balance >= #{amount}")
    int withdraw(@Param("userId") Integer userId, @Param("amount") BigDecimal amount);

    @Select("SELECT COUNT(*) FROM users WHERE status = '正常'")
    long countOnlineUsers();
} 