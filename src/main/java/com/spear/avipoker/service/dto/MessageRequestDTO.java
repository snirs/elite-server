package com.spear.avipoker.service.dto;

public class MessageRequestDTO extends DefaultUserRequestDTO {
    private String message;

    public MessageRequestDTO(){

    }

    public MessageRequestDTO(String message){
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
