package com.jitu.medicsbiocare.Model_Pack;

public class ReportItem {

    String name;
    double value;

    public ReportItem() {
    }

    public ReportItem(String name, double value) {
        this.name = name;
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = value;
    }
}
