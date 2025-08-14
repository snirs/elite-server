package com.spear.avipoker.security;

import com.spear.avipoker.domain.LoginErrorType;

public class LoginErrorSameIpDiffUser extends LoginError {

    private static final String INTERNAL_MESSAGE = "The same ip is used by multiple users: ";
    private String clientMessage;

    public LoginErrorSameIpDiffUser(String clientMessage, String usersInfo) {
        super( LoginErrorType.SAME_IP_DIFF_USER,INTERNAL_MESSAGE + usersInfo, false) ;
        this.clientMessage = clientMessage;
    }

    @Override
    public int getPriority() {
        return 10;
    }

    @Override
    public String getClientMessage() {
        return clientMessage;
    }


}