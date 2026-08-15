package com.jitu.medicsbiocare.Model_Pack;

public class DateModel {

    private String dayName;
    private String dateNumber;
    private String fullDateString;
    private boolean isSelected;


    public DateModel(String dayName, String dateNumber, String fullDateString, boolean isSelected) {
        this.dayName = dayName;
        this.dateNumber = dateNumber;
        this.fullDateString = fullDateString;
        this.isSelected = isSelected;
    }

    public String getDayName() {
        return dayName;
    }

    public void setDayName(String dayName) {
        this.dayName = dayName;
    }

    public String getDateNumber() {
        return dateNumber;
    }

    public void setDateNumber(String dateNumber) {
        this.dateNumber = dateNumber;
    }

    public String getFullDateString() {
        return fullDateString;
    }

    public void setFullDateString(String fullDateString) {
        this.fullDateString = fullDateString;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }
}
