package com.spear.avipoker.domain;

import com.spear.avipoker.domain.enumeration.LoginType;
import com.spear.avipoker.security.LoginError;

import javax.persistence.*;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
public class LoginAttempt {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    ZonedDateTime dateTime;

    @Column
    private String ip;

    @ManyToOne
    private User user;

    @Column
    private String username;



    @Column
    private String xid;

    @Column
    private String did;

    @Enumerated(EnumType.STRING)
    @Column
    private LoginType type;

    @Column
    private Boolean success;

    @Column
    private Boolean stringsValid;  //provera duzine username, pass

    @Column
    private Boolean usernameValid; //provera da li username postoji u bazi

    @Column
    private Boolean appSignatureValid;

    @Column
    private Boolean passwordValid;

    @Column
    private Boolean ipDiffUserValid;

    @Column
    private Boolean typeValid;

    @Column
    private Boolean timeoutValid;

    @Column
    private Boolean anotherDeviceValid;

    @Column
    private String errors;

    @Transient
    private List<LoginError> errorList;

    public LoginAttempt(){

    }

    public LoginAttempt(String username,  String ip, LoginType type, String xid, String did) {
        this.ip = ip;
        this.username = username;
        this.dateTime = ZonedDateTime.now();
        this.type = type;
        this.xid = xid;
        this.did = did;
    }

    public Boolean isValid(){

//        if (!stringsValid
//                || !usernameValid
//                || !appSignatureValid
//                || !passwordValid
//                || !ipDiffUserValid
//                || !timeoutValid
//                || !typeValid
//                || !anotherDeviceValid){
//            return false;
//        }
//        else {
//            return true;
//        }
        return     (stringsValid == null || stringsValid)
                && (usernameValid == null || usernameValid)
                && (appSignatureValid == null || appSignatureValid)
                && (passwordValid == null || passwordValid)
                && (ipDiffUserValid == null || ipDiffUserValid)
                && (timeoutValid == null || timeoutValid)
                && (typeValid == null || typeValid)
                && (anotherDeviceValid == null || anotherDeviceValid);
    }

    public void addError(LoginError loginError){
        if (errorList ==null){
            errorList = new ArrayList<>();
            errorList.add(loginError);
            errors = loginError.toString();
        }
        else {
            errorList.add(loginError);
            errors += ", " + loginError.toString();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ZonedDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(ZonedDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Boolean getSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public String getXid() {
        return xid;
    }

    public void setXid(String xid) {
        this.xid = xid;
    }

    public String getDid() {
        return did;
    }

    public void setDid(String did) {
        this.did = did;
    }

    public LoginType getType() {
        return type;
    }

    public void setType(LoginType type) {
        this.type = type;
    }

    public Boolean getStringsValid() {
        return stringsValid;
    }

    public void setStringsValid(Boolean stringsValid) {
        this.stringsValid = stringsValid;
    }

    public Boolean getUsernameValid() {
        return usernameValid;
    }

    public void setUsernameValid(Boolean usernameValid) {
        this.usernameValid = usernameValid;
    }

    public Boolean getAppSignatureValid() {
        return appSignatureValid;
    }

    public void setAppSignatureValid(Boolean appSignatureValid) {
        this.appSignatureValid = appSignatureValid;
    }


    public Boolean getPasswordValid() {
        return passwordValid;
    }

    public void setPasswordValid(Boolean passwordValid) {
        this.passwordValid = passwordValid;
    }

    public Boolean getTypeValid() {
        return typeValid;
    }

    public void setTypeValid(Boolean typeValid) {
        this.typeValid = typeValid;
    }

    public Boolean getTimeoutValid() {
        return timeoutValid;
    }

    public void setTimeoutValid(Boolean timeoutValid) {
        this.timeoutValid = timeoutValid;
    }

    public List<LoginError> getErrorList() {
        return errorList;
    }

    public void setErrors(String errors) {
        this.errors = errors;
    }

    public String getErrors() {
        return errors;
    }

    public Boolean getAnotherDeviceValid() {
        return anotherDeviceValid;
    }

    public void setAnotherDeviceValid(Boolean anotherDeviceValid) {
        this.anotherDeviceValid = anotherDeviceValid;
    }

    public Boolean getIpDiffUserValid() {
        return ipDiffUserValid;
    }

    public void setIpDiffUserValid(Boolean ipDiffUserValid) {
        this.ipDiffUserValid = ipDiffUserValid;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    //vrati klijetnu samo jednu gresku, po prioritetima
    public LoginError getTopPriorityError(){
        if (errorList == null) {
            return null;
        }
        else {
            Collections.sort(errorList);
            return errorList.get(0);
        }
    }
}
