package com.spear.avipoker.security;

import com.spear.avipoker.domain.LoginErrorType;

public class LoginErrorInvalidAppSignature extends LoginError {

    private static final String INTERNAL_MESSAGE = "Invalid app signature";

    public LoginErrorInvalidAppSignature() {
        super( LoginErrorType.INVALID_APP_SIGNATURE, INTERNAL_MESSAGE, false) ;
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
