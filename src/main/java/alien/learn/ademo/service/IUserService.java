package alien.learn.ademo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import alien.learn.ademo.entity.User;

public interface IUserService extends IService<User> {
    User login(String username, String password);
} 