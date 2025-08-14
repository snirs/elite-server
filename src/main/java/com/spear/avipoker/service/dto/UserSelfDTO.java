package com.spear.avipoker.service.dto;

import com.spear.avipoker.domain.AppVersionInfo;
import com.spear.avipoker.domain.User;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Created by Igor on 28/11/2020.
 */
public class UserSelfDTO {


    private Long id;

    private UUID uuid = UUID.randomUUID();

    private String login;

    private String nickname;

    private BigDecimal balance;

    private Integer avatarId;

    private String country;

    private AppVersionInfo appVersionInfo;

    //daily award za apple usera
    private int a;

    public UserSelfDTO(User user, BigDecimal balance, AppVersionInfo appVersionInfo, AwardDTO awardDTO) {
        this.id = user.getId();
        this.uuid = user.getUuid();
        this.login = user.getLogin();
        this.nickname = user.getNickname();
        this.balance = balance;
        this.avatarId = user.getAvatarId();
        this.country = user.getCountry();
        this.appVersionInfo = appVersionInfo;
        if (awardDTO!=null){
            this.a = awardDTO.getAmount();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public Integer getAvatarId() {
        return avatarId;
    }

    public void setAvatarId(Integer avatarId) {
        this.avatarId = avatarId;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public AppVersionInfo getAppVersionInfo() {
        return appVersionInfo;
    }

    public void setAppVersionInfo(AppVersionInfo appVersionInfo) {
        this.appVersionInfo = appVersionInfo;
    }

    public int getA() {
        return a;
    }

    public void setA(int a) {
        this.a = a;
    }
}
