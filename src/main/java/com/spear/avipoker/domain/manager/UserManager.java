package com.spear.avipoker.domain.manager;

import com.spear.avipoker.domain.User;

import javax.persistence.*;
import java.util.List;

@Entity
public class UserManager {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "manager_id")
    private User manager;

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    private Integer weeklyStart;

    private String deviceId;

    private String ip;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getManager() {
        return manager;
    }

    public void setManager(User manager) {
        this.manager = manager;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Integer getWeeklyStart() {
        return weeklyStart;
    }

    public void setWeeklyStart(Integer weeklyStart) {
        this.weeklyStart = weeklyStart;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }


}
