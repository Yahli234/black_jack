package com.example.black_jack;

public class ScoreItem {
    public final String result;
    public final int playerTotal;
    public final int dealerTotal;
    public final long createdAt;

    public ScoreItem(String result, int playerTotal, int dealerTotal, long createdAt) {
        this.result = result;
        this.playerTotal = playerTotal;
        this.dealerTotal = dealerTotal;
        this.createdAt = createdAt;
    }
}
