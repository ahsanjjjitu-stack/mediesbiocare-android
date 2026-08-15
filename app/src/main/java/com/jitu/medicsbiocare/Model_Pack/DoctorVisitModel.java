package com.jitu.medicsbiocare.Model_Pack;

import java.io.Serializable;
import java.util.Map;

public class DoctorVisitModel implements Serializable {

    private String userId;
    private String planKey;
    private String doctorName;
    private String hospitalName;
    private String area;
    private String visitTime;
    private Map<String, Boolean> productsPromoted;
    private Map<String, Boolean> samplesGiven;
    private String accompaniedBy;
    private String doctorRemarks;
    private String status;
    private long timestamp;
    String dateKey;

    public DoctorVisitModel() {
    }

    public DoctorVisitModel(String userId, String planKey, String doctorName, String hospitalName, String area, String visitTime, Map<String, Boolean> productsPromoted, Map<String, Boolean> samplesGiven, String accompaniedBy, String doctorRemarks, String status, long timestamp,String dateKey) {
        this.userId = userId;
        this.planKey = planKey;
        this.doctorName = doctorName;
        this.hospitalName = hospitalName;
        this.area = area;
        this.visitTime = visitTime;
        this.productsPromoted = productsPromoted;
        this.samplesGiven = samplesGiven;
        this.accompaniedBy = accompaniedBy;
        this.doctorRemarks = doctorRemarks;
        this.status = status;
        this.timestamp = timestamp;
        this.dateKey = dateKey;
    }

    // ⚙️ গেটার এবং সেটার মেথডসমূহ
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

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getVisitTime() {
        return visitTime;
    }

    public void setVisitTime(String visitTime) {
        this.visitTime = visitTime;
    }

    public Map<String, Boolean> getProductsPromoted() {
        return productsPromoted;
    }

    public void setProductsPromoted(Map<String, Boolean> productsPromoted) {
        this.productsPromoted = productsPromoted;
    }

    public Map<String, Boolean> getSamplesGiven() {
        return samplesGiven;
    }

    public void setSamplesGiven(Map<String, Boolean> samplesGiven) {
        this.samplesGiven = samplesGiven;
    }

    public String getAccompaniedBy() {
        return accompaniedBy;
    }

    public void setAccompaniedBy(String accompaniedBy) {
        this.accompaniedBy = accompaniedBy;
    }

    public String getDoctorRemarks() {
        return doctorRemarks;
    }

    public void setDoctorRemarks(String doctorRemarks) {
        this.doctorRemarks = doctorRemarks;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }


    public String getDateKey() {
        return dateKey;
    }

    public void setDateKey(String dateKey) {
        this.dateKey = dateKey;
    }
}