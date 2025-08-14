package com.spear.avipoker.security;

import com.spear.avipoker.domain.LoginErrorType;

public class LoginErrorInvalidPassword extends LoginError {

    private static final String INTERNAL_MESSAGE = "";

    public LoginErrorInvalidPassword() {
        super( LoginErrorType.INVALID_PASSWORD, INTERNAL_MESSAGE, false) ;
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