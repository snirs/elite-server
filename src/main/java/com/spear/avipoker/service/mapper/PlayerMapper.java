package com.spear.avipoker.service.mapper;

import com.spear.avipoker.domain.Player;
import com.spear.avipoker.domain.enumeration.PlayerType;
import com.spear.avipoker.domain.game.data.PlayerData;
import com.spear.avipoker.web.rest.util.JsonConverterUtil;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Created by Igor on 16/11/2020.
 */
public class PlayerMapper  {


    public Player toEntity(PlayerData dto) {
        Player player = new Player();
        JsonConverterUtil jsonConverter = new JsonConverterUtil();

        if (dto.getId()!=null && dto.getId()>0) player.setId((long) dto.getId());
        player.setUuid( dto.getUuid());
        player.setUser(dto.getUser().getUser());
        player.setType(dto.getType());
        player.setTotalBet(dto.getBetAmount());
        player.setWinAmount(dto.getWinAmount());
        player.setRoundBetAmount(dto.getRoundBetAmount());
        player.setRoundBetAmountBeforeLimit(dto.getRoundBetAmountBeforeLimit());
        player.setWinner(dto.isWinner());
       // player.setWinAmount(dto.getWinAmount());
        //player.setHandJson(jsonConverter.convertObjectToJson(dto.getHand()));
       // String hand = dto.getHand().stream().map(Object::toString).collect(Collectors.joining(","));
        player.setHand(dto.getHand().stream().map(Object::toString).collect(Collectors.joining(",")));
        player.setBestHandJson(jsonConverter.convertObjectToJson(dto.getBestHand()));
        player.setSeatNumber(dto.getSeatNumber());
        player.setAction(dto.getAction());
        player.setActionUuid(dto.getActionUuid());
        player.setActionAmount(dto.getActionAmount().longValue());
        player.setRole(dto.getRole());
        player.setHasPlayed(dto.isHasPlayed());
        player.setDealer(dto.isDealer());
        player.setActivePlayer(dto.isActivePlayer());
        player.setPrevActivePlayer(dto.isPrevActivePlayer());
        player.setHasCards(dto.isHasCards());
        player.setHasDiscardCard(dto.isHasDiscardCard());
        player.setDiscardedCard( dto.getDiscardedCard() );
        player.setLastActionTime(dto.getLastActionTime());
        player.setHasPaidToPlayNext(dto.isHasPaidToPlayNext());
        player.setHasPaidBigBlind(dto.isHasPaidBigBlind());
        if (dto.getAmountForCommission()!=null)
            player.setAmountForCommission(dto.getAmountForCommission());
        else
            player.setAmountForCommission(BigDecimal.ZERO);
        player.setGameStartAmount(dto.getGameStartAmount());

        player.setManager(dto.getUser().getUser().getUserManager().getManager());

        return player;
    }


    public PlayerData toDto(Player entity) {
        //treba napraviti i obrnuto
        return null;
    }


    public List<Player> toEntity(List<PlayerData> dtoList) {
        List<Player> result = new ArrayList<>();
        for (PlayerData item: dtoList)
        {
            result.add(this.toEntity(item));
        }
        return result;
    }


    public List<PlayerData> toDto(List<Player> entityList) {
        List<PlayerData> result = new ArrayList<>();
        for (Player item: entityList)
        {
            result.add(this.toDto(item));
        }
        return result;
    }
}


