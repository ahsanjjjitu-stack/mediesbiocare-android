package com.jitu.medicsbiocare.Model_Pack;

import java.io.Serializable;

public class UserModel implements Serializable {
    private String userId;
    private String userName;
    private String email;
    private String image_url;
    private String role;
    private long time;

    public UserModel() {}

    public UserModel(String userId, String userName, String email, String image_url, String role, long time) {
        this.userId = userId;
        this.userName = userName;
        this.email = email;
        this.image_url = image_url;
        this.role = role;
        this.time = time;
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getImage_url() { return image_url; }
    public void setImage_url(String image_url) { this.image_url = image_url; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public long getTime() { return time; }
    public void setTime(long time) { this.time = time; }

    @Override
    public String toString() {
        return userName;
    }
}
