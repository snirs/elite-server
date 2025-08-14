package com.spear.avipoker.service.dto;

import com.spear.avipoker.domain.enumeration.MessageType;

/**
 * Created by Igor on 09/12/2020.
 */
public class ChatMessageDTO {

    private MessageType type;
    private String userUuid;
    private String userNickname;
    private String message;

    public static ChatMessageDTO fromActionInternal(ActionInternalDTO actionInternalDTO)
    {
        ChatMessageDTO chatMessageDTO = new ChatMessageDTO();
        chatMessageDTO.setType(actionInternalDTO.getMessageType());
        if (actionInternalDTO.getUserUuid()!=null) {
            chatMessageDTO.setUserUuid(actionInternalDTO.getUserUuid().toString());
        }
        chatMessageDTO.setUserNickname(actionInternalDTO.getUserNickname());
        chatMessageDTO.setMessage(actionInternalDTO.getMessage());
        return chatMessageDTO;
    }
    public MessageType getType() {
        return type;
    }

    public void setType(MessageType type) {
        this.type = type;
    }

    public String getUserUuid() {
        return userUuid;
    }

    public void setUserUuid(String userUuid) {
        this.userUuid = userUuid;
    }

    public String getUserNickname() {
        return userNickname;
    }

    public void setUserNickname(String userNickname) {
        this.userNickname = userNickname;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
