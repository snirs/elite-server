package com.spear.avipoker.security;

import com.spear.avipoker.domain.LoginErrorType;

public class LoginErrorInvalidUsername extends LoginError {

    private static final String INTERNAL_MESSAGE = "Unknown user";

    public LoginErrorInvalidUsername() {
        super( LoginErrorType.INVALID_USERNAME,INTERNAL_MESSAGE, false) ;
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