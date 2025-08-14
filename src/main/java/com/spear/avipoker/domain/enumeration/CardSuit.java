package com.spear.avipoker.domain.enumeration;

/**
 * Created by Igor on 3/3/19.
 */
public enum CardSuit {


    spade('♠'),
    diamond('♦'),
    club('♣'),
    heart('♥');

    private final char symbol;

    CardSuit(final char symbol) {
        this.symbol = symbol;
    }

    public char getSymbol() { return symbol; }

    public String toString() {
        return String.valueOf(symbol);
    }
}
