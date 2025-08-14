package com.spear.avipoker.domain.game.data;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.spear.avipoker.domain.User;
import com.spear.avipoker.domain.UserTableSession;
import com.spear.avipoker.web.rest.errors.BadRequestException;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

public class UserData {

    @JsonIgnore
    private User user; //koristi ga maper da doeli user antity objektu prilikom cuvanja u bazi
    private UUID uuid;
    private Integer avatarId;
    private String nickname;
    private String login;
    private String country;

    @JsonIgnore
    boolean fakePlayer;

    @JsonIgnore
    UserTableSession userTableSession;

    public UserData(User user, UserTableSession userTableSession){
        this.user = user;
        this.uuid = user.getUuid();
        this.avatarId = user.getAvatarId();
        this.country = user.getCountry();
        this.nickname = user.getNickname();
        this.userTableSession = userTableSession;
        this.login  = user.getLogin();

    }

    public UserTableSession getUserTableSession() {
        return userTableSession;
    }
//
    public void setUserTableSession(UserTableSession userTableSession) {
        this.userTableSession = userTableSession;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public BigDecimal getAmount() {
        //za fake usera
        if (userTableSession == null)
            return BigDecimal.ZERO;
        return  userTableSession.getCurrentBalance();
    }


    public void addAmount(BigDecimal amount){
        String nick = this.nickname;
        BigDecimal currentBalance = userTableSession.getCurrentBalance();
        BigDecimal newBalance = userTableSession.getCurrentBalance().add(amount);
        System.out.println("pozivam add amount za igraca " + this.nickname + "current amount: " + currentBalance + ", amount: " + amount);
        if (newBalance.compareTo(BigDecimal.ZERO) <0) throw new BadRequestException("User balance cannot be less than zero");

        userTableSession.setCurrentBalance(newBalance);
        //this.amount += amount;
    }


//    public Long getAmount() {
//        return  amount;
//    }
//
//    public void setAmount(Long amount) {
//        this.amount = amount;
//    }
//
//    public void addAmount(Long amount){
//        this.amount += amount;
//    }

    public Integer getAvatarId() {
        return avatarId;
    }

    public void setAvatarId(Integer avatarId) {
        this.avatarId = avatarId;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }
}
