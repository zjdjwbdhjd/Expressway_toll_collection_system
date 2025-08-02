package alien.learn.ademo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("passage_records")
public class PassageRecord {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer vehicleId;
    private Integer entryStationId;
    private Integer exitStationId;
    private String entryPlateNumber;
    private String exitPlateNumber;
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private BigDecimal fee;
    private String status;
    private Double speed;
    private LocalDateTime createdAt;

    // Getters and Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Integer vehicleId) {
        this.vehicleId = vehicleId;
    }

    public Integer getEntryStationId() {
        return entryStationId;
    }

    public void setEntryStationId(Integer entryStationId) {
        this.entryStationId = entryStationId;
    }

    public Integer getExitStationId() {
        return exitStationId;
    }

    public void setExitStationId(Integer exitStationId) {
        this.exitStationId = exitStationId;
    }

    public String getEntryPlateNumber() {
        return entryPlateNumber;
    }

    public void setEntryPlateNumber(String entryPlateNumber) {
        this.entryPlateNumber = entryPlateNumber;
    }

    public String getExitPlateNumber() {
        return exitPlateNumber;
    }

    public void setExitPlateNumber(String exitPlateNumber) {
        this.exitPlateNumber = exitPlateNumber;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public void setEntryTime(LocalDateTime entryTime) {
        this.entryTime = entryTime;
    }

    public LocalDateTime getExitTime() {
        return exitTime;
    }

    public void setExitTime(LocalDateTime exitTime) {
        this.exitTime = exitTime;
    }

    public BigDecimal getFee() {
        return fee;
    }

    public void setFee(BigDecimal fee) {
        this.fee = fee;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Double getSpeed() {
        return speed;
    }

    public void setSpeed(Double speed) {
        this.speed = speed;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
} 