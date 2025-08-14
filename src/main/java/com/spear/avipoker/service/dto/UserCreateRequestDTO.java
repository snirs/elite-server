package com.spear.avipoker.service.dto;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class UserCreateRequestDTO {

    @NotNull
    @Size(min = 3, max = 30)
    String login;

    @NotNull
    @Size(min = 6, max = 30)
    String password;

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
