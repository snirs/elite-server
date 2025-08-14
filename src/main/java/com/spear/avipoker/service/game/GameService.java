package com.spear.avipoker.service.game;


import com.spear.avipoker.domain.CasinoTable;
import com.spear.avipoker.domain.Game;
import com.spear.avipoker.domain.TableGame;
import com.spear.avipoker.service.dto.*;

import java.math.BigDecimal;
import java.util.List;

public interface GameService {


    TableGameInternalDTO getTableGame();

    void initGame(Game game);

    void setChannelName(String channelName);

    void setSmallAndBigBlind(int smallBlind, int bigBlind);

    void setNumOfSeats(int numOfSeats);

    void setTableType(String type);

    CasinoTable getCasinoTable();

    TableGameActionResultDTO joinGame(JoinGameRequestDTO data);

    TableGameActionResultDTO leaveGame();

    TableGameActionResultDTO payToPlayNext();

    TableGameActionResultDTO playerAction(UserActionDTO userActionDTO);

    boolean doubleAllIn(DoubleAllInDTO doubleAllInDTO);

    TableGameActionResultDTO getPlayerCards();

    Long playerPing();

    TableGameActionResultDTO discardCard(CardDiscardedDTO discardedDTO);

    String resetCasinoTable();

    TableGameActionResultDTO reserveSeat(JoinGameRequestDTO data);

    TableGameActionResultDTO onJoinTable();

    TableGameActionResultDTO getCurrentTableGameState();

    List<PlayerDTO> getActivePlayers();

    BigDecimal addChips(BuyInRequestDTO data);

    void sendMessage(MessageRequestDTO data);

}
