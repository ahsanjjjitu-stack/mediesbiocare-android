package com.jitu.medicsbiocare.Model_Pack;

import java.io.Serializable;

public class TourPlanModel implements Serializable {

    private String userId;
    private String planKey;
    private String tour_date;
    private String tour_time;
    private String area;
    private String doctorName;
    private String hospitalName;
    private String visitType;
    private String status;
    private long time;

    public TourPlanModel() {
    }


    public TourPlanModel(String userId, String tour_date, String tour_time, String area, String doctorName, String hospitalName, String visitType, String status, long time) {
        this.userId = userId;
        this.tour_date = tour_date;
        this.tour_time = tour_time;
        this.area = area;
        this.doctorName = doctorName;
        this.hospitalName = hospitalName;
        this.visitType = visitType;
        this.status = status;
        this.time = time;
    }


    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }


    public String getPlanKey() {
        return planKey;
    }

    public void setPlanKey(String planKey) {
        this.planKey = planKey;
    }

    public String getTour_date() {
        return tour_date;
    }

    public void setTour_date(String tour_date) {
        this.tour_date = tour_date;
    }

    public String getTour_time() {
        return tour_time;
    }

    public void setTour_time(String tour_time) {
        this.tour_time = tour_time;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public void setHospitalName(String hospitalName) {
        this.hospitalName = hospitalName;
    }

    public String getVisitType() {
        return visitType;
    }

    public void setVisitType(String visitType) {
        this.visitType = visitType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        this.time = time;
    }
}
