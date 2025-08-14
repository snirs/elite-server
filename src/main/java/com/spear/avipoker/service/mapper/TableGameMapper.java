package com.spear.avipoker.service.mapper;

import com.spear.avipoker.domain.CasinoTable;
import com.spear.avipoker.domain.Player;
import com.spear.avipoker.domain.PlayerAction;
import com.spear.avipoker.domain.TableGame;
import com.spear.avipoker.domain.enumeration.PlayerType;
import com.spear.avipoker.domain.game.data.PlayerData;
import com.spear.avipoker.domain.game.data.PotData;
import com.spear.avipoker.service.dto.TableGameInternalDTO;
import com.spear.avipoker.web.rest.util.JsonConverterUtil;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;


/**
 * Created by Igor on 16/11/2020.
 */
public class TableGameMapper implements  EntityMapper<TableGameInternalDTO, TableGame> {


   // @Override
    public TableGame toEntity(TableGameInternalDTO dto) {

        JsonConverterUtil jsonConverter = new JsonConverterUtil();
        PlayerMapper playerMapper = new PlayerMapper();

        try {
        TableGame tableGame = new TableGame();
        tableGame.setId(dto.getId());
        tableGame.setUuid(dto.getUuid());
        tableGame.setInitDateTime(dto.getInitializedDateTime());
        tableGame.setDateTime(dto.getStartedDateTime());
        tableGame.setCasinoTable(dto.getCasinoTable());
        tableGame.setWeekNr(dto.getWeekNr());
        tableGame.setGame(dto.getGame());
        tableGame.setState(dto.getState());
       // tableGame.setDeckJson(jsonConverter.convertObjectToJson(dto.getDeck()));
        tableGame.setDeck(dto.getDeck().stream().map(Object::toString).collect(Collectors.joining(",")));
        tableGame.setDeckIndex( dto.getDeckIndex());

        //tableGame.setCommunityCardsJson(jsonConverter.convertObjectToJson( dto.getCommunityCards()));
        if (dto.getCommunityCards() != null && dto.getCommunityCards().size()>0) {
            tableGame.setCommunityCards(dto.getCommunityCards().stream().map(Object::toString).collect(Collectors.joining(",")));
        }
        if (dto.getSecondCommunityCards() != null && dto.getSecondCommunityCards().size()>0){
            tableGame.setSecondCommunityCards(dto.getSecondCommunityCards().stream().map(Object::toString).collect(Collectors.joining(",")));
        }
           // tableGame.setSecondCommunityCardsJson(jsonConverter.convertObjectToJson( dto.getSecondCommunityCards()));

        tableGame.setPotsJson( jsonConverter.convertObjectToJson(dto.getPots()));
        tableGame.setRoundPot( dto.getRoundPot());
        tableGame.setCurrentActivePlayerIndex( dto.getCurrentActivePlayerIndex());
        tableGame.setType(dto.getTableType());
        tableGame.setAmountForCommission( dto.getAmountForCommission());

        List<Player> activePlayers = playerMapper.toEntity(dto.getPlayers());
        List<Player> newPlayers = playerMapper.toEntity(dto.getNewPlayers()) ;
        List<Player> leftPlayers = playerMapper.toEntity(dto.getPlayersToLeave());
        List<Player> noFundsPlayers = playerMapper.toEntity(dto.getPlayersToLeave());

        List<Player> allPlayers = new ArrayList<>();
        allPlayers.addAll(activePlayers);
        allPlayers.addAll(newPlayers);
        allPlayers.addAll(leftPlayers);
        allPlayers.addAll(noFundsPlayers);
        tableGame.setPlayers(allPlayers);
        for (Player player: tableGame.getPlayers()){
            player.setTableGame(tableGame);
        }

        tableGame.setLastDealerSeatNum( dto.getLastDealerSeatNum());
        tableGame.setHandSize( dto.getHandSize());
        tableGame.setStateCounter( dto.getStateCounter());
        tableGame.setSmallBlind( dto.getSmallBlind());
        tableGame.setBigBlind( dto.getBigBlind());
        tableGame.setNumOfSeats( dto.getNumOfSeats());

        //ZA BRISANJE VEROVATNO PlayerActionMapper playerActionMapper = new PlayerActionMapper();

        BigDecimal totalPotValue = BigDecimal.ZERO;
        BigDecimal totalCommission = BigDecimal.ZERO;
        BigDecimal jackpotCommission = BigDecimal.ZERO;
        BigDecimal houseCommission = BigDecimal.ZERO;

        if(dto.getPots() !=null && dto.getPots().size() >0){
            for(int i = 0; i< dto.getPots().size(); i++){
                PotData potData = dto.getPots().get(i);
                totalPotValue = totalPotValue.add(potData.getValue());
               // totalCommission = totalCommission.add(potData.getHouseCommission());
                totalCommission = totalCommission.add(potData.getCommission());
                houseCommission = houseCommission.add(potData.getHouseCommission());
                jackpotCommission = jackpotCommission.add(potData.getJackpotCommission());
            }
        }

        tableGame.setTotalBet(totalPotValue);
        tableGame.setTotalCommission(totalCommission);
        tableGame.setHouseCommission(houseCommission);
        tableGame.setJackpotCommission(jackpotCommission);

        return tableGame;
        }
        catch (Exception ex) {
            throw ex;
        }

    }

    @Override
    public TableGameInternalDTO toDto(TableGame entity) {
        return null; //treba i ovo implementirati, za admin
    }

    @Override
    public List<TableGame> toEntity(List<TableGameInternalDTO> dtoList) {
        List<TableGame> result = new ArrayList<>();
        for (TableGameInternalDTO item: dtoList)
        {
            result.add(this.toEntity(item));
        }
        return result;
    }

    @Override
    public List<TableGameInternalDTO> toDto(List<TableGame> entityList) {
        List<TableGameInternalDTO> result = new ArrayList<>();
        for (TableGame item: entityList)
        {
            result.add(this.toDto(item));
        }
        return result;
    }
}

