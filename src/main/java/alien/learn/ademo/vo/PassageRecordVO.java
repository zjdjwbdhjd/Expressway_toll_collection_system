package alien.learn.ademo.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PassageRecordVO {
    private Integer id;
    private Integer vehicleId;
    private String entryPlateNumber;
    private String exitPlateNumber;
    private Integer entryStationId;
    private Integer exitStationId;
    private String entryStationName;
    private String exitStationName;
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private BigDecimal fee;
    private String status;
    private BigDecimal refundAmount;
    private String refundReason;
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

    public String getEntryStationName() {
        return entryStationName;
    }

    public void setEntryStationName(String entryStationName) {
        this.entryStationName = entryStationName;
    }

    public String getExitStationName() {
        return exitStationName;
    }

    public void setExitStationName(String exitStationName) {
        this.exitStationName = exitStationName;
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

    public BigDecimal getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(BigDecimal refundAmount) {
        this.refundAmount = refundAmount;
    }

    public String getRefundReason() {
        return refundReason;
    }

    public void setRefundReason(String refundReason) {
        this.refundReason = refundReason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
} 