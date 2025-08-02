package alien.learn.ademo.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import alien.learn.ademo.entity.Vehicle;
import alien.learn.ademo.mapper.VehicleMapper;
import alien.learn.ademo.service.IVehicleService;
import org.springframework.stereotype.Service;

@Service
public class VehicleServiceImpl extends ServiceImpl<VehicleMapper, Vehicle> implements IVehicleService {
    // 实现业务方法
}
