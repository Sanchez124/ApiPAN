package com.example.Api_Panaderia.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Document(collection = "shifts")
public class Shift {
    @Id
    private String id;
    private String userId;
    private String username;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private ShiftStatus status;
    private int salesCount = 0;
    private double totalSalesAmount = 0.0;
    private int productsAddedCount = 0;

    public Shift() {
    }

    public Shift(String userId, String username) {
        this.userId = userId;
        this.username = username;
        this.startTime = LocalDateTime.now();
        this.status = ShiftStatus.ACTIVE;
        this.salesCount = 0;
        this.totalSalesAmount = 0.0;
        this.productsAddedCount = 0;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public ShiftStatus getStatus() {
        return status;
    }

    public void setStatus(ShiftStatus status) {
        this.status = status;
    }

    public int getSalesCount() {
        return salesCount;
    }

    public void setSalesCount(int salesCount) {
        this.salesCount = salesCount;
    }

    public double getTotalSalesAmount() {
        return totalSalesAmount;
    }

    public void setTotalSalesAmount(double totalSalesAmount) {
        this.totalSalesAmount = totalSalesAmount;
    }

    public int getProductsAddedCount() {
        return productsAddedCount;
    }

    public void setProductsAddedCount(int productsAddedCount) {
        this.productsAddedCount = productsAddedCount;
    }
}
