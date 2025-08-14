package com.spear.avipoker.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;

/**
 * Created by Igor on 07/01/2021.
 */
@Entity
public class AppVersionInfo {

    @Id
    @JsonIgnore
    public int id;

    @Column
    public int minAndroidBuildNumber;

    @Column
    public int minIosBuildNumber;

    public String minAndroidVersion;

    public String minIosVersion;

    public int getMinAndroidBuildNumber() {
        return minAndroidBuildNumber;
    }

    public void setMinAndroidBuildNumber(int minAndroidBuildNumber) {
        this.minAndroidBuildNumber = minAndroidBuildNumber;
    }

    public int getMinIosBuildNumber() {
        return minIosBuildNumber;
    }

    public void setMinIosBuildNumber(int minIosBuildNumber) {
        this.minIosBuildNumber = minIosBuildNumber;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMinAndroidVersion() {
        return minAndroidVersion;
    }

    public void setMinAndroidVersion(String minAndroidVersion) {
        this.minAndroidVersion = minAndroidVersion;
    }

    public String getMinIosVersion() {
        return minIosVersion;
    }

    public void setMinIosVersion(String minIosVersion) {
        this.minIosVersion = minIosVersion;
    }
}
