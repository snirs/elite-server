package com.spear.avipoker.security;

import com.spear.avipoker.domain.LoginErrorType;

public class LoginErrorUnhandledException extends   LoginError {

    private static final String INTERNAL_MESSAGE = "Unhandled exception";

    public LoginErrorUnhandledException() {
        super(LoginErrorType.UNHANDLED_EXCEPTION, INTERNAL_MESSAGE, false);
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