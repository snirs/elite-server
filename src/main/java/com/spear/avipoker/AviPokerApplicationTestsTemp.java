package com.spear.avipoker;


import com.spear.avipoker.domain.enumeration.Card;
import com.spear.avipoker.service.game.holdem.HandRanking;

import java.util.ArrayList;

public class AviPokerApplicationTestsTemp {


    public static void print(String expectation, ArrayList<Card> cards, HandRanking ranking)
    {
        System.out.print("cards: ");
        for(Card card: cards){
            System.out.print(card.toString() + ", ");
        }
        System.out.println();
        System.out.println("Expectation: " + expectation + ", Hand ranking: " + ranking.getRank().toString() );
    }

	public static void testHandRanking()
    {

        ArrayList<Card> cards = new ArrayList<>();
        cards.add(Card.ace_of_clubs);
        cards.add(Card.queen_of_spades);
        cards.add(Card.nine_of_clubs);
        cards.add(Card.six_of_clubs);
        cards.add(Card.five_of_clubs);
        cards.add(Card.four_of_clubs);
        cards.add(Card.two_of_clubs);

        HandRanking result = HandRanking.evaluate(cards);

        print("FLUSH", cards, result);



        cards = new ArrayList<>();
        cards.add(Card.six_of_clubs);
        cards.add(Card.five_of_clubs);
        cards.add(Card.four_of_clubs);
        cards.add(Card.three_of_clubs);
        cards.add(Card.ace_of_clubs);
        cards.add(Card.nine_of_hearts);
        cards.add(Card.queen_of_diamonds);
        result = HandRanking.evaluate(cards);
        print("FLUSH", cards, result);

        //5,4,3,2,1 straith flush!!!
        cards = new ArrayList<>();
        cards.add(Card.five_of_clubs);
        cards.add(Card.four_of_clubs);
        cards.add(Card.three_of_clubs);
        cards.add(Card.two_of_clubs);
        cards.add(Card.ace_of_clubs);
        cards.add(Card.nine_of_hearts);
        cards.add(Card.queen_of_diamonds);
        result = HandRanking.evaluate(cards);
        print("STRAIGHT FLUSH", cards, result);

        //6,5,4,2,1 razlicitih znakova, ne bi smelo da vraca straight!!!
        cards = new ArrayList<>();
        cards.add(Card.seven_of_clubs);
        cards.add(Card.six_of_clubs);
        cards.add(Card.five_of_clubs);
        cards.add(Card.four_of_clubs);
        cards.add(Card.eight_of_hearts);
        cards.add(Card.two_of_clubs);
        cards.add(Card.ace_of_clubs);
        print("STRAIGHT FLUSH", cards, result);

        result = HandRanking.evaluate(cards);
        print("FLUSH", cards, result);



        cards = new ArrayList<>();
        cards.add(Card.ace_of_clubs);
        cards.add(Card.king_of_diamonds);
        cards.add(Card.queen_of_clubs);
        cards.add(Card.ten_of_clubs);
        cards.add(Card.jack_of_clubs);
        cards.add(Card.six_of_hearts);
        cards.add(Card.queen_of_spades);
        result = HandRanking.evaluate(cards);
        print("STRAIGHT", cards, result);


        cards = new ArrayList<>();
        cards.add(Card.ace_of_hearts);
        cards.add(Card.king_of_hearts);
        cards.add(Card.queen_of_hearts);
        cards.add(Card.jack_of_hearts);
        cards.add(Card.ten_of_hearts);
        cards.add(Card.nine_of_hearts);
        cards.add(Card.eight_of_hearts);
        result = HandRanking.evaluate(cards);
        print("STRAIGHT FLUSH", cards, result);


        cards = new ArrayList<>();
        cards.add(Card.ace_of_hearts);

        cards.add(Card.queen_of_hearts);
        cards.add(Card.jack_of_hearts);
        cards.add(Card.ten_of_hearts);
        cards.add(Card.nine_of_hearts);
        cards.add(Card.seven_of_spades);
        cards.add(Card.seven_of_diamonds);
        result = HandRanking.evaluate(cards);
        print("PAIR", cards, result);

        System.out.println("gotovo");
    }

}
