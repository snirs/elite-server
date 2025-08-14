package com.spear.avipoker.security;

import com.spear.avipoker.domain.LoginErrorType;

public class LoginErrorTimeout extends LoginError {

    private static final String INTERNAL_MESSAGE = ": ";
    private String clientMessage;

    public LoginErrorTimeout(String clientMessage, String timeoutInfo) {
        super( LoginErrorType.TIMEOUT, INTERNAL_MESSAGE + timeoutInfo , false) ;
        this.clientMessage = clientMessage;
    }

    @Override
    public int getPriority() {
        return 20; //ova vrsta greske ima visoki prioritet (osim ako nije isti ip za vise usera) i uvek se vraca klijentu!!!
    }

    @Override
    public String getClientMessage() {
        return clientMessage;
    }


}
