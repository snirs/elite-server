package com.spear.avipoker.domain.enumeration;

public enum Ranking {
	    HIGH_CARD,
		PAIR,
		TWO_PAIRS,
		TRIPS,
		STRAIGHT,
		FLUSH,
		FULL_HOUSE,
		QUADS,
		STRAIGHT_FLUSH,
		AUTO_WIN;

		@Override
		public String toString() {

			switch (this){
				case HIGH_CARD:
					return "High card";
				case PAIR:
					return "Pair";
				case TWO_PAIRS:
					return "Two pairs";
				case TRIPS:
					return "Three of a kind";
				case STRAIGHT:
					return "Straight";
				case FLUSH:
					return "Flush";
				case FULL_HOUSE:
					return "Full house";
				case QUADS:
					return "Four of a kind";
				case STRAIGHT_FLUSH:
					return "Straight flush";
			}
			return "";
		}
	}