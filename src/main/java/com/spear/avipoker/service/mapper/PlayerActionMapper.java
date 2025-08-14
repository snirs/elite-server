package com.spear.avipoker.service.mapper;

import com.spear.avipoker.domain.PlayerAction;
import com.spear.avipoker.domain.TableGame;
import com.spear.avipoker.service.dto.ActionInternalDTO;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class PlayerActionMapper {

    public PlayerAction toEntity(ActionInternalDTO dto, TableGame tableGame) {
        PlayerAction playerAction = new PlayerAction();

        if (dto.getId()!=null && dto.getId()>0) playerAction.setId((long) dto.getId());

        playerAction.setActionUuid(dto.getActionUuid());

        playerAction.setTableGame(tableGame);

        playerAction.setUserId( dto.getUserId());
        playerAction.setUserNickname(dto.getUserNickname());
        playerAction.setType(dto.getType());
        playerAction.setAmount(dto.getAmount());
        playerAction.setMessageType(dto.getMessageType());
        playerAction.setMessage(dto.getMessage());
        playerAction.setTableGameState(dto.getTableGameState());
        playerAction.setPublic(dto.isPublic());

        long lTime = dto.getDateTime();
//        DateFormat dateFormat = new SimpleDateFormat("yyyy-mm-dd hh:mm:ss");
//        String strDate = dateFormat.format(new Date(time));
//        playerAction.setDate(strDate);

      //  Instant instant = Instant.ofEpochSecond(lTime);
       // playerAction.setDate(ZonedDateTime.ofInstant(instant, ZoneOffset.UTC));

        ZonedDateTime zonedDateTime = ZonedDateTime.ofInstant(Instant.ofEpochMilli(lTime),
                ZoneId.systemDefault());
        playerAction.setDate(zonedDateTime);



        return playerAction;
    }


//    public ActionInternalDTO toDto(PlayerAction entity) {
//
//        ActionInternalDTO actionInternalDTO = new ActionInternalDTO();
//
//        actionInternalDTO.setId(entity.getId().intValue());
//
//        actionInternalDTO.
//
//        actionInternalDTO.setUserUuid(entity.getUserUuid());
//        actionInternalDTO.setUserNickname(entity.getUserNickname());
//        DateFormat dateFormat = new SimpleDateFormat("yyyy-mm-dd hh:mm:ss");
//        try {
//            actionInternalDTO.setDateTime(dateFormat.parse(entity.getDate()).getTime());
//        } catch (ParseException e) {
//            e.printStackTrace();
//        }
//        actionInternalDTO.setMessage(entity.getMessage());
//        actionInternalDTO.setMessageType(entity.getMessageType());
//        actionInternalDTO.setTableGameState(entity.getTableGameState());
//        actionInternalDTO.setAmount(entity.getAmount());
//        actionInternalDTO.setType(entity.getType());
//
//        return actionInternalDTO;
//    }

//
    public List<PlayerAction> toEntity(List<ActionInternalDTO> dtoList, TableGame tableGame) {
        List<PlayerAction> result = new ArrayList<>();
        for (ActionInternalDTO item: dtoList)
        {
            result.add(this.toEntity(item, tableGame));
        }
        return result;
    }

//
//    public List<ActionInternalDTO> toDto(List<PlayerAction> entityList) {
//        List<ActionInternalDTO> result = new ArrayList<>();
//        for (PlayerAction item: entityList)
//        {
//            result.add(this.toDto(item));
//        }
//        return result;
//    }
}
