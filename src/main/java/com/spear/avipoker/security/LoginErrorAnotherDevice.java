package com.spear.avipoker.security;

import com.spear.avipoker.domain.LoginErrorType;

public class LoginErrorAnotherDevice extends LoginError {

    private static final String CLIENT_MESSAGE = "Please logout from previous device or wait for 6h between switching devices";
    private static final String INTERNAL_MESSAGE = "Login attempt from another device";

    public LoginErrorAnotherDevice() {
        super( LoginErrorType.ANOTHER_DEVICE, INTERNAL_MESSAGE, true) ;
    }

    @Override
    public int getPriority() {
        return 30; //vraca smislenu poruku klijntu, ali ima manji prioritet od timeout poruke
    }

    @Override
    public String getClientMessage() {
        return CLIENT_MESSAGE;
    }


}
