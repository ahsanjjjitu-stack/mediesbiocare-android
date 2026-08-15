package com.jitu.medicsbiocare.Model_Pack;

import java.io.Serializable;
import java.util.ArrayList;

public class OrderHistoryModel implements Serializable {


    private String orderId;
    private String orderDate;
    private String userId;
    private String clientName;
    private String clientType;
    private String area;
    private double discountAmount;
    private double totalAmount;
    private long timestamp;
    private String status;
    private ArrayList<OrderItem> OrderItem;


    public OrderHistoryModel() {
    }


    public OrderHistoryModel(String orderId, String orderDate, String userId, String clientName, String clientType, String area, double discountAmount, double totalAmount, long timestamp, String status, ArrayList<OrderItem> orderItem) {
        this.orderId = orderId;
        this.orderDate = orderDate;
        this.userId = userId;
        this.clientName = clientName;
        this.clientType = clientType;
        this.area = area;
        this.discountAmount = discountAmount;
        this.totalAmount = totalAmount;
        this.timestamp = timestamp;
        this.status = status;
        OrderItem = orderItem;
    }


    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(String orderDate) {
        this.orderDate = orderDate;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public String getClientType() {
        return clientType;
    }

    public void setClientType(String clientType) {
        this.clientType = clientType;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(double discountAmount) {
        this.discountAmount = discountAmount;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public ArrayList<OrderItem> getOrderItem() {
        return OrderItem;
    }

    public void setOrderItem(ArrayList<OrderItem> orderItem) {
        OrderItem = orderItem;
    }
}
