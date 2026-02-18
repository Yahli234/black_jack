package com.example.black_jack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class GameEngine {

    public enum Result { WIN, LOSE, DRAW }

    private final ArrayList<Card> deck = new ArrayList<>();
    private final GameState state = new GameState();

    public GameState getState() { return state; }

    public void newGame() {
        deck.clear();
        for (Card.Suit suit : Card.Suit.values()) {
            for (int r = 1; r <= 13; r++) {
                deck.add(new Card(r, suit));
            }
        }
        Collections.shuffle(deck, new Random());

        state.player.clear();
        state.dealer.clear();
        state.gameOver = false;
        state.message = "Playing...";

        // deal
        state.player.add(draw());
        state.dealer.add(draw());
        state.player.add(draw());
        state.dealer.add(draw());

        recalcTotals();

        // blackjack immediate
        if (state.playerTotal == 21) {
            state.gameOver = true;
            state.message = "BLACKJACK! YOU WIN";
        }
    }

    public void hit() {
        if (state.gameOver) return;
        state.player.add(draw());
        recalcTotals();
        if (state.playerTotal > 21) {
            state.gameOver = true;
            state.message = "BUST! YOU LOSE";
        }
    }

    public void stand() {
        if (state.gameOver) return;

        // dealer draws until 17+
        while (handValue(state.dealer) < 17) {
            state.dealer.add(draw());
        }

        recalcTotals();

        int p = state.playerTotal;
        int d = state.dealerTotal;

        state.gameOver = true;
        if (d > 21) state.message = "DEALER BUST! YOU WIN";
        else if (p > d) state.message = "YOU WIN";
        else if (p < d) state.message = "YOU LOSE";
        else state.message = "DRAW";
    }

    public Result getResult() {
        if (!state.gameOver) return null;
        if (state.message.contains("WIN")) return Result.WIN;
        if (state.message.contains("DRAW")) return Result.DRAW;
        return Result.LOSE;
    }

    private Card draw() {
        return deck.remove(deck.size() - 1);
    }

    private void recalcTotals() {
        state.playerTotal = handValue(state.player);
        state.dealerTotal = handValue(state.dealer);
    }

    // Ace 1 or 11
    private int handValue(List<Card> cards) {
        int sum = 0;
        int aces = 0;

        for (Card c : cards) {
            if (c.rank == 1) { aces++; sum += 1; }
            else if (c.rank >= 11) sum += 10;
            else sum += c.rank;
        }

        while (aces > 0 && sum + 10 <= 21) {
            sum += 10;
            aces--;
        }
        return sum;
    }
}
