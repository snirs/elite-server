package com.spear.avipoker.service.dto;

/**
 * Created by Igor on 1/21/20.
 */
public class EncryptedResponseDTO {
    private String data;

    public EncryptedResponseDTO(String data) {
        this.data = data;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }
}
