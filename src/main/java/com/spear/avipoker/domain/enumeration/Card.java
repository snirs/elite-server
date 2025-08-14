package com.spear.avipoker.domain.enumeration;

import java.util.Dictionary;
import java.util.HashMap;

public enum Card {

    two_of_diamonds(0,CardRank.two, CardSuit.diamond),
    two_of_hearts(1,CardRank.two, CardSuit.heart),
    two_of_spades(2,CardRank.two, CardSuit.spade),
    two_of_clubs(3,CardRank.two, CardSuit.club),

    three_of_diamonds(4,CardRank.three, CardSuit.diamond),
    three_of_hearts(5,CardRank.three, CardSuit.heart),
    three_of_spades(6,CardRank.three, CardSuit.spade),
    three_of_clubs(7,CardRank.three, CardSuit.club),

    four_of_diamonds(8,CardRank.four, CardSuit.diamond),
    four_of_hearts(9,CardRank.four, CardSuit.heart),
    four_of_spades(10,CardRank.four, CardSuit.spade),
    four_of_clubs(11,CardRank.four, CardSuit.club),

    five_of_diamonds(12,CardRank.five, CardSuit.diamond),
    five_of_hearts(13,CardRank.five, CardSuit.heart),
    five_of_spades(14,CardRank.five, CardSuit.spade),
    five_of_clubs(15,CardRank.five, CardSuit.club),

    six_of_diamonds(16,CardRank.six, CardSuit.diamond),
    six_of_hearts(17,CardRank.six, CardSuit.heart),
    six_of_spades(18,CardRank.six, CardSuit.spade),
    six_of_clubs(19,CardRank.six, CardSuit.club),

    seven_of_diamonds(20,CardRank.seven, CardSuit.diamond),
    seven_of_hearts(21,CardRank.seven, CardSuit.heart),
    seven_of_spades(22,CardRank.seven, CardSuit.spade),
    seven_of_clubs(23,CardRank.seven, CardSuit.club),

    eight_of_diamonds(24,CardRank.eight, CardSuit.diamond),
    eight_of_hearts(25,CardRank.eight, CardSuit.heart),
    eight_of_spades(26,CardRank.eight, CardSuit.spade),
    eight_of_clubs(27,CardRank.eight, CardSuit.club),

    nine_of_diamonds(28,CardRank.nine, CardSuit.diamond),
    nine_of_hearts(29,CardRank.nine, CardSuit.heart),
    nine_of_spades(30,CardRank.nine, CardSuit.spade),
    nine_of_clubs(31,CardRank.nine, CardSuit.club),

    ten_of_diamonds(32,CardRank.ten, CardSuit.diamond),
    ten_of_hearts(33,CardRank.ten, CardSuit.heart),
    ten_of_spades(34,CardRank.ten, CardSuit.spade),
    ten_of_clubs(35,CardRank.ten, CardSuit.club),

    jack_of_diamonds(36,CardRank.jack, CardSuit.diamond),
    jack_of_hearts(37,CardRank.jack, CardSuit.heart),
    jack_of_spades(38,CardRank.jack, CardSuit.spade),
    jack_of_clubs(39,CardRank.jack, CardSuit.club),

    queen_of_diamonds(40,CardRank.queen, CardSuit.diamond),
    queen_of_hearts(41,CardRank.queen, CardSuit.heart),
    queen_of_spades(42,CardRank.queen, CardSuit.spade),
    queen_of_clubs(43,CardRank.queen, CardSuit.club),

    king_of_diamonds(44,CardRank.king, CardSuit.diamond),
    king_of_hearts(45,CardRank.king, CardSuit.heart),
    king_of_spades(46,CardRank.king, CardSuit.spade),
    king_of_clubs(47,CardRank.king, CardSuit.club),

    ace_of_diamonds(48,CardRank.ace, CardSuit.diamond),
    ace_of_hearts(49,CardRank.ace, CardSuit.heart),
    ace_of_spades(50,CardRank.ace, CardSuit.spade),
    ace_of_clubs(51,CardRank.ace, CardSuit.club);

    private final Integer id;

    private final CardRank rank;

    private final CardSuit suit;

    private Card(final int id, CardRank rank, CardSuit suit) {
        this.id = id;
        this.rank = rank;
        this.suit = suit;
    }

    public Integer getId() {
        return id;
    }

    public CardRank getRank() {
        return rank;
    }

    public CardSuit getSuit() {
        return suit;
    }

    public String toString() {
        return rank.toString() + suit.toString();
    }


    public String getFullName() {
        if (this.suit.equals(CardSuit.club))
             return rank.name() + " of clubs ";
        if (this.suit.equals(CardSuit.spade))
             return rank.name() + " of spades ";
        if (this.suit.equals(CardSuit.diamond))
             return rank.name() + " of diamonds ";
        if (this.suit.equals(CardSuit.heart))
             return rank.name() + " of hearts ";
        return "";
    }

    private static HashMap<Integer, Card> dict = new HashMap<Integer, Card>();

    public static Card getById(int id) {

        if (dict.size() == 0) {
            for (Card card : values()) {
                dict.put(card.id, card);
            }
        }
        if (dict.containsKey(id))
            return dict.get(id);
        else
            return null;
    }
}
