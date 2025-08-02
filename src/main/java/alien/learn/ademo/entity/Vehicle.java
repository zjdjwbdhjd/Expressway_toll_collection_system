package alien.learn.ademo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import java.util.Arrays;

@TableName("vehicles")
public class Vehicle {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer userId;
    private String plateNumber;
    private String type;
    private String status;
    private LocalDateTime createdAt;
    
    // 定义允许的车型
    public static final String[] ALLOWED_TYPES = {"小型车", "中型车", "大型车", "货车"};
    
    // Getters and Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getPlateNumber() {
        return plateNumber;
    }

    public void setPlateNumber(String plateNumber) {
        this.plateNumber = plateNumber;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        if (!Arrays.asList(ALLOWED_TYPES).contains(type)) {
            throw new IllegalArgumentException("Invalid vehicle type");
        }
        this.type = type;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (!Arrays.asList("正常", "禁用").contains(status)) {
            throw new IllegalArgumentException("Invalid vehicle status");
        }
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    // 添加一个 getter 方法作为别名
    public String getVehicleType() {
        return this.type;
    }
} 