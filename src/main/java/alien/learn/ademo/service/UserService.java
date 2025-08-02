package alien.learn.ademo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import alien.learn.ademo.entity.User;
import alien.learn.ademo.mapper.UserMapper;

@Service
public class UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    public void updateById(User user) {
        userMapper.updateById(user);
    }
    
    public User selectById(Integer id) {
        return userMapper.selectById(id);
    }
} 