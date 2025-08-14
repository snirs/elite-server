package com.spear.avipoker.service.game.holdem;

import com.spear.avipoker.domain.enumeration.Card;
import com.spear.avipoker.domain.enumeration.CardRank;
import com.spear.avipoker.domain.enumeration.CardSuit;
import com.spear.avipoker.domain.enumeration.Ranking;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class HandRanking implements Comparable<HandRanking> {

	private Ranking rank;
	private CardSuit flushSuit;
	private ArrayList<CardRank> highCardsRanks;
	private ArrayList<Card> cardsEvaluated;


	public HandRanking(Ranking rank) {
		this.rank = rank;
		highCardsRanks = new ArrayList<CardRank>();
	}


	public Ranking getRank() {
		return rank;
	}

	public CardSuit getFlushSuit() {
		return flushSuit;
	}

	public void setFlushSuit(CardSuit flushSuit) {
		this.flushSuit = flushSuit;
	}

	public ArrayList<CardRank> getHighCardsRanks() {
		return highCardsRanks;
	}

	public CardRank getHighCardRank(int index) {
		return highCardsRanks.get(index);
	}



	public void addHighCard(CardRank rank) {
		highCardsRanks.add(rank);
	}

	public ArrayList<Card> getCardsEvaluated() {
		return cardsEvaluated;
	}

	public void setCardsEvaluated(ArrayList<Card> cardsEvaluated) {
		this.cardsEvaluated = cardsEvaluated;
	}

	public static HandRanking evaluate(ArrayList<Card> array) {
		HandRanking ranking;

		ArrayList<Card> cards 		= array;
        Collections.sort(cards, Collections.reverseOrder());

		ArrayList<Card> clubCards 		= new ArrayList<Card>();
		ArrayList<Card> diamondCards 	= new ArrayList<Card>();
		ArrayList<Card> heartCards 		= new ArrayList<Card>();
        ArrayList<Card> spadeCards 		= new ArrayList<Card>();

        for (Card c : cards) {
            if (c.getSuit() == CardSuit.club)
            	clubCards.add(c);
            else if (c.getSuit() == CardSuit.diamond)
            	diamondCards.add(c);
            else if (c.getSuit() == CardSuit.heart)
            	heartCards.add(c);
            else if (c.getSuit() == CardSuit.spade)
            	spadeCards.add(c);
        }

        
        
        boolean clubFlush = false;
        boolean diamondFlush = false;
        boolean heartFlush = false;
        boolean spadeFlush = false;
        ArrayList<Card> flushCards 		= null;

        CardSuit flushSuit = null;

        int cardsCount = cards.size();


		if(cardsCount >= 5) {
			// Look for straight flush
			if (clubCards.size() >= 5) {
				clubFlush = true;
				flushCards = clubCards;
				flushSuit = CardSuit.club;
			}
			else if (diamondCards.size() >= 5) {
				diamondFlush = true;
				flushCards = diamondCards;
				flushSuit = CardSuit.diamond;
			}
			else if (heartCards.size() >= 5) {
				heartFlush = true;
				flushCards = heartCards;
				flushSuit = CardSuit.heart;
			}
			else if (spadeCards.size() >= 5) {
				spadeFlush = true;
				flushCards = spadeCards;
				flushSuit = CardSuit.spade;
			}

			if(flushCards != null) {
				ArrayList<CardRank> straightCards = new ArrayList<CardRank>();

				CardRank r = flushCards.get(0).getRank();
				int straightCount = 1;
				straightCards.add(r);

				for(int i = 1; i < flushCards.size(); i++) {
					int cmp = r.compareTo(flushCards.get(i).getRank());
//					if(straightCount == 3) {
//						Card lowestCard = flushCards.get(i);
//						Card highestCard = flushCards.get(0);
//
//						if(highestCard.getRank().ordinal() == CardRank.ace.ordinal() && lowestCard.getRank().ordinal() == CardRank.two.ordinal()) {
//							ranking = new HandRanking(Ranking.STRAIGHT_FLUSH);
//							ranking.setCardsEvaluated(cards);
//							for(CardRank cr : straightCards) {
//								ranking.addHighCard(cr);
//							}
//							ranking.addHighCard(lowestCard.getRank());
//							ranking.addHighCard(highestCard.getRank());
//							return ranking;
//						}
//					}
					if(cmp != 1) {
						straightCards = new ArrayList<CardRank>();
						straightCount = 0;
					}

					r = flushCards.get(i).getRank();
					straightCount++;
					straightCards.add(r);

					if(straightCount == 4) {
						Card lowestCard = flushCards.get(i);
						Card highestCard = flushCards.get(0);

						if(highestCard.getRank().ordinal() == CardRank.ace.ordinal() && lowestCard.getRank().ordinal() == CardRank.two.ordinal()) {
							ranking = new HandRanking(Ranking.STRAIGHT_FLUSH);
							ranking.setFlushSuit(flushSuit);
							ranking.setCardsEvaluated(cards);
							for(CardRank cr : straightCards) {
								ranking.addHighCard(cr);
							}
							//ranking.addHighCard(lowestCard.getRank());
							ranking.addHighCard(highestCard.getRank());
							return ranking;
						}
					}

					if(straightCount == 5) {
						ranking = new HandRanking(Ranking.STRAIGHT_FLUSH);
						ranking.setCardsEvaluated(cards);
						ranking.setFlushSuit(flushSuit);
						for(CardRank cr : straightCards) {
							ranking.addHighCard(cr);
						}
						return ranking;
					}
				}
			}
		}


		if(cardsCount >= 4) {
			// Look for four of a kind
			HashMap<Integer, Integer> rankCounts = new HashMap<Integer, Integer>();

			for(int i = 0; i < cardsCount; i++) {
				Integer cardRankInt = new Integer(array.get(i).getRank().ordinal());
				Integer count = rankCounts.get(cardRankInt);

				if(count == null) 
					count = new Integer(1);
				else
					count += 1;

				rankCounts.put(cardRankInt, count);
			}

			

			for (Map.Entry<Integer, Integer> entry : rankCounts.entrySet())
			{
				if(entry.getValue() == 4) {
					//CardRank quadsRank = new CardRank(entry.getKey());
					CardRank quadsRank = CardRank.values()[entry.getKey()];
					ranking = new HandRanking(Ranking.QUADS);
					ranking.setCardsEvaluated(cards);
					ranking.addHighCard(quadsRank);
					for(Card c : cards) {
						CardRank cr = c.getRank();
						if(!cr.equals(quadsRank) && !cr.equals(quadsRank)) {
							ranking.addHighCard(cr);
							break;
						}
					}

					return ranking;
				}
			}
		}

		if(cardsCount >= 5) {
			// Look for full house
			ArrayList<CardRank> pairRanks 		= new ArrayList<CardRank>();
			ArrayList<CardRank> tripRanks 		= new ArrayList<CardRank>();

			boolean foundTrips = false;
			boolean foundPair = false;
			for(int i = 0; i < cardsCount; i++) {
				for(int j = i + 1; j < cardsCount; j++) {
					//boolean foundTrips = false;    igor fix
					for(int k = j + 1; k < cardsCount; k++) {
						//igor fix, nije radilo kada ima dva puta po tri iste. udje dva puta u donje dve komande i onda ispod ne nadje par
						if(!foundTrips && array.get(i).getRank().equals(array.get(j).getRank()) &&
								array.get(i).getRank().equals(array.get(k).getRank()) &&
							!tripRanks.contains(array.get(i).getRank())) {



								tripRanks.add(array.get(i).getRank());
								foundTrips = true;
								break;



						}
					}

					//igor fix
					if(!foundPair && array.get(i).getRank().equals(array.get(j).getRank()) && !pairRanks.contains(array.get(i).getRank()) && !tripRanks.contains(array.get(i).getRank())) {
						pairRanks.add(array.get(i).getRank());
						foundPair = true;
					}

					if (foundTrips && foundPair)
						break;
				}
				if (foundTrips && foundPair)
					break;
			}

			if(pairRanks.size() > 0 && tripRanks.size() > 0) {
				Collections.sort(pairRanks);

				ranking = new HandRanking(Ranking.FULL_HOUSE);
				ranking.setCardsEvaluated(cards);
				ranking.addHighCard(tripRanks.get(0));
				ranking.addHighCard(pairRanks.get(0));
				return ranking;
			}


			// Look for flush
			if (clubFlush) 			flushCards = clubCards;
			else if (diamondFlush) 	flushCards = diamondCards;
			else if (heartFlush) 	flushCards = heartCards;
			else if (spadeFlush) 	flushCards = spadeCards;

			if(flushCards != null) {
				ranking = new HandRanking(Ranking.FLUSH);
				ranking.setFlushSuit(flushSuit);
				ranking.setCardsEvaluated(cards);
				for (int flush = 0; flush < 5; flush++)
					ranking.addHighCard(flushCards.get(flush).getRank());
				return ranking;
			}


			// Look for straight
			for(int i = 0; i < cardsCount - 3; i++) {
				CardRank r = cards.get(i).getRank();
				int straightCount = 0;

				ArrayList<CardRank> straightCards = new ArrayList<CardRank>();
				straightCards.add(r);

				for(int j = i + 1; j < cards.size(); j++) {
					CardRank r2 = cards.get(j).getRank();
					int cmp = r.compareTo(r2);

					if(cmp == 0)
						continue;
					else if(cmp != 1)
						break;
					

					r = cards.get(j).getRank();
					straightCards.add(r);


					straightCount++;
					if(straightCount == 4) {
						ranking = new HandRanking(Ranking.STRAIGHT);
						ranking.setCardsEvaluated(cards);
						for(CardRank cr : straightCards) {
							ranking.addHighCard(cr);
						}
						return ranking;
					}

					if(straightCount == 3 /*&& i+1 == cardsCount - 3*/) {
						Card lowestCard = cards.get(j);
						Card highestCard = cards.get(0);
						if(highestCard.getRank() == CardRank.ace && lowestCard.getRank() == CardRank.two) {
							ranking = new HandRanking(Ranking.STRAIGHT);
							ranking.setCardsEvaluated(cards);
							for(CardRank cr : straightCards) {
								ranking.addHighCard(cr);
							}
							ranking.addHighCard(highestCard.getRank());
							return ranking;
						}
					}
				}


			}
		}



		if(cardsCount >= 3) {
			// Look for three of a kind
			ArrayList<CardRank> tripRanks 		= new ArrayList<CardRank>();
			boolean tripsFound = false;
			for(int i = 0; i < cardsCount; i++) {
				for(int j = i + 1; j < cardsCount; j++) {
					for(int k = j + 1; k < cardsCount; k++) {
						if(array.get(i).getRank().equals(array.get(j).getRank()) &&
							array.get(i).getRank().equals(array.get(k).getRank()) &&
							!tripRanks.contains(array.get(i).getRank())) {

							tripRanks.add(array.get(i).getRank());
							i = j = k = cardsCount;
							tripsFound = true;
							break;
						}
					}
					if (tripsFound) break;
				}
				if (tripsFound) break;
			}

			if(tripRanks.size() > 0) {
				ranking = new HandRanking(Ranking.TRIPS);
				ranking.setCardsEvaluated(cards);
				ranking.addHighCard(tripRanks.get(0));

				int maxCnt = 2;
				for(Card c : cards) {
					CardRank cr = c.getRank();
					if(!cr.equals(tripRanks.get(0))) {
						ranking.addHighCard(cr);
						maxCnt--;

						if(maxCnt == 0)		break;
					}
				}


				return ranking;
			}
		}



		if(cardsCount >= 4) {
			// Look for two pairs
			ArrayList<CardRank> pairRanks 		= new ArrayList<CardRank>();
			boolean found = false;
			for(int i = 0; i < cardsCount; i++) {
				for(int j = i + 1; j < cardsCount; j++) {
					if(array.get(i).getRank().equals(array.get(j).getRank()) && !pairRanks.contains(array.get(i).getRank())) {
						pairRanks.add(array.get(i).getRank());

						//igor fix - moguce je da ima 3 para (6 od 7 karata), u tom slucaju donji if ne radi
						if (pairRanks.size() == 2)
						{
							found = true;
							break;
						}
					}
				}
				if (found)
				{
					break;
				}
			}

			if(pairRanks.size() == 2) {
				Collections.sort(pairRanks);

				ranking = new HandRanking(Ranking.TWO_PAIRS);
				ranking.setCardsEvaluated(cards);
				if(pairRanks.get(0).compareTo(pairRanks.get(1))>0){
					ranking.addHighCard(pairRanks.get(0));
					ranking.addHighCard(pairRanks.get(1));
				}else {
					ranking.addHighCard(pairRanks.get(1));
					ranking.addHighCard(pairRanks.get(0));
				}

				for(Card c : cards) {
					CardRank cr = c.getRank();
					if(!cr.equals(pairRanks.get(0)) && !cr.equals(pairRanks.get(1))) {
						ranking.addHighCard(cr);
						break;
					}
				}
				return ranking;
			}
		}

		
		// Look for a pair
		for(int i = 0; i < cardsCount; i++) {
			for(int j = i + 1; j < cardsCount; j++) {
				if(array.get(i).getRank().equals(array.get(j).getRank())) {
					ranking = new HandRanking(Ranking.PAIR);
					ranking.setCardsEvaluated(cards);
					ranking.addHighCard(array.get(i).getRank());

					int maxCnt = 3;
					for(Card c : cards) {
						CardRank cr = c.getRank();
						if(!cr.equals(array.get(i).getRank())) {
							ranking.addHighCard(cr);
							maxCnt--;

							if(maxCnt == 0)		break;
						}
					}


					return ranking;
				}
			}
		}



		// Highcard
		ranking = new HandRanking(Ranking.HIGH_CARD);
		ranking.setCardsEvaluated(cards);
		for(int i = 0; i < cardsCount && i < 5; i++) {
			ranking.addHighCard(cards.get(i).getRank());
		}

		return ranking;
	}


	@Override
	public int compareTo(HandRanking hr) {
		int cmp = this.rank.compareTo(hr.getRank());
		if(cmp == 0) {
			ArrayList<CardRank> highCards = hr.getHighCardsRanks();
			int size1 = this.highCardsRanks.size();
			int size2 = highCards.size();

			if(size1 == size2) {
				for(int i = 0; i < size1; i++) {
					int cmpHighCards = this.highCardsRanks.get(i).compareTo(highCards.get(i));
					if(cmpHighCards != 0) return cmpHighCards; //igor obrnuo sam znak u minus
				}
			}
			else {
				return size1 - size2;
			}
		}
		return cmp;  //igor obrnuo sam i ovde
	}

	@Override
	public String toString() {
		String str = "";

		if(rank == Ranking.HIGH_CARD) 			str = "High card";
		else if(rank == Ranking.PAIR) 			str = "Pair";
		else if(rank == Ranking.TWO_PAIRS) 		str = "Two pairs";
		else if(rank == Ranking.TRIPS) 			str = "Three of a kind";
		else if(rank == Ranking.STRAIGHT) 		str = "Straight";
		else if(rank == Ranking.FLUSH) 			str = "Flush";
		else if(rank == Ranking.FULL_HOUSE) 	str = "Full house";
		else if(rank == Ranking.QUADS) 			str = "Four of a kind";
		else if(rank == Ranking.STRAIGHT_FLUSH) str = "Straight flush";


		String highCards = "";
		if(rank == Ranking.HIGH_CARD || rank == Ranking.STRAIGHT || rank == Ranking.FLUSH || rank == Ranking.STRAIGHT_FLUSH) {
			for(CardRank cr : highCardsRanks) {
				if(!highCards.isEmpty())
					highCards += ",";

				highCards += cr.toString();
			}
		}
		else if(rank == Ranking.PAIR) {
			highCards += highCardsRanks.get(0);

			String strHighSingleCards = "";
			for(int i = 1; i < highCardsRanks.size(); i++) {
				if(!strHighSingleCards.isEmpty())
					strHighSingleCards += ",";

				strHighSingleCards += highCardsRanks.get(i);
			}

			if(!strHighSingleCards.isEmpty())
				highCards += " - " + strHighSingleCards;


			highCards = Character.toUpperCase(highCards.charAt(0)) + highCards.substring(1);
		}
		else if(rank == Ranking.TWO_PAIRS) {
			highCards += highCardsRanks.get(0) + " and " + highCardsRanks.get(1);
			if(highCardsRanks.size() > 2)		highCards += " - " + highCardsRanks.get(2);

			highCards = Character.toUpperCase(highCards.charAt(0)) + highCards.substring(1);
		}
		else if(rank == Ranking.TRIPS || rank == Ranking.QUADS) {
			highCards += highCardsRanks.get(0);
			highCards = Character.toUpperCase(highCards.charAt(0)) + highCards.substring(1);

			if(rank == Ranking.QUADS) {
				if(highCardsRanks.size() > 1)		highCards +=  " - " + highCardsRanks.get(1);
			}
			else if(rank == Ranking.TRIPS) {
				if(highCardsRanks.size() == 2) {
					highCards =  " - " + highCardsRanks.get(1);
				}
				else if(highCardsRanks.size() > 2) {
					highCards +=  " - " + highCardsRanks.get(1) + "," + highCardsRanks.get(2);
				}
			}
		}
		else if(rank == Ranking.FULL_HOUSE) {
			if(highCardsRanks.size() == 2) {
				highCards += highCardsRanks.get(0) + " full of " + highCardsRanks.get(1);
				highCards = Character.toUpperCase(highCards.charAt(0)) + highCards.substring(1);
			}
		}


		if(!highCards.isEmpty())
			str = String.format("%s (%s)", str, highCards);

		return str;
	}




}