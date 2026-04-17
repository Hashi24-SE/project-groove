package com.hapi.project_groove.model;

public class Order {

    private String orderId;
    private String recordName;
    private int qty;
    private boolean isDelivered;

    public Order() {
    }

    public Order(String orderId, String recordName, int qty, boolean isDelivered) {
        this.orderId = orderId;
        this.recordName = recordName;
        this.qty = qty;
        this.isDelivered = isDelivered;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getRecordName() {
        return recordName;
    }

    public void setRecordName(String recordName) {
        this.recordName = recordName;
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }

    public boolean isDelivered() {
        return isDelivered;
    }

    public void setDelivered(boolean delivered) {
        isDelivered = delivered;
    }
}
