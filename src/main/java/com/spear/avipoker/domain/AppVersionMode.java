package com.spear.avipoker.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.spear.avipoker.domain.enumeration.AppMode;

import javax.persistence.*;

@Entity
public class AppVersionMode {
    @Id
    @JsonIgnore
    public int id;

    @Column
    public int iosBuildNumber;

    @Column
    @Enumerated(EnumType.STRING)
    public AppMode appMode;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIosBuildNumber() {
        return iosBuildNumber;
    }

    public void setIosBuildNumber(int iosBuildNumber) {
        this.iosBuildNumber = iosBuildNumber;
    }

    public AppMode getAppMode() {
        return appMode;
    }

    public void setAppMode(AppMode appMode) {
        this.appMode = appMode;
    }
}
