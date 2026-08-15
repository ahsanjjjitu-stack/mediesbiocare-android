package com.jitu.medicsbiocare.Model_Pack;

public class HistoryRowItem {
    public static final int TYPE_HEADER = 0;
    public static final int TYPE_ITEM = 1;

    private final int viewType;
    private String dateHeader;
    private OrderHistoryModel orderModel;


    public HistoryRowItem(String dateHeader) {
        this.viewType = TYPE_HEADER;
        this.dateHeader = dateHeader;
    }


    public HistoryRowItem(OrderHistoryModel orderModel) {
        this.viewType = TYPE_ITEM;
        this.orderModel = orderModel;
    }

    public int getViewType() { return viewType; }
    public String getDateHeader() { return dateHeader; }
    public OrderHistoryModel getOrderModel() { return orderModel; }
}