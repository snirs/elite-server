package com.spear.avipoker.security;

import com.spear.avipoker.domain.LoginErrorType;

public class LoginErrorInvalidType extends   LoginError {

    private static final String INTERNAL_MESSAGE = "";

    public LoginErrorInvalidType() {
        super( LoginErrorType.INVALID_LOGIN_TYPE, INTERNAL_MESSAGE, false) ;
    }

    @Override
    public int getPriority() {
        return 100;
    }

    @Override
    public String getClientMessage() {
        return LoginError.DEFAULT_ERROR_MESSAGE;
    }


}
