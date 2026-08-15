package com.jitu.medicsbiocare.Model_Pack;

import java.io.Serializable;
import java.util.List;

public class Product implements Serializable {
    private String id;
    private String title;
    private String subtitle;
    private String type;
    private String image_url;
    private boolean is_available;
    private String description;

    private key_benefits key_benefits;

    public Product() {}

    public Product(String id, String title, String subtitle, String type, String image_url, boolean is_available, String description) {
        this.id = id;
        this.title = title;
        this.subtitle = subtitle;
        this.type = type;
        this.image_url = image_url;
        this.is_available = is_available;
        this.description = description;
    }


    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getImage_url() {
        return image_url;
    }

    public void setImage_url(String image_url) {
        this.image_url = image_url;
    }

    public boolean isIs_available() {
        return is_available;
    }

    public void setIs_available(boolean is_available) {
        this.is_available = is_available;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }


    public key_benefits getKey_benefits() {
        return key_benefits;
    }

    public void setKey_benefits(key_benefits key_benefits) {
        this.key_benefits = key_benefits;
    }
}