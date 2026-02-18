package com.example.black_jack;

import java.util.ArrayList;
import java.util.List;

public class GameState {
    public final ArrayList<Card> player = new ArrayList<>();
    public final ArrayList<Card> dealer = new ArrayList<>();
    public boolean gameOver = false;
    public String message = "Playing...";

    public int playerTotal = 0;
    public int dealerTotal = 0;
}
