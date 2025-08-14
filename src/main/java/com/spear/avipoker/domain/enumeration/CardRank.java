package com.spear.avipoker.domain.enumeration;

/**
 * Created by Igor on 3/4/19.
 */
public enum CardRank {

    two("2"),
    three("3"),
    four("4"),
    five("5"),
    six("6"),
    seven("7"),
    eight("8"),
    nine("9"),
    ten("10"),
    jack("j"),
    queen("q"),
    king("k"),
    ace("a");

    private final String symbol;

    private CardRank(final String symbol) {
        this.symbol = symbol;
    }

    public String getSymbol() { return symbol; }

    public String toString() {
        return symbol;
    }
}


