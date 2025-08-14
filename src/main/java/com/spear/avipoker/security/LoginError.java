package com.spear.avipoker.security;

import com.spear.avipoker.domain.LoginErrorType;

public abstract class LoginError implements Comparable<LoginError> {

    protected static String DEFAULT_ERROR_MESSAGE = "Authentication error";

    private LoginErrorType type;

    private String internalMessage;

    private Boolean isPublicMessage;

    public LoginError(LoginErrorType type, String internalMessage,  Boolean isPublicMessage) {
        this.type = type;
        this.internalMessage = internalMessage;
        this.isPublicMessage = isPublicMessage;
    }

    public abstract int getPriority();

    public abstract String getClientMessage();

    @Override
    public int compareTo(LoginError other) {
        return this.getPriority() - other.getPriority();
    }


    public String getInternalMessage() {
        return internalMessage;
    }

    public void setInternalMessage(String internalMessage) {
        this.internalMessage = internalMessage;
    }

    public Boolean getPublicMessage() {
        return isPublicMessage;
    }

    public void setPublicMessage(Boolean publicMessage) {
        isPublicMessage = publicMessage;
    }

    public LoginErrorType getType() {
        return type;
    }

    public void setType(LoginErrorType type) {
        this.type = type;
    }

    @Override
    public String toString() {
        return   type + ": " + internalMessage ;
    }
}
