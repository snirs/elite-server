package com.spear.avipoker.security;

import com.spear.avipoker.domain.LoginErrorType;

public class LoginErrorInvalidStrings extends LoginError {

    private static final String INTERNAL_MESSAGE = "Username or password too short or null";

    public LoginErrorInvalidStrings() {
        super( LoginErrorType.INVALID_STRINGS, INTERNAL_MESSAGE, false) ;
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
