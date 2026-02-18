package com.example.black_jack;

public class Card {
    public enum Suit { SPADES, HEARTS, DIAMONDS, CLUBS }

    public final int rank; // 1..13 (A..K)
    public final Suit suit;

    public Card(int rank, Suit suit) {
        this.rank = rank;
        this.suit = suit;
    }

    public String shortName() {
        String r;
        if (rank == 1) r = "A";
        else if (rank == 11) r = "J";
        else if (rank == 12) r = "Q";
        else if (rank == 13) r = "K";
        else r = String.valueOf(rank);

        String s;
        switch (suit) {
            case SPADES: s = "S"; break;
            case HEARTS: s = "H"; break;
            case DIAMONDS: s = "D"; break;
            default: s = "C"; break;
        }
        return r + s;
    }
}
