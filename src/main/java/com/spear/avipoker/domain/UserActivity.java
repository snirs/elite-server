package com.spear.avipoker.domain;

import javax.persistence.*;
import java.time.ZonedDateTime;

@Entity
public class UserActivity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User user;

    @Column
    private String currentDeviceId;

    @Column
    private ZonedDateTime loginClientDateTime;

    @Column
    private ZonedDateTime loginServerDateTime;

    @Column
    private ZonedDateTime lastActivityClientDateTime;//ne dobijamo uvek, nekada server sam loguje aktiviti

    @Column
    private ZonedDateTime lastActivityServerDateTime;

    @Column
    private Integer xorDecryptErrorCount;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getCurrentDeviceId() {
        return currentDeviceId;
    }

    public void setCurrentDeviceId(String currentDeviceId) {
        this.currentDeviceId = currentDeviceId;
    }

    public ZonedDateTime getLoginClientDateTime() {
        return loginClientDateTime;
    }

    public void setLoginClientDateTime(ZonedDateTime loginClientDateTime) {
        this.loginClientDateTime = loginClientDateTime;
    }

    public ZonedDateTime getLoginServerDateTime() {
        return loginServerDateTime;
    }

    public void setLoginServerDateTime(ZonedDateTime loginServerDateTime) {
        this.loginServerDateTime = loginServerDateTime;
    }

    public ZonedDateTime getLastActivityClientDateTime() {
        return lastActivityClientDateTime;
    }

    public void setLastActivityClientDateTime(ZonedDateTime lastActivityClientDateTime) {
        this.lastActivityClientDateTime = lastActivityClientDateTime;
    }

    public ZonedDateTime getLastActivityServerDateTime() {
        return lastActivityServerDateTime;
    }

    public void setLastActivityServerDateTime(ZonedDateTime lastActivityServerDateTime) {
        this.lastActivityServerDateTime = lastActivityServerDateTime;
    }

    public Integer getXorDecryptErrorCount() {
        return xorDecryptErrorCount;
    }

    public void setXorDecryptErrorCount(Integer xorDecryptErrorCount) {
        this.xorDecryptErrorCount = xorDecryptErrorCount;
    }
}
