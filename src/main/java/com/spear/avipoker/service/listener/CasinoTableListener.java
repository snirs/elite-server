package com.spear.avipoker.service.listener;

/**
 * Casino Table service event handling
 */
public interface CasinoTableListener {
    void onNrActivePlayersChanged(int tableId, int newNrActivePlayers);
}
