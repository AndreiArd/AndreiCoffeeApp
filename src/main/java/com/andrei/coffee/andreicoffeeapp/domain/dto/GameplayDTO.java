package com.andrei.coffee.andreicoffeeapp.domain.dto;

public class GameplayDTO {
    private int id;
    private String username;
    private String game;
    private int pointsEarned;

    public GameplayDTO(int id, String username, String game, int pointsEarned) {
        this.id = id;
        this.username = username;
        this.game = game;
        this.pointsEarned = pointsEarned;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getGame() { return game; }
    public int getPointsEarned() { return pointsEarned; }
}